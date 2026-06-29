package com.example.iposhare_v1.data.repository

import co.touchlab.kermit.Logger
import com.example.iposhare_v1.data.local.database.ApplicantDao
import com.example.iposhare_v1.data.local.database.PortfolioAccountSyncEntity
import com.example.iposhare_v1.data.local.database.PortfolioApplicationDao
import com.example.iposhare_v1.data.local.database.PortfolioApplicationDetailEntity
import com.example.iposhare_v1.data.local.database.PortfolioApplicationEntity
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
import com.example.iposhare_v1.domain.model.PortfolioApplicationDetailSyncEntry
import com.example.iposhare_v1.domain.model.PortfolioApplicationDetailSyncOutcome
import com.example.iposhare_v1.domain.model.PortfolioApplicationDetailSyncPolicy
import com.example.iposhare_v1.domain.model.PortfolioApplicationDetailSyncResult
import com.example.iposhare_v1.domain.model.PortfolioApplicationId
import com.example.iposhare_v1.domain.model.PortfolioApplicationOutcome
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
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.supervisorScope
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.random.Random
import kotlin.time.Clock

private const val SNAPSHOT_RETENTION_MILLIS = 90L * 24 * 60 * 60 * 1_000
private const val APPLICATION_DETAIL_STALE_MILLIS = 15L * 60 * 1_000
private const val APPLICATION_DETAIL_ACTIVE_WINDOW_MILLIS = 30L * 24 * 60 * 60 * 1_000
private const val APPLICATION_DETAIL_BATCH_SIZE = 20
private const val APPLICATION_DETAIL_CONCURRENCY = 2
private const val PORTFOLIO_SYNC_LOG_TAG = "PortfolioSync"
private val APPLICATION_DETAIL_RETRY_DELAYS_MILLIS = longArrayOf(500, 1_500, 4_000)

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

    override suspend fun syncApplicationDetails(
        ids: List<PortfolioApplicationId>,
        policy: PortfolioApplicationDetailSyncPolicy,
    ): PortfolioApplicationDetailSyncResult {
        val uniqueIds = ids.distinct()
        require(uniqueIds.size <= APPLICATION_DETAIL_BATCH_SIZE)
        val accountId = uniqueIds.firstOrNull()?.accountId?.value
            ?: return PortfolioApplicationDetailSyncResult(emptyList())
        require(uniqueIds.all { it.accountId.value == accountId })

        val startedAt = currentEpochMillis()
        val outcomes = linkedMapOf<PortfolioApplicationId, PortfolioApplicationDetailSyncOutcome>()
        val candidates = uniqueIds.mapNotNull { id ->
            val summary = applicationDao.getSummary(accountId, id.source.name, id.remoteId)
            if (summary == null) {
                outcomes[id] = PortfolioApplicationDetailSyncOutcome.Unavailable
                null
            } else {
                val detail = applicationDao.getDetail(accountId, id.source.name, id.remoteId)
                if (!detail.requiresRefresh(summary, policy, currentEpochMillis())) {
                    outcomes[id] = PortfolioApplicationDetailSyncOutcome.Cached
                    null
                } else {
                    ApplicationDetailCandidate(id, summary.statusName)
                }
            }
        }
        if (candidates.isNotEmpty()) {
            val credentials = credentials(accountId)
            if (credentials == null) {
                candidates.forEach {
                    outcomes[it.id] = PortfolioApplicationDetailSyncOutcome.AuthenticationFailure
                }
            } else {
                val firstPass = fetchApplicationDetailBatch(credentials, candidates)
                outcomes.putAll(firstPass.outcomes.filterValues {
                    it != PortfolioApplicationDetailSyncOutcome.AuthenticationFailure
                })
                val expired = candidates.filter { candidate ->
                    firstPass.shouldReauthenticate &&
                        firstPass.outcomes[candidate.id] ==
                        PortfolioApplicationDetailSyncOutcome.AuthenticationFailure
                }
                if (expired.isNotEmpty()) {
                    outcomes.putAll(fetchApplicationDetailBatch(credentials, expired).outcomes)
                } else {
                    outcomes.putAll(firstPass.outcomes)
                }
            }
        }
        val ordered = uniqueIds.map { id ->
            PortfolioApplicationDetailSyncEntry(
                id = id,
                outcome = outcomes[id] ?: PortfolioApplicationDetailSyncOutcome.Unavailable,
            )
        }
        Logger.i(tag = PORTFOLIO_SYNC_LOG_TAG) {
            val counts = ordered.groupingBy { it.outcome::class.simpleName ?: "Unknown" }
                .eachCount()
                .entries
                .sortedBy { it.key }
                .joinToString { "${it.key}=${it.value}" }
            "Application detail batch count=${ordered.size} durationMs=" +
                "${currentEpochMillis() - startedAt} outcomes=[$counts]"
        }
        return PortfolioApplicationDetailSyncResult(ordered)
    }

    private suspend fun fetchApplicationDetailBatch(
        credentials: PortfolioCredentials,
        candidates: List<ApplicationDetailCandidate>,
    ): ApplicationDetailBatchResult {
        return try {
            var attempt = 0
            var sessionResult = runApplicationDetailSession(credentials, candidates)
            while (
                sessionResult == MeroShareSessionResult.NetworkFailure &&
                attempt < APPLICATION_DETAIL_RETRY_DELAYS_MILLIS.size
            ) {
                delay(detailRetryDelay(attempt, null))
                attempt += 1
                sessionResult = runApplicationDetailSession(credentials, candidates)
            }
            when (sessionResult) {
                is MeroShareSessionResult.Success -> ApplicationDetailBatchResult(
                    outcomes = sessionResult.value,
                    shouldReauthenticate = sessionResult.value.values.any {
                        it == PortfolioApplicationDetailSyncOutcome.AuthenticationFailure
                    },
                )
                MeroShareSessionResult.InvalidCredentials,
                MeroShareSessionResult.AccountBlocked -> ApplicationDetailBatchResult(
                    outcomes = candidates.associate {
                        it.id to PortfolioApplicationDetailSyncOutcome.AuthenticationFailure
                    },
                    shouldReauthenticate = false,
                )
                MeroShareSessionResult.NetworkFailure -> ApplicationDetailBatchResult(
                    outcomes = candidates.associate {
                        it.id to PortfolioApplicationDetailSyncOutcome.TransientFailure
                    },
                    shouldReauthenticate = false,
                )
                MeroShareSessionResult.InvalidResponse -> ApplicationDetailBatchResult(
                    outcomes = candidates.associate {
                        it.id to PortfolioApplicationDetailSyncOutcome.Unavailable
                    },
                    shouldReauthenticate = false,
                )
            }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            ApplicationDetailBatchResult(
                outcomes = candidates.associate {
                    it.id to PortfolioApplicationDetailSyncOutcome.Unavailable
                },
                shouldReauthenticate = false,
            )
        }
    }

    private suspend fun runApplicationDetailSession(
        credentials: PortfolioCredentials,
        candidates: List<ApplicationDetailCandidate>,
    ): MeroShareSessionResult<Map<PortfolioApplicationId, PortfolioApplicationDetailSyncOutcome>> =
        sessionProvider.withSession(
            credentials.clientId,
            credentials.username,
            credentials.password,
        ) { session ->
            val semaphore = Semaphore(APPLICATION_DETAIL_CONCURRENCY)
            val authenticationExpired = AtomicBoolean(false)
            supervisorScope {
                candidates.map { candidate ->
                    async {
                        semaphore.withPermit {
                            val outcome = if (authenticationExpired.get()) {
                                PortfolioApplicationDetailSyncOutcome.AuthenticationFailure
                            } else {
                                try {
                                    fetchApplicationDetail(session, candidate)
                                } catch (error: CancellationException) {
                                    throw error
                                } catch (_: Exception) {
                                    PortfolioApplicationDetailSyncOutcome.Unavailable
                                }
                            }
                            if (
                                outcome ==
                                PortfolioApplicationDetailSyncOutcome.AuthenticationFailure
                            ) {
                                authenticationExpired.set(true)
                            }
                            candidate.id to outcome
                        }
                    }
                }.awaitAll().toMap()
            }
        }

    private suspend fun fetchApplicationDetail(
        session: MeroShareSession,
        candidate: ApplicationDetailCandidate,
    ): PortfolioApplicationDetailSyncOutcome {
        repeat(APPLICATION_DETAIL_RETRY_DELAYS_MILLIS.size + 1) { attempt ->
            val result = when (candidate.id.source) {
                PortfolioApplicationSource.Current ->
                    currentApplicationSource.fetchDetail(session, candidate.id.remoteId)
                PortfolioApplicationSource.Migrated ->
                    migratedApplicationSource.fetchDetail(session, candidate.id.remoteId)
            }
            when (result) {
                is MeroShareRemoteResult.Success -> {
                    val entity = PortfolioRemoteMapper.applicationDetail(
                        accountId = candidate.id.accountId.value,
                        source = candidate.id.source,
                        remoteId = candidate.id.remoteId,
                        summaryStatusAtFetch = candidate.summaryStatus,
                        response = result.value,
                        cachedAtEpochMillis = currentEpochMillis(),
                    ) ?: return PortfolioApplicationDetailSyncOutcome.Unavailable
                    applicationDao.upsertDetail(entity)
                    return PortfolioApplicationDetailSyncOutcome.Loaded
                }
                MeroShareRemoteResult.AuthenticationExpired ->
                    return PortfolioApplicationDetailSyncOutcome.AuthenticationFailure
                MeroShareRemoteResult.NotFound,
                MeroShareRemoteResult.InvalidResponse ->
                    return PortfolioApplicationDetailSyncOutcome.Unavailable
                MeroShareRemoteResult.NetworkFailure -> {
                    if (attempt == APPLICATION_DETAIL_RETRY_DELAYS_MILLIS.size) {
                        return PortfolioApplicationDetailSyncOutcome.TransientFailure
                    }
                    delay(detailRetryDelay(attempt, null))
                }
                is MeroShareRemoteResult.HttpFailure -> {
                    if (result.statusCode != 429 && result.statusCode !in 500..599) {
                        return PortfolioApplicationDetailSyncOutcome.Unavailable
                    }
                    if (attempt == APPLICATION_DETAIL_RETRY_DELAYS_MILLIS.size) {
                        return PortfolioApplicationDetailSyncOutcome.TransientFailure
                    }
                    delay(detailRetryDelay(attempt, result.retryAfterMillis))
                }
            }
        }
        return PortfolioApplicationDetailSyncOutcome.TransientFailure
    }

    private fun detailRetryDelay(attempt: Int, retryAfterMillis: Long?): Long {
        val configured = APPLICATION_DETAIL_RETRY_DELAYS_MILLIS[attempt]
        val base = maxOf(configured, retryAfterMillis ?: 0)
        return base + Random.nextLong(50, 251)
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

}

