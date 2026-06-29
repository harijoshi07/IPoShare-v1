package com.example.iposhare_v1.data.repository

import co.touchlab.kermit.Logger
import com.example.iposhare_v1.data.local.database.ApplicantDao
import com.example.iposhare_v1.data.local.database.PortfolioAccountSyncEntity
import com.example.iposhare_v1.data.local.database.PortfolioApplicationDao
import com.example.iposhare_v1.data.local.database.PortfolioDatasetSyncEntity
import com.example.iposhare_v1.data.local.database.PortfolioHoldingDao
import com.example.iposhare_v1.data.local.database.PortfolioSyncDao
import com.example.iposhare_v1.data.local.database.PortfolioTransactionDao
import com.example.iposhare_v1.data.remote.meroshare.MeroShareCurrentApplicationRemoteSource
import com.example.iposhare_v1.data.remote.meroshare.MeroShareMigratedApplicationRemoteSource
import com.example.iposhare_v1.data.remote.meroshare.MeroSharePortfolioRemoteSource
import com.example.iposhare_v1.data.remote.meroshare.MeroSharePortfolioResponseDto
import com.example.iposhare_v1.data.remote.meroshare.MeroShareRemoteResult
import com.example.iposhare_v1.data.remote.meroshare.MeroShareSession
import com.example.iposhare_v1.data.remote.meroshare.MeroShareSessionProvider
import com.example.iposhare_v1.data.remote.meroshare.MeroShareSessionResult
import com.example.iposhare_v1.data.remote.meroshare.MeroShareShareRemoteSource
import com.example.iposhare_v1.data.remote.meroshare.MeroShareShareResponseDto
import com.example.iposhare_v1.data.remote.meroshare.MeroShareTransactionRemoteSource
import com.example.iposhare_v1.data.remote.meroshare.MeroShareTransactionResponseDto
import com.example.iposhare_v1.data.security.ApplicantCipher
import com.example.iposhare_v1.data.security.EncryptedApplicantValue
import com.example.iposhare_v1.domain.model.PortfolioAccountId
import com.example.iposhare_v1.domain.model.PortfolioAccountRefreshOutcome
import com.example.iposhare_v1.domain.model.PortfolioAccountRefreshResult
import com.example.iposhare_v1.domain.model.PortfolioApplicationDetailResult
import com.example.iposhare_v1.domain.model.PortfolioApplicationId
import com.example.iposhare_v1.domain.model.PortfolioApplicationSource
import com.example.iposhare_v1.domain.model.PortfolioDataset
import com.example.iposhare_v1.domain.model.PortfolioDatasetRefreshOutcome
import com.example.iposhare_v1.domain.model.PortfolioDatasetRefreshResult
import com.example.iposhare_v1.domain.model.PortfolioRefreshPolicy
import com.example.iposhare_v1.domain.model.PortfolioRefreshResult
import com.example.iposhare_v1.domain.model.PortfolioSnapshot
import com.example.iposhare_v1.domain.model.PortfolioSyncFailure
import com.example.iposhare_v1.domain.repository.PortfolioRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock

private const val SNAPSHOT_RETENTION_MILLIS = 90L * 24 * 60 * 60 * 1_000
private const val PORTFOLIO_SYNC_LOG_TAG = "PortfolioSync"

