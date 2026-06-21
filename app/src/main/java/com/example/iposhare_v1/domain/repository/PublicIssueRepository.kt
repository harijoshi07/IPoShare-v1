package com.example.iposhare_v1.domain.repository

import com.example.iposhare_v1.domain.model.PublicIssue
import kotlinx.coroutines.flow.Flow

interface PublicIssueRepository {
    fun observeIssues(): Flow<List<PublicIssue>>

    suspend fun getCacheInfo(): Result<PublicIssueCacheInfo>

    suspend fun refresh(policy: PublicIssueRefreshPolicy): Result<PublicIssueRefreshResult>
}

data class PublicIssueCacheInfo(
    val lastSuccessfulRefreshEpochMillis: Long?,
) {
    fun isStale(
        nowEpochMillis: Long,
        maxAgeMillis: Long,
    ): Boolean {
        val refreshedAt = lastSuccessfulRefreshEpochMillis ?: return true
        return nowEpochMillis - refreshedAt >= maxAgeMillis
    }
}

sealed interface PublicIssueRefreshPolicy {
    data object Force : PublicIssueRefreshPolicy
    data class IfStale(val maxAgeMillis: Long) : PublicIssueRefreshPolicy
}

sealed interface PublicIssueRefreshResult {
    data class Refreshed(val refreshedAtEpochMillis: Long) : PublicIssueRefreshResult
    data class SkippedFresh(val cacheInfo: PublicIssueCacheInfo) : PublicIssueRefreshResult
}
