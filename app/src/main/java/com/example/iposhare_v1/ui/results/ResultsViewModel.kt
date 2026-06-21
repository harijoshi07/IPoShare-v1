package com.example.iposhare_v1.ui.results

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iposhare_v1.domain.connectivity.ConnectivityMonitor
import com.example.iposhare_v1.domain.model.IssueType
import com.example.iposhare_v1.domain.model.PublicIssue
import com.example.iposhare_v1.domain.model.ResultCheckOutcome
import com.example.iposhare_v1.domain.model.ResultCheckRequest
import com.example.iposhare_v1.domain.model.ResultCheckUnavailableReason
import com.example.iposhare_v1.domain.model.ResultAvailability
import com.example.iposhare_v1.domain.model.SavedBoid
import com.example.iposhare_v1.domain.repository.DeleteBoidResult
import com.example.iposhare_v1.domain.repository.PublicIssueRepository
import com.example.iposhare_v1.domain.repository.PublicIssueRefreshPolicy
import com.example.iposhare_v1.domain.repository.ResultCheckRepository
import com.example.iposhare_v1.domain.repository.SavedBoidRepository
import com.example.iposhare_v1.domain.repository.UpdateBoidResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

private const val STATE_STOP_TIMEOUT_MILLIS = 5_000L
private const val INITIAL_LOADING_DELAY_MILLIS = 250L
private const val ENTRY_CACHE_TTL_MILLIS = 2 * 60 * 60 * 1_000L
private const val RECONNECT_CACHE_TTL_MILLIS = 15 * 60 * 1_000L
private const val MANUAL_REFRESH_COOLDOWN_MILLIS = 2_000L