internal class DefaultPortfolioRepository(
    private val applicantDao: ApplicantDao,
    private val holdingDao: PortfolioHoldingDao,
    private val transactionDao: PortfolioTransactionDao,
    private val applicationDao: PortfolioApplicationDao,
    private val syncDao: PortfolioSyncDao,
    private val cipher: ApplicantCipher,
    private val sessionProvider: MeroShareSessionProvider,
    private val portfolioSource: MeroSharePortfolioRemoteSource,
    private val shareSource: MeroShareShareRemoteSource,
    private val transactionSource: MeroShareTransactionRemoteSource,
    private val currentApplicationSource: MeroShareCurrentApplicationRemoteSource,
    private val migratedApplicationSource: MeroShareMigratedApplicationRemoteSource,
    private val currentEpochMillis: () -> Long = {
        Clock.System.now().toEpochMilliseconds()
    },
) : PortfolioRepository {
    private val refreshMutex = Mutex()
    private val refreshingAccountIds = MutableStateFlow<Set<String>>(emptySet())

    override fun observePortfolio(): Flow<PortfolioSnapshot> {
        val records = combine(
            holdingDao.observeHoldings(),
            transactionDao.observeTransactions(),
            applicationDao.observeApplications(),
            applicationDao.observeApplicationDetails(),
        ) { holdings, transactions, applications, details ->
            PortfolioRecords(holdings, transactions, applications, details)
        }
        val synchronization = combine(
            syncDao.observeAccountSync(),
            syncDao.observeDatasetSync(),
            syncDao.observeValuationSnapshots(),
            refreshingAccountIds,
        ) { accounts, datasets, snapshots, refreshing ->
            PortfolioSynchronization(accounts, datasets, snapshots, refreshing)
        }
        return combine(records, synchronization, ::portfolioSnapshot)
    }

    override suspend fun refresh(
        accountIds: List<PortfolioAccountId>,
        policy: PortfolioRefreshPolicy,
    ): PortfolioRefreshResult = refreshMutex.withLock {
        val uniqueIds = accountIds.distinctBy(PortfolioAccountId::value)
        PortfolioRefreshResult(
            accounts = uniqueIds.map { accountId ->
                refreshAccount(accountId, policy)
            },
        )
    }

    override suspend fun loadApplicationDetail(
        applicationId: PortfolioApplicationId,
        forceRefresh: Boolean,
    ): PortfolioApplicationDetailResult {
        val accountId = applicationId.accountId.value
        val source = applicationId.source.name
        val cached = applicationDao.getDetail(accountId, source, applicationId.remoteId)
        if (cached != null && !forceRefresh) {
            return PortfolioApplicationDetailResult.Loaded(cached.toDomain(applicationId))
        }
        if (applicationDao.getSummary(accountId, source, applicationId.remoteId) == null) {
            return PortfolioApplicationDetailResult.NotFound
        }
        val credentials = credentials(accountId)
            ?: return PortfolioApplicationDetailResult.Failed(
                PortfolioSyncFailure.CredentialsUnavailable,
            )
        return try {
            when (
                val result = sessionProvider.withSession(
                    credentials.clientId,
                    credentials.username,
                    credentials.password,
                ) { session ->
                    when (applicationId.source) {
                        PortfolioApplicationSource.Current ->
                            currentApplicationSource.fetchDetail(session, applicationId.remoteId)
                        PortfolioApplicationSource.Migrated ->
                            migratedApplicationSource.fetchDetail(session, applicationId.remoteId)
                    }
                }
            ) {
                is MeroShareSessionResult.Success -> cacheApplicationDetail(
                    applicationId,
                    result.value,
                )
                MeroShareSessionResult.InvalidCredentials,
                MeroShareSessionResult.AccountBlocked ->
                    PortfolioApplicationDetailResult.Failed(
                        PortfolioSyncFailure.AuthenticationExpired,
                    )
                MeroShareSessionResult.NetworkFailure ->
                    PortfolioApplicationDetailResult.Failed(PortfolioSyncFailure.Network)
                MeroShareSessionResult.InvalidResponse ->
                    PortfolioApplicationDetailResult.Failed(PortfolioSyncFailure.InvalidResponse)
            }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            PortfolioApplicationDetailResult.Failed(PortfolioSyncFailure.Unknown)
        }
    }

    private suspend fun refreshAccount(
        accountId: PortfolioAccountId,
        policy: PortfolioRefreshPolicy,
    ): PortfolioAccountRefreshResult {
        val id = accountId.value
        refreshingAccountIds.update { it + id }
        return try {
            val now = currentEpochMillis()
            val existingSync = syncDao.getDatasetSync(id).associateBy { it.dataset }
            val datasetsToRefresh = PortfolioDataset.entries.filter { dataset ->
                !existingSync[dataset.name].isFresh(policy, now)
            }
            if (datasetsToRefresh.isEmpty()) {
                return skippedFresh(accountId, existingSync)
            }
            val credentials = credentials(id)
            if (credentials == null) {
                return failedResult(
                    accountId,
                    datasetsToRefresh,
                    existingSync,
                    PortfolioSyncFailure.CredentialsUnavailable,
                )
            }
            syncDao.upsertAccountSync(
                PortfolioAccountSyncEntity(
                    accountId = id,
                    lastAttemptAtEpochMillis = now,
                    lastSuccessfulFullSyncAtEpochMillis =
                        syncDao.getAccountSync(id)?.lastSuccessfulFullSyncAtEpochMillis,
                ),
            )
            when (
                val sessionResult = sessionProvider.withSession(
                    credentials.clientId,
                    credentials.username,
                    credentials.password,
                ) { session ->
                    refreshDatasets(id, session, datasetsToRefresh, existingSync)
                }
            ) {
                is MeroShareSessionResult.Success ->
                    finishAccountRefresh(accountId, sessionResult.value, now)
                MeroShareSessionResult.InvalidCredentials,
                MeroShareSessionResult.AccountBlocked -> failDatasets(
                    accountId,
                    datasetsToRefresh,
                    existingSync,
                    PortfolioSyncFailure.AuthenticationExpired,
                )
                MeroShareSessionResult.NetworkFailure -> failDatasets(
                    accountId,
                    datasetsToRefresh,
                    existingSync,
                    PortfolioSyncFailure.Network,
                )
                MeroShareSessionResult.InvalidResponse -> failDatasets(
                    accountId,
                    datasetsToRefresh,
                    existingSync,
                    PortfolioSyncFailure.InvalidResponse,
                )
            }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            failedResult(
                accountId,
                PortfolioDataset.entries,
                emptyMap(),
                PortfolioSyncFailure.Unknown,
            )
        } finally {
            refreshingAccountIds.update { it - id }
        }
    }

    private suspend fun refreshDatasets(
        accountId: String,
        session: MeroShareSession,
        requested: List<PortfolioDataset>,
        existing: Map<String, PortfolioDatasetSyncEntity>,
    ): List<PortfolioDatasetRefreshResult> = PortfolioDataset.entries.map { dataset ->
        if (dataset !in requested) {
            skippedDataset(dataset, existing)
        } else {
            try {
                when (dataset) {
                    PortfolioDataset.Holdings -> refreshHoldings(accountId, session, existing)
                    PortfolioDataset.Transactions ->
                        refreshTransactions(accountId, session, existing)
                    PortfolioDataset.CurrentApplications ->
                        refreshApplications(accountId, session, dataset, existing)
                    PortfolioDataset.MigratedApplications ->
                        refreshApplications(accountId, session, dataset, existing)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                preserveFailure(
                    accountId,
                    dataset,
                    PortfolioSyncFailure.Unknown,
                    existing,
                )
            }
        }
    }

    private suspend fun refreshHoldings(
        accountId: String,
        session: MeroShareSession,
        existing: Map<String, PortfolioDatasetSyncEntity>,
    ): PortfolioDatasetRefreshResult {
        val portfolio = when (val result = portfolioSource.fetch(session)) {
            is MeroShareRemoteResult.Success -> result.value
            MeroShareRemoteResult.NotFound -> MeroSharePortfolioResponseDto(
                meroShareMyPortfolio = emptyList(),
                totalItems = 0,
            )
            else -> {
                Logger.w(tag = PORTFOLIO_SYNC_LOG_TAG) {
                    "Holdings portfolio request failed category=${result.toFailure()}"
                }
                return preserveFailure(accountId, PortfolioDataset.Holdings, result, existing)
            }
        }
        val shares = when (val result = shareSource.fetch(session)) {
            is MeroShareRemoteResult.Success -> result.value
            MeroShareRemoteResult.NotFound -> MeroShareShareResponseDto(
                meroShareDematShare = emptyList(),
                totalItems = 0,
            )
            else -> {
                Logger.w(tag = PORTFOLIO_SYNC_LOG_TAG) {
                    "Holdings share request failed category=${result.toFailure()}"
                }
                return preserveFailure(accountId, PortfolioDataset.Holdings, result, existing)
            }
        }
        Logger.i(tag = PORTFOLIO_SYNC_LOG_TAG) {
            "Holdings remote rows portfolio=${portfolio.meroShareMyPortfolio?.size ?: 0} " +
                "shares=${shares.meroShareDematShare?.size ?: 0}"
        }
        val completedAt = currentEpochMillis()
        val mapped = PortfolioRemoteMapper.holdings(
            accountId,
            portfolio,
            shares,
            completedAt,
        ) ?: run {
            Logger.w(tag = PORTFOLIO_SYNC_LOG_TAG) {
                "Holdings mapper rejected completed responses"
            }
            return preserveFailure(
                accountId,
                PortfolioDataset.Holdings,
                MeroShareRemoteResult.InvalidResponse,
                existing,
            )
        }
        Logger.i(tag = PORTFOLIO_SYNC_LOG_TAG) {
            "Holdings mapped rows=${mapped.holdings.size}"
        }
        holdingDao.replaceHoldings(accountId, mapped.holdings)
        Logger.i(tag = PORTFOLIO_SYNC_LOG_TAG) {
            "Holdings cache replaced rows=${mapped.holdings.size}"
        }
        mapped.valuationSnapshot?.let { syncDao.upsertValuationSnapshot(it) }
        syncDao.deleteValuationSnapshotsBefore(completedAt - SNAPSHOT_RETENTION_MILLIS)
        return recordSuccess(accountId, PortfolioDataset.Holdings, completedAt)
    }

    private suspend fun refreshTransactions(
        accountId: String,
        session: MeroShareSession,
        existing: Map<String, PortfolioDatasetSyncEntity>,
    ): PortfolioDatasetRefreshResult {
        val response = when (val result = transactionSource.fetch(session)) {
            is MeroShareRemoteResult.Success -> result.value
            MeroShareRemoteResult.NotFound -> MeroShareTransactionResponseDto(
                transactionView = emptyList(),
                totalItems = 0,
            )
            else -> {
                Logger.w(tag = PORTFOLIO_SYNC_LOG_TAG) {
                    "Transactions request failed category=${result.toFailure()}"
                }
                return preserveFailure(accountId, PortfolioDataset.Transactions, result, existing)
            }
        }
        val mapped = PortfolioRemoteMapper.transactions(accountId, response)
            ?: run {
                Logger.w(tag = PORTFOLIO_SYNC_LOG_TAG) {
                    "Transactions mapper rejected completed response"
                }
                return preserveFailure(
                    accountId,
                    PortfolioDataset.Transactions,
                    MeroShareRemoteResult.InvalidResponse,
                    existing,
                )
            }
        val completedAt = currentEpochMillis()
        transactionDao.replaceTransactions(accountId, mapped)
        return recordSuccess(accountId, PortfolioDataset.Transactions, completedAt)
    }

    private suspend fun refreshApplications(
        accountId: String,
        session: MeroShareSession,
        dataset: PortfolioDataset,
        existing: Map<String, PortfolioDatasetSyncEntity>,
    ): PortfolioDatasetRefreshResult {
        val source = if (dataset == PortfolioDataset.CurrentApplications) {
            PortfolioApplicationSource.Current
        } else {
            PortfolioApplicationSource.Migrated
        }
        val result = when (source) {
            PortfolioApplicationSource.Current ->
                currentApplicationSource.fetchSummaries(session)
            PortfolioApplicationSource.Migrated ->
                migratedApplicationSource.fetchSummaries(session)
        }
        if (result !is MeroShareRemoteResult.Success) {
            return preserveFailure(accountId, dataset, result, existing)
        }
        val mapped = PortfolioRemoteMapper.applications(accountId, source, result.value)
            ?: return preserveFailure(
                accountId,
                dataset,
                MeroShareRemoteResult.InvalidResponse,
                existing,
            )
        val completedAt = currentEpochMillis()
        applicationDao.replaceSummaries(accountId, source.name, mapped)
        return recordSuccess(accountId, dataset, completedAt)
    }

    private suspend fun recordSuccess(
        accountId: String,
        dataset: PortfolioDataset,
        completedAt: Long,
    ): PortfolioDatasetRefreshResult {
        syncDao.upsertDatasetSync(
            PortfolioDatasetSyncEntity(accountId, dataset.name, completedAt, null),
        )
        return PortfolioDatasetRefreshResult(
            dataset,
            PortfolioDatasetRefreshOutcome.Refreshed,
            kotlinx.datetime.Instant.fromEpochMilliseconds(completedAt),
            null,
        )
    }

    private suspend fun preserveFailure(
        accountId: String,
        dataset: PortfolioDataset,
        remote: MeroShareRemoteResult<*>,
        existing: Map<String, PortfolioDatasetSyncEntity>,
    ): PortfolioDatasetRefreshResult = preserveFailure(
        accountId,
        dataset,
        remote.toFailure(),
        existing,
    )

    private suspend fun preserveFailure(
        accountId: String,
        dataset: PortfolioDataset,
        failure: PortfolioSyncFailure,
        existing: Map<String, PortfolioDatasetSyncEntity>,
    ): PortfolioDatasetRefreshResult {
        syncDao.upsertDatasetSync(
            PortfolioDatasetSyncEntity(
                accountId,
                dataset.name,
                existing[dataset.name]?.lastSuccessfulSyncAtEpochMillis,
                failure.name,
            ),
        )
        return PortfolioDatasetRefreshResult(
            dataset,
            PortfolioDatasetRefreshOutcome.PreservedAfterFailure,
            null,
            failure,
        )
    }

    private suspend fun failDatasets(
        accountId: PortfolioAccountId,
        requested: List<PortfolioDataset>,
        existing: Map<String, PortfolioDatasetSyncEntity>,
        failure: PortfolioSyncFailure,
    ): PortfolioAccountRefreshResult {
        val results = PortfolioDataset.entries.map { dataset ->
            if (dataset !in requested) {
                skippedDataset(dataset, existing)
            } else {
                syncDao.upsertDatasetSync(
                    PortfolioDatasetSyncEntity(
                        accountId.value,
                        dataset.name,
                        existing[dataset.name]?.lastSuccessfulSyncAtEpochMillis,
                        failure.name,
                    ),
                )
                PortfolioDatasetRefreshResult(
                    dataset,
                    PortfolioDatasetRefreshOutcome.PreservedAfterFailure,
                    null,
                    failure,
                )
            }
        }
        return PortfolioAccountRefreshResult(
            accountId,
            PortfolioAccountRefreshOutcome.Failed,
            results,
        )
    }

    private fun failedResult(
        accountId: PortfolioAccountId,
        requested: List<PortfolioDataset>,
        existing: Map<String, PortfolioDatasetSyncEntity>,
        failure: PortfolioSyncFailure,
    ): PortfolioAccountRefreshResult = PortfolioAccountRefreshResult(
        accountId = accountId,
        outcome = PortfolioAccountRefreshOutcome.Failed,
        datasets = PortfolioDataset.entries.map { dataset ->
            if (dataset !in requested) {
                skippedDataset(dataset, existing)
            } else {
                PortfolioDatasetRefreshResult(
                    dataset = dataset,
                    outcome = PortfolioDatasetRefreshOutcome.PreservedAfterFailure,
                    completedAt = null,
                    failure = failure,
                )
            }
        },
    )

    private suspend fun finishAccountRefresh(
        accountId: PortfolioAccountId,
        results: List<PortfolioDatasetRefreshResult>,
        attemptedAt: Long,
    ): PortfolioAccountRefreshResult {
        val hasFailure = results.any {
            it.outcome == PortfolioDatasetRefreshOutcome.PreservedAfterFailure
        }
        val refreshed = results.count {
            it.outcome == PortfolioDatasetRefreshOutcome.Refreshed
        }
        val outcome = when {
            hasFailure && refreshed > 0 -> PortfolioAccountRefreshOutcome.PartiallyRefreshed
            hasFailure -> PortfolioAccountRefreshOutcome.Failed
            else -> PortfolioAccountRefreshOutcome.Refreshed
        }
        val previous = syncDao.getAccountSync(accountId.value)
        syncDao.upsertAccountSync(
            PortfolioAccountSyncEntity(
                accountId = accountId.value,
                lastAttemptAtEpochMillis = attemptedAt,
                lastSuccessfulFullSyncAtEpochMillis =
                    if (hasFailure) previous?.lastSuccessfulFullSyncAtEpochMillis
                    else currentEpochMillis(),
            ),
        )
        return PortfolioAccountRefreshResult(accountId, outcome, results)
    }

    private fun skippedFresh(
        accountId: PortfolioAccountId,
        existing: Map<String, PortfolioDatasetSyncEntity>,
    ): PortfolioAccountRefreshResult = PortfolioAccountRefreshResult(
        accountId,
        PortfolioAccountRefreshOutcome.SkippedFresh,
        PortfolioDataset.entries.map { skippedDataset(it, existing) },
    )

    private fun skippedDataset(
        dataset: PortfolioDataset,
        existing: Map<String, PortfolioDatasetSyncEntity>,
    ): PortfolioDatasetRefreshResult = PortfolioDatasetRefreshResult(
        dataset = dataset,
        outcome = PortfolioDatasetRefreshOutcome.SkippedFresh,
        completedAt = existing[dataset.name]?.lastSuccessfulSyncAtEpochMillis
            ?.let { kotlinx.datetime.Instant.fromEpochMilliseconds(it) },
        failure = null,
    )

    private suspend fun credentials(accountId: String): PortfolioCredentials? {
        val applicant = applicantDao.getById(accountId) ?: return null
        return try {
            PortfolioCredentials(
                clientId = applicant.dpId,
                username = cipher.decrypt(
                    EncryptedApplicantValue(applicant.usernameCiphertext, applicant.usernameIv),
                ),
                password = cipher.decrypt(
                    EncryptedApplicantValue(applicant.passwordCiphertext, applicant.passwordIv),
                ),
            )
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun cacheApplicationDetail(
        id: PortfolioApplicationId,
        result: MeroShareRemoteResult<com.example.iposhare_v1.data.remote.meroshare.MeroShareApplicationDetailDto>,
    ): PortfolioApplicationDetailResult = when (result) {
        is MeroShareRemoteResult.Success -> {
            val entity = PortfolioRemoteMapper.applicationDetail(
                id.accountId.value,
                id.source,
                id.remoteId,
                result.value,
                currentEpochMillis(),
            ) ?: return PortfolioApplicationDetailResult.Failed(
                PortfolioSyncFailure.InvalidResponse,
            )
            applicationDao.upsertDetail(entity)
            PortfolioApplicationDetailResult.Loaded(entity.toDomain(id))
        }
        MeroShareRemoteResult.NotFound -> PortfolioApplicationDetailResult.NotFound
        else -> PortfolioApplicationDetailResult.Failed(result.toFailure())
    }
}

private data class PortfolioCredentials(
    val clientId: Int,
    val username: String,
    val password: String,
)

private fun PortfolioDatasetSyncEntity?.isFresh(
    policy: PortfolioRefreshPolicy,
    now: Long,
): Boolean {
    return when (policy) {
        PortfolioRefreshPolicy.Force -> false
        is PortfolioRefreshPolicy.IfStale -> {
            val successfulAt = this?.lastSuccessfulSyncAtEpochMillis ?: return false
            val age = now - successfulAt
            failure == null && age >= 0 && age < policy.maxAgeMillis
        }
    }
}

private fun MeroShareRemoteResult<*>.toFailure(): PortfolioSyncFailure = when (this) {
    is MeroShareRemoteResult.Success -> error("Success does not represent a failure")
    MeroShareRemoteResult.AuthenticationExpired -> PortfolioSyncFailure.AuthenticationExpired
    MeroShareRemoteResult.NetworkFailure,
    MeroShareRemoteResult.HttpFailure -> PortfolioSyncFailure.Network
    MeroShareRemoteResult.NotFound,
    MeroShareRemoteResult.InvalidResponse -> PortfolioSyncFailure.InvalidResponse
}
