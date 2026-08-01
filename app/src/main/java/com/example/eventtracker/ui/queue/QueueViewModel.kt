package com.example.eventtracker.ui.queue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.eventtracker.data.local.PendingEventEntity
import com.example.eventtracker.data.local.eventStatus
import com.example.eventtracker.data.local.eventType
import com.example.eventtracker.data.model.EventStatus
import com.example.eventtracker.data.model.EventType
import com.example.eventtracker.data.repository.BatchReportResult
import com.example.eventtracker.data.repository.EventRepository
import com.example.eventtracker.data.repository.ReportResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class QueueTab { IN_PROGRESS, FAILED }

data class QueueEventUi(
    val id: Long,
    val type: EventType,
    val timestamp: Long,
    val status: EventStatus,
    val retryCount: Int,
    val nextAttemptAt: Long,
    val statusLabel: String,
)

data class QueueUiState(
    val selectedTab: QueueTab = QueueTab.IN_PROGRESS,
    val inProgress: List<QueueEventUi> = emptyList(),
    val failed: List<QueueEventUi> = emptyList(),
    val nowMillis: Long = System.currentTimeMillis(),
    val snackbarMessage: String? = null,
    val isSubmitting: Boolean = false,
)

private data class QueueMeta(
    val selectedTab: QueueTab,
    val nowMillis: Long,
    val snackbarMessage: String?,
    val isSubmitting: Boolean,
)

class QueueViewModel(
    private val repository: EventRepository,
) : ViewModel() {

    private val selectedTab = MutableStateFlow(QueueTab.IN_PROGRESS)
    private val nowMillis = MutableStateFlow(System.currentTimeMillis())
    private val snackbarMessage = MutableStateFlow<String?>(null)
    private val isSubmitting = MutableStateFlow(false)

    private val meta = combine(
        selectedTab,
        nowMillis,
        snackbarMessage,
        isSubmitting,
    ) { tab, now, message, submitting ->
        QueueMeta(tab, now, message, submitting)
    }

    val uiState: StateFlow<QueueUiState> = combine(
        meta,
        repository.observeInProgress(),
        repository.observeFailed(),
    ) { meta, inProgress, failed ->
        QueueUiState(
            selectedTab = meta.selectedTab,
            inProgress = inProgress.map { it.toUi(meta.nowMillis) },
            failed = failed.map { it.toUi(meta.nowMillis) },
            nowMillis = meta.nowMillis,
            snackbarMessage = meta.snackbarMessage,
            isSubmitting = meta.isSubmitting,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = QueueUiState(),
    )

    init {
        // Tick so "Retrying in Xs" countdowns stay live on the Failed tab.
        viewModelScope.launch {
            while (isActive) {
                nowMillis.value = System.currentTimeMillis()
                delay(1_000)
            }
        }

        // When mock network fails, notify + jump to Failed tab so it's obvious.
        viewModelScope.launch {
            var knownFailedIds = emptySet<Long>()
            repository.observeFailed().collect { failed ->
                val currentIds = failed.map { it.id }.toSet()
                val newlyFailed = failed.filter { it.id !in knownFailedIds }
                knownFailedIds = currentIds
                if (newlyFailed.isNotEmpty()) {
                    val names = newlyFailed.joinToString { it.type }
                    snackbarMessage.value = "$names failed to send — retrying"
                    selectedTab.value = QueueTab.FAILED
                }
            }
        }
    }

    fun selectTab(tab: QueueTab) {
        selectedTab.value = tab
    }

    fun consumeSnackbar() {
        snackbarMessage.value = null
    }

    fun submitJson(json: String) {
        if (isSubmitting.value) return
        viewModelScope.launch {
            isSubmitting.value = true
            val result = repository.reportEventsFromJson(json)
            isSubmitting.value = false
            snackbarMessage.value = result.fold(
                onSuccess = { batch -> formatBatchMessage(batch) },
                onFailure = { it.message ?: "Invalid JSON" },
            )
        }
    }

    fun submitSampleBatch() {
        submitJson(SAMPLE_JSON)
    }

    fun submitQuick(type: EventType, onDone: (String) -> Unit) {
        viewModelScope.launch {
            val message = when (val result = repository.reportEvent(type)) {
                is ReportResult.Accepted -> "${result.type.name} queued"
                is ReportResult.Rejected -> result.reason
            }
            // Return to the dialog — don't use the screen snackbar while the card is open.
            onDone(message)
        }
    }

    private fun formatBatchMessage(batch: BatchReportResult): String {
        if (batch.results.isEmpty()) return "No events"
        val accepted = batch.acceptedCount
        val rejected = batch.rejectedCount
        val rejectReasons = batch.results
            .filterIsInstance<ReportResult.Rejected>()
            .joinToString("; ") { "${it.type.name}: ${it.reason}" }
        return buildString {
            append("Accepted $accepted")
            if (rejected > 0) {
                append(", rejected $rejected")
                if (rejectReasons.isNotBlank()) append(" ($rejectReasons)")
            }
        }
    }

    private fun PendingEventEntity.toUi(now: Long): QueueEventUi {
        val status = eventStatus()
        val label = when (status) {
            EventStatus.PROCESSING -> "Processing"
            EventStatus.PENDING -> "Queued"
            EventStatus.FAILED -> {
                val remainingSec = ((nextAttemptAt - now).coerceAtLeast(0) + 999) / 1000
                if (remainingSec > 0) "Retrying in ${remainingSec}s" else "Retrying…"
            }
        }
        return QueueEventUi(
            id = id,
            type = eventType(),
            timestamp = timestamp,
            status = status,
            retryCount = retryCount,
            nextAttemptAt = nextAttemptAt,
            statusLabel = label,
        )
    }

    companion object {
        val SAMPLE_JSON = """
{
  "events": [
    { "type": "INSTALL" },
    { "type": "VISIT" },
    { "type": "ADD_TO_CART" },
    { "type": "PURCHASE" }
  ]
}
""".trimIndent()
    }
}

class QueueViewModelFactory(
    private val repository: EventRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(QueueViewModel::class.java))
        return QueueViewModel(repository) as T
    }
}