internal class ResultsViewModel(
    private val repository: PublicIssueRepository,
    private val savedBoidRepository: SavedBoidRepository,
    private val resultCheckRepository: ResultCheckRepository,
    private val connectivityMonitor: ConnectivityMonitor,
    private val currentEpochMillis: () -> Long = {
        Clock.System.now().toEpochMilliseconds()
    },
) : ViewModel() {
    private val controls = MutableStateFlow(ResultsControls())
    private val refreshState = MutableStateFlow<RefreshState>(RefreshState.Idle)
    private val delayedLoadingVisible = MutableStateFlow(false)
    private val resultControls = MutableStateFlow(ResultControls())
    private var refreshJob: Job? = null
    private var activeRefreshWillFetch = false
    private var forcedRefreshPending = false
    private var delayedLoadingJob: Job? = null
    private var singleCheckJob: Job? = null
    private var batchCheckJob: Job? = null
    private var lastManualRefreshEpochMillis: Long? = null
    private var lastObservedOnline = connectivityMonitor.isOnline.value
    private var hasObservedConnectivity = false
    private val effectChannel = Channel<ResultsEffect>(capacity = Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()

    private val catalogLoad = repository.observeIssues()
        .map<List<PublicIssue>, CatalogLoad> { issues -> CatalogLoad.Loaded(issues) }
        .onStart { emit(CatalogLoad.Loading) }
        .catch { emit(CatalogLoad.Failed) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = CatalogLoad.Loading,
        )

    private val savedBoids = savedBoidRepository.observeSavedBoids()
        .map<List<SavedBoid>, SavedBoidLoad> { boids -> SavedBoidLoad.Loaded(boids) }
        .catch { emit(SavedBoidLoad.Failed) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = SavedBoidLoad.Loading,
        )

    private val savedBoidsWithConnectivity = combine(
        savedBoids,
        connectivityMonitor.isOnline,
    ) { savedBoidLoad, isOnline ->
        SavedBoidsWithConnectivity(savedBoidLoad, isOnline)
    }

    private val catalogPresentation = combine(
        catalogLoad,
        delayedLoadingVisible,
    ) { load, showDelayedLoading ->
        CatalogPresentation(load, showDelayedLoading)
    }

    val uiState: StateFlow<ResultsUiState> = combine(
        catalogPresentation,
        controls,
        refreshState,
        savedBoidsWithConnectivity,
        resultControls,
    ) { catalogState, currentControls, currentRefresh, savedState, currentResultControls ->
        val catalog = catalogState.load
        val savedBoidLoad = savedState.load
        val isOnline = savedState.isOnline
        val issues = (catalog as? CatalogLoad.Loaded)?.issues.orEmpty()
        val decryptedSavedBoids = (savedBoidLoad as? SavedBoidLoad.Loaded)?.boids.orEmpty()
        val savedAccounts = decryptedSavedBoids
            .map { savedBoid ->
                SavedBoidAccount(
                    id = savedBoid.id,
                    label = savedBoid.label,
                    ending = savedBoid.value.takeLast(4),
                )
            }
        ResultsUiState(
            issues = issues,
            visibleIssues = issues.filterForResults(currentControls),
            isCatalogReady = catalog !is CatalogLoad.Loading,
            isInitialLoading = catalog is CatalogLoad.Loading &&
                catalogState.showDelayedLoading,
            isRefreshing = currentRefresh is RefreshState.Refreshing,
            isOnline = isOnline,
            refreshError = when {
                catalog is CatalogLoad.Failed -> ResultsRefreshError.CacheUnavailable
                currentRefresh is RefreshState.Failed -> ResultsRefreshError.RefreshFailed
                else -> null
            },
            searchQuery = currentControls.searchQuery,
            statusFilter = currentControls.statusFilter,
            issueTypeFilter = currentControls.issueTypeFilter,
            boid = currentResultControls.boid,
            activeSavedAccount = decryptedSavedBoids
                .firstOrNull { it.id == currentResultControls.activeSavedAccountId }
                ?.toUiAccount(),
            saveLocally = currentResultControls.saveLocally,
            saveLabel = currentResultControls.saveLabel,
            savedAccounts = savedAccounts,
            selectedAccountIds = currentResultControls.selectedAccountIds
                .intersect(
                    savedAccounts.mapTo(mutableSetOf()) { account -> account.id },
                ),
            accountEdit = currentResultControls.accountEdit,
            activeResultIssue = issues.firstOrNull { issue ->
                issue.providerId == currentResultControls.activeIssueId
            },
            singleCheck = currentResultControls.singleCheck,
            batchCheck = currentResultControls.batchCheck,
            cdscFlow = currentResultControls.cdscFlow,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STATE_STOP_TIMEOUT_MILLIS),
        initialValue = ResultsUiState(),
    )

    fun refresh() {
        val nowEpochMillis = currentEpochMillis()
        val lastManualRefresh = lastManualRefreshEpochMillis
        val elapsedSinceManualRefresh = lastManualRefresh?.let { lastRefresh ->
            nowEpochMillis - lastRefresh
        }
        if (
            elapsedSinceManualRefresh != null &&
            elapsedSinceManualRefresh >= 0L &&
            elapsedSinceManualRefresh < MANUAL_REFRESH_COOLDOWN_MILLIS
        ) {
            return
        }
        lastManualRefreshEpochMillis = nowEpochMillis
        requestRefresh(
            policy = PublicIssueRefreshPolicy.Force,
            showOfflineFeedback = true,
        )
    }

    fun onResultsEntered() {
        scheduleDelayedInitialLoading()
        requestRefresh(
            policy = PublicIssueRefreshPolicy.IfStale(ENTRY_CACHE_TTL_MILLIS),
            showOfflineFeedback = false,
        )
    }

    fun onConnectivityChanged(isOnline: Boolean) {
        if (!hasObservedConnectivity) {
            hasObservedConnectivity = true
            lastObservedOnline = isOnline
            return
        }
        val recovered = !lastObservedOnline && isOnline
        lastObservedOnline = isOnline
        if (!recovered) return

        requestRefresh(
            policy = PublicIssueRefreshPolicy.IfStale(RECONNECT_CACHE_TTL_MILLIS),
            showOfflineFeedback = false,
        )
    }

    private fun requestRefresh(
        policy: PublicIssueRefreshPolicy,
        showOfflineFeedback: Boolean,
    ) {
        if (refreshJob?.isActive == true) {
            if (
                policy is PublicIssueRefreshPolicy.Force &&
                !activeRefreshWillFetch
            ) {
                forcedRefreshPending = true
            }
            return
        }
        if (!connectivityMonitor.hasValidatedInternet()) {
            if (showOfflineFeedback) {
                effectChannel.trySend(ResultsEffect.ShowSnackbar(REFRESH_OFFLINE_MESSAGE))
            }
            return
        }

        activeRefreshWillFetch = policy is PublicIssueRefreshPolicy.Force
        refreshJob = viewModelScope.launch {
            try {
                if (policy is PublicIssueRefreshPolicy.IfStale) {
                    val cacheInfo = repository.getCacheInfo().getOrNull()
                    if (
                        cacheInfo != null &&
                        !cacheInfo.isStale(currentEpochMillis(), policy.maxAgeMillis)
                    ) {
                        refreshState.value = RefreshState.Idle
                        return@launch
                    }
                }

                forcedRefreshPending = false
                activeRefreshWillFetch = true
                refreshState.value = RefreshState.Refreshing
                refreshState.value = if (repository.refresh(policy).isSuccess) {
                    RefreshState.Idle
                } else {
                    RefreshState.Failed
                }
            } finally {
                val runPendingForce = forcedRefreshPending
                forcedRefreshPending = false
                activeRefreshWillFetch = false
                refreshJob = null
                if (runPendingForce) {
                    requestRefresh(
                        policy = PublicIssueRefreshPolicy.Force,
                        showOfflineFeedback = true,
                    )
                }
            }
        }
    }

    private fun scheduleDelayedInitialLoading() {
        if (catalogLoad.value !is CatalogLoad.Loading) {
            delayedLoadingVisible.value = false
            return
        }
        if (delayedLoadingJob?.isActive == true) return

        delayedLoadingVisible.value = false
        delayedLoadingJob = viewModelScope.launch {
            delay(INITIAL_LOADING_DELAY_MILLIS)
            if (catalogLoad.value is CatalogLoad.Loading) {
                delayedLoadingVisible.value = true
            }
            delayedLoadingJob = null
        }
    }

    fun onSearchQueryChange(query: String) {
        controls.update { current -> current.copy(searchQuery = query) }
    }

    fun applyFilters(
        status: ResultsStatusFilter,
        issueType: ResultsIssueTypeFilter,
    ) {
        controls.update { current ->
            current.copy(
                statusFilter = status,
                issueTypeFilter = issueType,
            )
        }
    }

    fun clearSearch() {
        controls.update { current -> current.copy(searchQuery = "") }
    }

    fun onBoidChange(boid: String) {
        val numericBoid = boid.filter { character -> character.isDigit() }.take(BOID_LENGTH)
        resultControls.update { current ->
            current.copy(
                boid = numericBoid,
                activeSavedAccountId = null,
                singleCheck = SingleResultCheckUiState.Idle,
            )
        }
    }

    fun openResultCheck(issueId: String): Boolean {
        if (!ensureOnline(RESULT_CHECK_OFFLINE_MESSAGE)) return false
        resultControls.update { current ->
            current.copy(
                activeIssueId = issueId,
                singleCheck = SingleResultCheckUiState.Idle,
                batchCheck = BatchResultCheckUiState.Idle,
                cdscFlow = CdscFlowUiState.Idle,
            )
        }
        return true
    }

    fun closeResultCheck() {
        singleCheckJob?.cancel()
        singleCheckJob = null
        batchCheckJob?.cancel()
        batchCheckJob = null
        resultControls.update { current ->
            current.copy(
                activeIssueId = null,
                selectedAccountIds = emptySet(),
                activeSavedAccountId = null,
                accountEdit = SavedAccountEditUiState.Closed,
                singleCheck = SingleResultCheckUiState.Idle,
                batchCheck = BatchResultCheckUiState.Idle,
                cdscFlow = CdscFlowUiState.Idle,
            )
        }
    }

    fun checkSingleResult() {
        if (singleCheckJob?.isActive == true) return
        if (!ensureOnline(RESULT_CHECK_OFFLINE_MESSAGE)) return

        val issue = currentIssue() ?: return
        val boid = currentBoid() ?: return
        resultControls.update { current ->
            current.copy(singleCheck = SingleResultCheckUiState.Checking)
        }
        singleCheckJob = viewModelScope.launch {
            if (!ensureOnline(RESULT_CHECK_OFFLINE_MESSAGE)) {
                resultControls.update { current ->
                    current.copy(singleCheck = SingleResultCheckUiState.Idle)
                }
                singleCheckJob = null
                return@launch
            }
            val outcome = checkResult(
                ResultCheckRequest(
                    issueId = issue.providerId,
                    companyName = issue.companyName,
                    symbol = issue.symbol,
                    announcementUrl = issue.announcementUrl,
                    issueManager = issue.issueManager,
                    boid = boid,
                ),
            )
            resultControls.update { current ->
                current.copy(singleCheck = outcome.toUiState())
            }
            singleCheckJob = null
        }
    }

    fun cancelSingleResult() {
        singleCheckJob?.cancel()
        singleCheckJob = null
        resultControls.update { current ->
            current.copy(singleCheck = SingleResultCheckUiState.Idle)
        }
    }

    fun checkSelectedSavedBoids() {
        if (batchCheckJob?.isActive == true) return
        if (!ensureOnline(RESULT_CHECK_OFFLINE_MESSAGE)) return

        val issue = currentIssue() ?: return
        val selectedIds = resultControls.value.selectedAccountIds
        val accounts = currentSavedBoids().filter { savedBoid -> savedBoid.id in selectedIds }
        if (accounts.isEmpty()) return

        batchCheckJob = viewModelScope.launch {
            val completed = mutableListOf<BatchResult>()
            accounts.forEachIndexed { index, savedBoid ->
                if (!ensureOnline(RESULT_CHECK_OFFLINE_MESSAGE)) {
                    resultControls.update { current ->
                        current.copy(
                            batchCheck = BatchResultCheckUiState.Summary(
                                results = completed.toList(),
                                cancelled = true,
                            ),
                        )
                    }
                    batchCheckJob = null
                    return@launch
                }
                val account = savedBoid.toUiAccount()
                resultControls.update { current ->
                    current.copy(
                        batchCheck = BatchResultCheckUiState.Checking(
                            currentIndex = index,
                            totalCount = accounts.size,
                            currentAccount = account,
                            completedResults = completed.toList(),
                        ),
                    )
                }
                val outcome = checkResult(
                    ResultCheckRequest(
                        issueId = issue.providerId,
                        companyName = issue.companyName,
                        symbol = issue.symbol,
                        announcementUrl = issue.announcementUrl,
                        issueManager = issue.issueManager,
                        boid = savedBoid.value,
                    ),
                )
                completed += outcome.toBatchResult(account)
            }
            resultControls.update { current ->
                current.copy(
                    batchCheck = BatchResultCheckUiState.Summary(
                        results = completed.toList(),
                        cancelled = false,
                    ),
                )
            }
            batchCheckJob = null
        }
    }

    fun cancelBatchCheck() {
        val checking = resultControls.value.batchCheck as? BatchResultCheckUiState.Checking
            ?: return
        batchCheckJob?.cancel()
        batchCheckJob = null
        resultControls.update { current ->
            current.copy(
                batchCheck = BatchResultCheckUiState.Summary(
                    results = checking.completedResults,
                    cancelled = true,
                ),
            )
        }
    }

    fun resetBatchCheck() {
        batchCheckJob?.cancel()
        batchCheckJob = null
        resultControls.update { current ->
            current.copy(
                batchCheck = BatchResultCheckUiState.Idle,
            )
        }
    }

    fun openBatchCdscSelection() {
        if (!ensureOnline(RESULT_CHECK_OFFLINE_MESSAGE)) return
        val controls = resultControls.value
        val summary = controls.batchCheck as? BatchResultCheckUiState.Summary
            ?: return
        val savedAccounts = currentSavedBoids().map(SavedBoid::toUiAccount)
        val availableSelectionIds = savedAccounts
            .mapTo(mutableSetOf()) { account -> savedCdscSelectionId(account.id) }
        val unresolvedIds = summary.results
            .filter { result -> result.tone == BatchResultTone.Unresolved }
            .mapTo(mutableSetOf()) { result -> savedCdscSelectionId(result.account.id) }
            .intersect(availableSelectionIds)
        if (unresolvedIds.isEmpty()) return
        resultControls.update { current ->
            current.copy(
                cdscFlow = CdscFlowUiState.Selecting(
                    origin = CdscFlowOrigin.Batch,
                    savedAccounts = savedAccounts,
                    selectedIds = unresolvedIds,
                    manualBoid = "",
                ),
            )
        }
    }

    fun openSingleCdscSelection() {
        if (!ensureOnline(RESULT_CHECK_OFFLINE_MESSAGE)) return
        currentIssue() ?: return
        val controls = resultControls.value
        val activeSavedId = controls.activeSavedAccountId
        val savedAccounts = currentSavedBoids().map(SavedBoid::toUiAccount)
        val manualBoid = controls.boid.takeIf { boid -> boid.length == BOID_LENGTH }.orEmpty()
        val selectedIds = when {
            activeSavedId != null -> setOf(savedCdscSelectionId(activeSavedId))
            manualBoid.isNotEmpty() -> setOf(MANUAL_CDSC_SELECTION_ID)
            else -> emptySet()
        }
        resultControls.update { current ->
            current.copy(
                cdscFlow = CdscFlowUiState.Selecting(
                    origin = CdscFlowOrigin.Single,
                    savedAccounts = savedAccounts,
                    selectedIds = selectedIds,
                    manualBoid = manualBoid,
                ),
            )
        }
    }

    fun toggleCdscAccount(selectionId: String) {
        resultControls.update { current ->
            val selecting = current.cdscFlow as? CdscFlowUiState.Selecting
                ?: return@update current
            val validSavedIds = selecting.savedAccounts
                .mapTo(mutableSetOf()) { account -> savedCdscSelectionId(account.id) }
            if (selectionId != MANUAL_CDSC_SELECTION_ID && selectionId !in validSavedIds) {
                return@update current
            }
            val selectedIds = if (selectionId in selecting.selectedIds) {
                selecting.selectedIds - selectionId
            } else {
                selecting.selectedIds + selectionId
            }
            current.copy(
                cdscFlow = selecting.copy(
                    selectedIds = selectedIds,
                    notice = null,
                ),
            )
        }
    }

    fun onCdscManualBoidChange(boid: String) {
        val numericBoid = boid.filter(Char::isDigit).take(BOID_LENGTH)
        resultControls.update { current ->
            val selecting = current.cdscFlow as? CdscFlowUiState.Selecting
                ?: return@update current
            current.copy(
                cdscFlow = selecting.copy(
                    manualBoid = numericBoid,
                    notice = null,
                ),
            )
        }
    }

    fun startCdscChecks() {
        if (!ensureOnline(RESULT_CHECK_OFFLINE_MESSAGE)) return
        val issue = currentIssue() ?: return
        val controls = resultControls.value
        val selecting = controls.cdscFlow as? CdscFlowUiState.Selecting ?: return
        val savedById = currentSavedBoids().associateBy(SavedBoid::id)
        val missingSelectedAccount = selecting.savedAccounts.any { account ->
            savedCdscSelectionId(account.id) in selecting.selectedIds &&
                account.id !in savedById
        }
        if (missingSelectedAccount) {
            val availableAccounts = currentSavedBoids().map(SavedBoid::toUiAccount)
            resultControls.update { current ->
                current.copy(
                    cdscFlow = selecting.copy(
                        savedAccounts = availableAccounts,
                        selectedIds = selecting.selectedIds.intersect(
                            availableAccounts.mapTo(mutableSetOf()) { account ->
                                savedCdscSelectionId(account.id)
                            } + MANUAL_CDSC_SELECTION_ID,
                        ),
                        notice = CdscSelectionNotice.SelectedAccountDeleted,
                    ),
                )
            }
            return
        }
        val queue = buildList {
            selecting.savedAccounts.forEach { account ->
                val selectionId = savedCdscSelectionId(account.id)
                val savedBoid = savedById[account.id]
                if (selectionId in selecting.selectedIds && savedBoid != null) {
                    add(
                        CdscQueueAccount(
                            selectionId = selectionId,
                            savedAccount = account,
                            boid = savedBoid.value,
                            batchAccountId = account.id.takeIf {
                                selecting.origin == CdscFlowOrigin.Batch
                            },
                        ),
                    )
                }
            }
            if (
                MANUAL_CDSC_SELECTION_ID in selecting.selectedIds &&
                selecting.manualBoid.length == BOID_LENGTH
            ) {
                add(
                    CdscQueueAccount(
                        selectionId = MANUAL_CDSC_SELECTION_ID,
                        savedAccount = null,
                        boid = selecting.manualBoid,
                        batchAccountId = null,
                    ),
                )
            }
        }
        val firstAccount = queue.firstOrNull() ?: return
        resultControls.update { current ->
            current.copy(
                cdscFlow = CdscFlowUiState.Active(
                    origin = selecting.origin,
                    queue = queue,
                    currentIndex = 0,
                    request = issue.toCdscRequest(
                        boid = firstAccount.boid,
                        accountId = firstAccount.batchAccountId,
                    ),
                ),
            )
        }
    }

    fun closeCdscFlow() {
        resultControls.update { current -> current.copy(cdscFlow = CdscFlowUiState.Idle) }
    }

    fun recordCdscResult(outcome: CdscResultOutcome) {
        resultControls.update { current ->
            val active = current.cdscFlow as? CdscFlowUiState.Active
                ?: return@update current
            current.copy(cdscFlow = active.copy(outcome = outcome))
        }
    }

    fun checkNextCdscAccount() {
        val issue = currentIssue() ?: return
        resultControls.update { current ->
            val active = current.cdscFlow as? CdscFlowUiState.Active
                ?: return@update current
            val nextIndex = active.currentIndex + 1
            val nextAccount = active.queue.getOrNull(nextIndex)
                ?: return@update current
            current.copy(
                cdscFlow = active.copy(
                    currentIndex = nextIndex,
                    request = issue.toCdscRequest(
                        boid = nextAccount.boid,
                        accountId = nextAccount.batchAccountId,
                    ),
                    outcome = null,
                ),
            )
        }
    }

    fun finishCdscChecks() {
        closeResultCheck()
    }

    private suspend fun checkResult(request: ResultCheckRequest): ResultCheckOutcome =
        try {
            resultCheckRepository.check(request)
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            ResultCheckOutcome.Unavailable(ResultCheckUnavailableReason.Unknown)
        }

    fun onSaveLocallyChange(saveLocally: Boolean) {
        resultControls.update { current -> current.copy(saveLocally = saveLocally) }
    }

    fun onSaveLabelChange(label: String) {
        resultControls.update { current ->
            current.copy(saveLabel = label.take(MAX_SAVED_BOID_LABEL_LENGTH))
        }
    }

    fun openSavedAccountEdit(accountId: String) {
        val account = currentSavedBoids().firstOrNull { savedBoid ->
            savedBoid.id == accountId
        } ?: return
        resultControls.update { current ->
            current.copy(
                accountEdit = SavedAccountEditUiState.Editing(
                    accountId = account.id,
                    boid = account.value,
                    label = account.label.orEmpty(),
                ),
            )
        }
    }

    fun onSavedAccountEditBoidChange(boid: String) {
        val numericBoid = boid.filter(Char::isDigit).take(BOID_LENGTH)
        resultControls.update { current ->
            val editing = current.accountEdit as? SavedAccountEditUiState.Editing
                ?: return@update current
            current.copy(
                accountEdit = editing.copy(
                    boid = numericBoid,
                    boidError = null,
                    generalError = null,
                ),
            )
        }
    }

    fun onSavedAccountEditLabelChange(label: String) {
        resultControls.update { current ->
            val editing = current.accountEdit as? SavedAccountEditUiState.Editing
                ?: return@update current
            current.copy(
                accountEdit = editing.copy(
                    label = label.take(MAX_SAVED_BOID_LABEL_LENGTH),
                    labelError = null,
                    generalError = null,
                ),
            )
        }
    }

    fun dismissSavedAccountEdit() {
        resultControls.update { current ->
            current.copy(accountEdit = SavedAccountEditUiState.Closed)
        }
    }

    fun saveSavedAccountEdit() {
        val editing = resultControls.value.accountEdit as? SavedAccountEditUiState.Editing
            ?: return
        if (editing.isSaving) return
        if (editing.boid.length != BOID_LENGTH) {
            resultControls.update { current ->
                current.copy(
                    accountEdit = editing.copy(
                        boidError = "Enter a valid 16-digit BOID.",
                    ),
                )
            }
            return
        }
        resultControls.update { current ->
            current.copy(accountEdit = editing.copy(isSaving = true))
        }
        viewModelScope.launch {
            when (
                savedBoidRepository.update(
                    id = editing.accountId,
                    boid = editing.boid,
                    label = editing.label,
                )
            ) {
                is UpdateBoidResult.Updated -> closeAccountEditIfCurrent(editing.accountId)
                UpdateBoidResult.InvalidFormat -> updateAccountEditError(
                    accountId = editing.accountId,
                    boidError = "Enter a valid 16-digit BOID.",
                )
                UpdateBoidResult.InvalidLabel -> updateAccountEditError(
                    accountId = editing.accountId,
                    labelError = "Use 40 characters or fewer.",
                )
                UpdateBoidResult.Duplicate -> updateAccountEditError(
                    accountId = editing.accountId,
                    boidError = "This BOID is already saved.",
                )
                UpdateBoidResult.NotFound -> updateAccountEditError(
                    accountId = editing.accountId,
                    generalError = "This saved account no longer exists.",
                )
                UpdateBoidResult.Failed -> updateAccountEditError(
                    accountId = editing.accountId,
                    generalError = "Could not save changes. Try again.",
                )
            }
        }
    }

    private fun updateAccountEditError(
        accountId: String,
        boidError: String? = null,
        labelError: String? = null,
        generalError: String? = null,
    ) {
        resultControls.update { current ->
            val editing = current.accountEdit as? SavedAccountEditUiState.Editing
                ?: return@update current
            if (editing.accountId != accountId) return@update current
            current.copy(
                accountEdit = editing.copy(
                    boidError = boidError,
                    labelError = labelError,
                    generalError = generalError,
                    isSaving = false,
                ),
            )
        }
    }

    private fun closeAccountEditIfCurrent(accountId: String) {
        resultControls.update { current ->
            val editing = current.accountEdit as? SavedAccountEditUiState.Editing
                ?: return@update current
            if (editing.accountId != accountId) return@update current
            current.copy(accountEdit = SavedAccountEditUiState.Closed)
        }
    }

    fun deleteSavedAccount(accountId: String) {
        if (currentSavedBoids().none { savedBoid -> savedBoid.id == accountId }) return
        viewModelScope.launch {
            if (savedBoidRepository.delete(accountId) == DeleteBoidResult.Deleted) {
                resultControls.update { current ->
                    current.copy(
                        selectedAccountIds = current.selectedAccountIds - accountId,
                        activeSavedAccountId = current.activeSavedAccountId
                            ?.takeUnless { id -> id == accountId },
                    )
                }
            }
        }
    }

    fun selectAllSavedAccounts() {
        val accountIds = currentSavedBoids().mapTo(mutableSetOf()) { savedBoid ->
            savedBoid.id
        }
        resultControls.update { current ->
            current.copy(
                selectedAccountIds = accountIds,
                activeSavedAccountId = null,
            )
        }
    }

    fun clearSavedAccountSelection() {
        resultControls.update { current ->
            current.copy(
                selectedAccountIds = emptySet(),
                activeSavedAccountId = null,
            )
        }
    }

    fun toggleSavedAccount(accountId: String) {
        if (currentSavedBoids().none { it.id == accountId }) return

        resultControls.update { current ->
            val selectedIds = if (accountId in current.selectedAccountIds) {
                current.selectedAccountIds - accountId
            } else {
                current.selectedAccountIds + accountId
            }
            current.copy(selectedAccountIds = selectedIds)
        }
    }

    fun useSavedAccount(accountId: String): Boolean {
        if (currentSavedBoids().none { it.id == accountId }) return false
        resultControls.update { current ->
            current.copy(
                boid = "",
                activeSavedAccountId = accountId,
                singleCheck = SingleResultCheckUiState.Idle,
            )
        }
        return true
    }

    fun prepareForAnotherBoid() {
        resultControls.update { current ->
            current.copy(
                boid = "",
                saveLocally = true,
                saveLabel = "",
                selectedAccountIds = emptySet(),
                activeSavedAccountId = null,
                singleCheck = SingleResultCheckUiState.Idle,
            )
        }
    }

    fun saveBoidAfterSuccessfulLookup() {
        val current = resultControls.value
        val hasValidProviderResponse = when (current.singleCheck) {
            is SingleResultCheckUiState.Allotted,
            SingleResultCheckUiState.NotAllotted,
            SingleResultCheckUiState.NotFound -> true
            SingleResultCheckUiState.Idle,
            SingleResultCheckUiState.Checking,
            is SingleResultCheckUiState.ConfirmCdscFallback -> false
        }
        if (
            !hasValidProviderResponse ||
            current.activeSavedAccountId != null ||
            !current.saveLocally ||
            current.boid.length != BOID_LENGTH
        ) {
            return
        }

        viewModelScope.launch {
            savedBoidRepository.save(current.boid, current.saveLabel)
        }
    }

    private fun currentSavedBoids(): List<SavedBoid> =
        (savedBoids.value as? SavedBoidLoad.Loaded)?.boids.orEmpty()

    private fun currentIssue(): PublicIssue? {
        val issueId = resultControls.value.activeIssueId ?: return null
        val issues = (catalogLoad.value as? CatalogLoad.Loaded)?.issues.orEmpty()
        return issues.firstOrNull { issue -> issue.providerId == issueId }
    }

    private fun currentBoid(): String? {
        val current = resultControls.value
        val value = current.activeSavedAccountId
            ?.let { accountId ->
                currentSavedBoids().firstOrNull { savedBoid -> savedBoid.id == accountId }?.value
            }
            ?: current.boid
        return value.takeIf { boid -> boid.length == BOID_LENGTH }
    }

    private fun ensureOnline(message: String): Boolean {
        if (connectivityMonitor.hasValidatedInternet()) return true

        effectChannel.trySend(ResultsEffect.ShowSnackbar(message))
        return false
    }
}

private const val BOID_LENGTH = 16
private const val MAX_SAVED_BOID_LABEL_LENGTH = 40
private const val RESULT_CHECK_OFFLINE_MESSAGE =
    "Internet connection is required to check IPO results."
private const val REFRESH_OFFLINE_MESSAGE =
    "Internet connection is required to refresh IPO results."

private fun PublicIssue.toCdscRequest(
    boid: String,
    accountId: String?,
) = CdscFallbackRequest(
    companyName = companyName,
    symbol = symbol,
    announcementUrl = announcementUrl,
    boid = boid,
    accountId = accountId,
)

private data class ResultsControls(
    val searchQuery: String = "",
    val statusFilter: ResultsStatusFilter = ResultsStatusFilter.All,
    val issueTypeFilter: ResultsIssueTypeFilter = ResultsIssueTypeFilter.All,
)

private data class ResultControls(
    val boid: String = "",
    val saveLocally: Boolean = true,
    val saveLabel: String = "",
    val selectedAccountIds: Set<String> = emptySet(),
    val activeSavedAccountId: String? = null,
    val activeIssueId: String? = null,
    val accountEdit: SavedAccountEditUiState = SavedAccountEditUiState.Closed,
    val singleCheck: SingleResultCheckUiState = SingleResultCheckUiState.Idle,
    val batchCheck: BatchResultCheckUiState = BatchResultCheckUiState.Idle,
    val cdscFlow: CdscFlowUiState = CdscFlowUiState.Idle,
)


private fun ResultCheckOutcome.toUiState(): SingleResultCheckUiState = when (this) {
    is ResultCheckOutcome.Allotted -> SingleResultCheckUiState.Allotted(quantity)
    ResultCheckOutcome.NotAllotted -> SingleResultCheckUiState.NotAllotted
    ResultCheckOutcome.NotFound -> SingleResultCheckUiState.NotFound
    ResultCheckOutcome.UnsupportedProvider -> SingleResultCheckUiState.ConfirmCdscFallback(
        CdscFallbackReason.UnsupportedProvider,
    )
    is ResultCheckOutcome.Unavailable -> SingleResultCheckUiState.ConfirmCdscFallback(
        reason.toCdscFallbackReason(),
    )
    ResultCheckOutcome.Cancelled -> SingleResultCheckUiState.Idle
}

private fun SavedBoid.toUiAccount() = SavedBoidAccount(
    id = id,
    label = label,
    ending = value.takeLast(4),
)

private fun ResultCheckOutcome.toBatchResult(account: SavedBoidAccount): BatchResult = when (this) {
    is ResultCheckOutcome.Allotted -> BatchResult(
        account = account,
        detail = quantity?.let { "$it units allotted" } ?: "Allotted quantity unavailable",
        label = "Allotted",
        tone = BatchResultTone.Allotted,
    )
    ResultCheckOutcome.NotAllotted -> BatchResult(
        account = account,
        detail = "Application found, no units allotted",
        label = "Not allotted",
        tone = BatchResultTone.NotAllotted,
    )
    ResultCheckOutcome.NotFound -> BatchResult(
        account = account,
        detail = "No application record found",
        label = "Not found",
        tone = BatchResultTone.NotFound,
    )
    is ResultCheckOutcome.Unavailable -> BatchResult(
        account = account,
        detail = reason.toBatchFailureDetail(),
        label = "Unresolved",
        tone = BatchResultTone.Unresolved,
    )
    ResultCheckOutcome.UnsupportedProvider -> BatchResult(
        account = account,
        detail = "No verified issue-manager adapter is available",
        label = "Unresolved",
        tone = BatchResultTone.Unresolved,
    )
    ResultCheckOutcome.Cancelled -> BatchResult(
        account = account,
        detail = "Direct checking was cancelled",
        label = "Unresolved",
        tone = BatchResultTone.Unresolved,
    )
}

private fun ResultCheckUnavailableReason.toCdscFallbackReason(): CdscFallbackReason =
    when (this) {
        ResultCheckUnavailableReason.InvalidRequest -> CdscFallbackReason.InvalidRequest
        ResultCheckUnavailableReason.OfferingNotFound -> CdscFallbackReason.OfferingNotFound
        ResultCheckUnavailableReason.AmbiguousOffering -> CdscFallbackReason.AmbiguousOffering
        ResultCheckUnavailableReason.Timeout -> CdscFallbackReason.Timeout
        ResultCheckUnavailableReason.MalformedResponse -> CdscFallbackReason.MalformedResponse
        ResultCheckUnavailableReason.ProviderUnavailable ->
            CdscFallbackReason.ProviderUnavailable
        ResultCheckUnavailableReason.Unknown -> CdscFallbackReason.Unknown
    }

private fun ResultCheckUnavailableReason.toBatchFailureDetail(): String = when (this) {
    ResultCheckUnavailableReason.InvalidRequest -> "The direct request was invalid"
    ResultCheckUnavailableReason.OfferingNotFound -> "No matching issue-manager offering"
    ResultCheckUnavailableReason.AmbiguousOffering -> "Multiple issue-manager offerings matched"
    ResultCheckUnavailableReason.Timeout -> "The issue-manager source timed out"
    ResultCheckUnavailableReason.MalformedResponse -> "The issue-manager response was malformed"
    ResultCheckUnavailableReason.ProviderUnavailable -> "The issue-manager source is unavailable"
    ResultCheckUnavailableReason.Unknown -> "Direct checking could not complete"
}

private sealed interface CatalogLoad {
    data object Loading : CatalogLoad
    data class Loaded(val issues: List<PublicIssue>) : CatalogLoad
    data object Failed : CatalogLoad
}

private data class CatalogPresentation(
    val load: CatalogLoad,
    val showDelayedLoading: Boolean,
)

private sealed interface RefreshState {
    data object Idle : RefreshState
    data object Refreshing : RefreshState
    data object Failed : RefreshState
}

private sealed interface SavedBoidLoad {
    data object Loading : SavedBoidLoad
    data class Loaded(val boids: List<SavedBoid>) : SavedBoidLoad
    data object Failed : SavedBoidLoad
}

private data class SavedBoidsWithConnectivity(
    val load: SavedBoidLoad,
    val isOnline: Boolean,
)

private fun List<PublicIssue>.filterForResults(
    controls: ResultsControls,
): List<PublicIssue> = filter { issue ->
    issue.resultAvailability != ResultAvailability.NotApplicable &&
        issue.matchesQuery(controls.searchQuery) &&
        issue.matchesStatus(controls.statusFilter) &&
        issue.matchesType(controls.issueTypeFilter)
}

private fun PublicIssue.matchesQuery(query: String): Boolean {
    val normalizedQuery = query.trim().lowercase()
    if (normalizedQuery.isEmpty()) return true

    val words = companyName.split(Regex("\\s+"))
    val initials = words.mapNotNull { word -> word.firstOrNull() }.joinToString("").lowercase()
    return companyName.lowercase().contains(normalizedQuery) ||
        symbol.lowercase().startsWith(normalizedQuery) ||
        issueManager?.lowercase()?.contains(normalizedQuery) == true ||
        initials.startsWith(normalizedQuery)
}

private fun PublicIssue.matchesStatus(filter: ResultsStatusFilter): Boolean = when (filter) {
    ResultsStatusFilter.All -> true
    ResultsStatusFilter.Published -> resultAvailability == ResultAvailability.Published
    ResultsStatusFilter.ExpectedSoon -> resultAvailability == ResultAvailability.ExpectedSoon
    ResultsStatusFilter.Pending -> resultAvailability == ResultAvailability.Pending
}

private fun PublicIssue.matchesType(filter: ResultsIssueTypeFilter): Boolean = when (filter) {
    ResultsIssueTypeFilter.All -> true
    ResultsIssueTypeFilter.Ipo -> type == IssueType.Ipo
    ResultsIssueTypeFilter.Fpo -> type == IssueType.Fpo
    ResultsIssueTypeFilter.RightShare -> type == IssueType.RightShare
    ResultsIssueTypeFilter.MutualFund -> type == IssueType.MutualFund
    ResultsIssueTypeFilter.Debenture -> type == IssueType.Debenture
}
