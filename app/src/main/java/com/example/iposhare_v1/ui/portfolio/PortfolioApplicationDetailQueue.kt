package com.example.iposhare_v1.ui.portfolio

import com.example.iposhare_v1.domain.connectivity.ConnectivityMonitor
import com.example.iposhare_v1.domain.model.PortfolioAccountId
import com.example.iposhare_v1.domain.model.PortfolioApplicationDetailSyncOutcome
import com.example.iposhare_v1.domain.model.PortfolioApplicationDetailSyncPolicy
import com.example.iposhare_v1.domain.model.PortfolioApplicationId
import com.example.iposhare_v1.domain.model.PortfolioApplicationSource
import com.example.iposhare_v1.domain.repository.PortfolioRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withTimeoutOrNull

private const val DETAIL_BATCH_SIZE = 20
private val DELAYED_RETRY_MILLIS = longArrayOf(60_000, 5 * 60_000, 15 * 60_000)

internal class PortfolioApplicationDetailQueue(
    private val repository: PortfolioRepository,
    private val connectivityMonitor: ConnectivityMonitor,
    private val applications: () -> List<PortfolioApplicationUiModel>,
    private val currentEpochMillis: () -> Long,
    private val updateState: (
        ids: Collection<PortfolioApplicationUiId>,
        state: PortfolioApplicationDetailState,
    ) -> Unit,
    private val onAuthenticationFailure: () -> Unit,
) {
    private val wakeSignal = Channel<Unit>(Channel.CONFLATED)
    private val processed = mutableSetOf<PortfolioApplicationUiId>()
    private val visiblePriority = mutableListOf<PortfolioApplicationUiId>()
    private val retryAt = mutableMapOf<PortfolioApplicationUiId, Long>()
    private val retryCounts = mutableMapOf<PortfolioApplicationUiId, Int>()
    private var policy = PortfolioApplicationDetailSyncPolicy.Progressive

    fun prioritize(id: PortfolioApplicationUiId) {
        visiblePriority.remove(id)
        visiblePriority.add(0, id)
        wake()
    }

    fun wake() {
        wakeSignal.trySend(Unit)
    }

    fun requestRescan(manual: Boolean) {
        processed.clear()
        retryAt.clear()
        retryCounts.clear()
        policy = if (manual) {
            PortfolioApplicationDetailSyncPolicy.ManualRefresh
        } else {
            PortfolioApplicationDetailSyncPolicy.Progressive
        }
        wake()
    }

    fun reset() {
        processed.clear()
        visiblePriority.clear()
        retryAt.clear()
        retryCounts.clear()
        policy = PortfolioApplicationDetailSyncPolicy.Progressive
    }

    suspend fun run() {
        requestRescan(manual = false)
        while (true) {
            if (!connectivityMonitor.hasValidatedInternet()) {
                wakeSignal.receive()
                continue
            }
            val now = currentEpochMillis()
            val all = applications()
            val candidates = all
                .filter { application ->
                    application.id !in processed &&
                        (retryAt[application.id] ?: Long.MIN_VALUE) <= now
                }
                .sortedWith(
                    compareBy<PortfolioApplicationUiModel> {
                        visiblePriority.indexOf(it.id).takeIf { index -> index >= 0 }
                            ?: Int.MAX_VALUE
                    }.thenByDescending { it.id.remoteId },
                )
            if (candidates.isEmpty()) {
                if (policy == PortfolioApplicationDetailSyncPolicy.ManualRefresh &&
                    all.all { it.id in processed }
                ) {
                    policy = PortfolioApplicationDetailSyncPolicy.Progressive
                }
                awaitWork(now)
                continue
            }

            val accountId = candidates.first().accountId
            val batch = candidates
                .asSequence()
                .filter { it.accountId == accountId }
                .take(DETAIL_BATCH_SIZE)
                .toList()
            val missing = batch.filter {
                it.detailState != PortfolioApplicationDetailState.Loaded
            }.map { it.id }
            updateState(missing, PortfolioApplicationDetailState.Loading)

            val result = try {
                repository.syncApplicationDetails(
                    ids = batch.map { it.id.toDomain() },
                    policy = policy,
                )
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                batch.forEach { scheduleRetry(it.id) }
                continue
            }
            result.outcomes.forEach { entry ->
                val id = entry.id.toUi()
                when (entry.outcome) {
                    PortfolioApplicationDetailSyncOutcome.Cached,
                    PortfolioApplicationDetailSyncOutcome.Loaded -> {
                        processed += id
                        retryAt.remove(id)
                        retryCounts.remove(id)
                        updateState(listOf(id), PortfolioApplicationDetailState.Loaded)
                    }
                    PortfolioApplicationDetailSyncOutcome.TransientFailure ->
                        scheduleRetry(id)
                    PortfolioApplicationDetailSyncOutcome.AuthenticationFailure -> {
                        processed += id
                        updateState(listOf(id), PortfolioApplicationDetailState.Unavailable)
                        onAuthenticationFailure()
                    }
                    PortfolioApplicationDetailSyncOutcome.Unavailable -> {
                        processed += id
                        updateState(listOf(id), PortfolioApplicationDetailState.Unavailable)
                    }
                }
            }
        }
    }

    private fun scheduleRetry(id: PortfolioApplicationUiId) {
        val retryCount = retryCounts[id] ?: 0
        if (retryCount >= DELAYED_RETRY_MILLIS.size) {
            processed += id
            retryAt.remove(id)
            updateState(listOf(id), PortfolioApplicationDetailState.Unavailable)
            return
        }
        retryCounts[id] = retryCount + 1
        retryAt[id] = currentEpochMillis() + DELAYED_RETRY_MILLIS[retryCount]
        updateState(listOf(id), PortfolioApplicationDetailState.Retrying)
    }

    private suspend fun awaitWork(now: Long) {
        val waitMillis = retryAt.values.minOrNull()?.minus(now)?.coerceAtLeast(1)
        if (waitMillis == null) {
            wakeSignal.receive()
        } else {
            withTimeoutOrNull(waitMillis) { wakeSignal.receive() }
        }
    }
}

private fun PortfolioApplicationUiId.toDomain(): PortfolioApplicationId =
    PortfolioApplicationId(
        accountId = PortfolioAccountId(accountId),
        source = PortfolioApplicationSource.valueOf(source.name),
        remoteId = remoteId,
    )

private fun PortfolioApplicationId.toUi(): PortfolioApplicationUiId =
    PortfolioApplicationUiId(
        accountId = accountId.value,
        source = PortfolioApplicationSourceUiModel.valueOf(source.name),
        remoteId = remoteId,
    )
