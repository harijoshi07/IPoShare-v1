package com.example.iposhare_v1.data.repository

import com.example.iposhare_v1.data.local.database.PublicIssueDao
import com.example.iposhare_v1.data.mapper.ShareSansarIssueMapper
import com.example.iposhare_v1.data.mapper.ShareSansarIssueMappingResult
import com.example.iposhare_v1.data.mapper.toDomainOrNull
import com.example.iposhare_v1.data.mapper.toEntity
import com.example.iposhare_v1.data.remote.sharesansar.ShareSansarIssueDto
import com.example.iposhare_v1.data.remote.sharesansar.ShareSansarIssuePageResult
import com.example.iposhare_v1.data.remote.sharesansar.ShareSansarIssueRemoteSource
import com.example.iposhare_v1.data.remote.sharesansar.ShareSansarRemoteError
import com.example.iposhare_v1.domain.model.PublicIssue
import com.example.iposhare_v1.domain.repository.PublicIssueCacheInfo
import com.example.iposhare_v1.domain.repository.PublicIssueRepository
import com.example.iposhare_v1.domain.repository.PublicIssueRefreshPolicy
import com.example.iposhare_v1.domain.repository.PublicIssueRefreshResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock

private const val PAGE_SIZE = 20

internal class DefaultPublicIssueRepository(
    private val dao: PublicIssueDao,
    private val remoteSource: ShareSansarIssueRemoteSource,
    private val mapper: ShareSansarIssueMapper,
    private val currentEpochMillis: () -> Long = {
        Clock.System.now().toEpochMilliseconds()
    },
) : PublicIssueRepository {
    private val refreshMutex = Mutex()

    override fun observeIssues(): Flow<List<PublicIssue>> = dao.observeIssues().map { entities ->
        entities.mapNotNull { entity -> entity.toDomainOrNull() }
    }

    override suspend fun getCacheInfo(): Result<PublicIssueCacheInfo> = try {
        Result.success(
            PublicIssueCacheInfo(
                lastSuccessfulRefreshEpochMillis =
                    dao.getLastSuccessfulRefreshEpochMillis(),
            ),
        )
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Result.failure(PublicIssueRefreshException.Persistence(error))
    }

    override suspend fun refresh(
        policy: PublicIssueRefreshPolicy,
    ): Result<PublicIssueRefreshResult> = refreshMutex.withLock {
        try {
            val nowEpochMillis = currentEpochMillis()
            val cacheInfo = PublicIssueCacheInfo(
                lastSuccessfulRefreshEpochMillis =
                    dao.getLastSuccessfulRefreshEpochMillis(),
            )
            if (
                policy is PublicIssueRefreshPolicy.IfStale &&
                !cacheInfo.isStale(nowEpochMillis, policy.maxAgeMillis)
            ) {
                return@withLock Result.success(
                    PublicIssueRefreshResult.SkippedFresh(cacheInfo),
                )
            }

            val remoteIssues = fetchAllIssues()
            val mappedIssues = mapAllIssues(remoteIssues)
            ensureUniqueProviderIds(mappedIssues)
            val refreshedAtEpochMillis = currentEpochMillis()
            dao.replaceIssues(
                issues = mappedIssues.map(PublicIssue::toEntity),
                refreshedAtEpochMillis = refreshedAtEpochMillis,
            )
            Result.success(
                PublicIssueRefreshResult.Refreshed(refreshedAtEpochMillis),
            )
        } catch (error: CancellationException) {
            throw error
        } catch (error: PublicIssueRefreshException) {
            Result.failure(error)
        } catch (error: Exception) {
            Result.failure(PublicIssueRefreshException.Persistence(error))
        }
    }

    private suspend fun fetchAllIssues(): List<ShareSansarIssueDto> {
        val issues = mutableListOf<ShareSansarIssueDto>()
        var expectedTotal: Int? = null
        var expectedFiltered: Int? = null
        var draw = 1

        while (true) {
            val page = when (
                val result = remoteSource.fetchPage(
                    start = issues.size,
                    pageSize = PAGE_SIZE,
                    draw = draw,
                )
            ) {
                is ShareSansarIssuePageResult.Success -> result.page
                is ShareSansarIssuePageResult.Failure -> {
                    throw PublicIssueRefreshException.Remote(result.error)
                }
            }

            if (expectedTotal == null) {
                expectedTotal = page.recordsTotal
                expectedFiltered = page.recordsFiltered
            } else if (
                page.recordsTotal != expectedTotal ||
                page.recordsFiltered != expectedFiltered
            ) {
                throw PublicIssueRefreshException.IncompleteResponse()
            }

            val requiredCount = expectedFiltered
                ?: throw PublicIssueRefreshException.IncompleteResponse()
            if (
                page.recordsTotal < requiredCount ||
                page.data.size > PAGE_SIZE ||
                issues.size + page.data.size > requiredCount
            ) {
                throw PublicIssueRefreshException.IncompleteResponse()
            }

            issues += page.data
            if (issues.size == requiredCount) return issues
            if (page.data.isEmpty()) {
                throw PublicIssueRefreshException.IncompleteResponse()
            }
            draw += 1
        }
    }

    private fun mapAllIssues(dtos: List<ShareSansarIssueDto>): List<PublicIssue> =
        dtos.map { dto ->
            when (val result = mapper.map(dto)) {
                is ShareSansarIssueMappingResult.Success -> result.issue
                is ShareSansarIssueMappingResult.Failure -> {
                    throw PublicIssueRefreshException.Mapping()
                }
            }
        }

    private fun ensureUniqueProviderIds(issues: List<PublicIssue>) {
        if (issues.map(PublicIssue::providerId).distinct().size != issues.size) {
            throw PublicIssueRefreshException.IncompleteResponse()
        }
    }
}

internal sealed class PublicIssueRefreshException(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause) {
    class Remote(
        val error: ShareSansarRemoteError,
    ) : PublicIssueRefreshException("Public issue request failed")

    class IncompleteResponse :
        PublicIssueRefreshException("Public issue response was incomplete")

    class Mapping :
        PublicIssueRefreshException("Public issue response could not be mapped")

    class Persistence(cause: Throwable) :
        PublicIssueRefreshException("Public issue cache update failed", cause)
}