private data class PortfolioCredentials(
    val clientId: Int,
    val username: String,
    val password: String,
)

private data class ApplicationDetailCandidate(
    val id: PortfolioApplicationId,
    val summaryStatus: String,
)

private data class ApplicationDetailBatchResult(
    val outcomes: Map<PortfolioApplicationId, PortfolioApplicationDetailSyncOutcome>,
    val shouldReauthenticate: Boolean,
)

private fun PortfolioApplicationDetailEntity?.requiresRefresh(
    summary: PortfolioApplicationEntity,
    policy: PortfolioApplicationDetailSyncPolicy,
    now: Long,
): Boolean {
    this ?: return true
    val detailOutcome = runCatching { PortfolioApplicationOutcome.valueOf(outcome) }
        .getOrDefault(PortfolioApplicationOutcome.Unknown)
    return when (detailOutcome) {
        PortfolioApplicationOutcome.Allotted,
        PortfolioApplicationOutcome.Rejected -> false
        PortfolioApplicationOutcome.Pending -> {
            if (policy == PortfolioApplicationDetailSyncPolicy.ManualRefresh) {
                true
            } else {
                val withinActiveWindow = issueClosedAtEpochMillis == null ||
                    now <= issueClosedAtEpochMillis + APPLICATION_DETAIL_ACTIVE_WINDOW_MILLIS
                val age = now - cachedAtEpochMillis
                withinActiveWindow && age >= APPLICATION_DETAIL_STALE_MILLIS
            }
        }
        PortfolioApplicationOutcome.Unknown ->
            policy == PortfolioApplicationDetailSyncPolicy.ManualRefresh ||
                summary.statusName != summaryStatusAtFetch
    }
}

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
    is MeroShareRemoteResult.HttpFailure -> PortfolioSyncFailure.Network
    MeroShareRemoteResult.NotFound,
    MeroShareRemoteResult.InvalidResponse -> PortfolioSyncFailure.InvalidResponse
}
