package com.example.eventtracker.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.eventtracker.data.local.ProcessedEventEntity
import com.example.eventtracker.data.model.EventType
import com.example.eventtracker.data.repository.EventRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class TypeStat(
    val type: EventType,
    val count: Int,
    val percentage: Float,
)

data class StatsUiState(
    val totalProcessed: Int = 0,
    val uniqueVisits: Int = 0,
    val installCount: Int = 0,
    val visitCount: Int = 0,
    val addToCartCount: Int = 0,
    val purchaseCount: Int = 0,
    val breakdown: List<TypeStat> = emptyList(),
    val recentEvents: List<ProcessedEventEntity> = emptyList(),
)

private data class StatsCounts(
    val total: Int,
    val uniqueVisits: Int,
    val install: Int,
    val visit: Int,
    val addToCart: Int,
)

class StatsViewModel(
    repository: EventRepository,
) : ViewModel() {

    private val baseCounts = combine(
        repository.observeTotalProcessed(),
        repository.observeUniqueVisits(),
        repository.observeCount(EventType.INSTALL),
        repository.observeCount(EventType.VISIT),
        repository.observeCount(EventType.ADD_TO_CART),
    ) { total, uniqueVisits, install, visit, addToCart ->
        StatsCounts(total, uniqueVisits, install, visit, addToCart)
    }

    val uiState: StateFlow<StatsUiState> = combine(
        baseCounts,
        repository.observeCount(EventType.PURCHASE),
        repository.observeProcessed(),
    ) { counts, purchase, recent ->
        fun pct(count: Int): Float =
            if (counts.total == 0) 0f else (count * 100f / counts.total)

        val breakdown = listOf(
            TypeStat(EventType.INSTALL, counts.install, pct(counts.install)),
            TypeStat(EventType.VISIT, counts.visit, pct(counts.visit)),
            TypeStat(EventType.ADD_TO_CART, counts.addToCart, pct(counts.addToCart)),
            TypeStat(EventType.PURCHASE, purchase, pct(purchase)),
        )

        StatsUiState(
            totalProcessed = counts.total,
            uniqueVisits = counts.uniqueVisits,
            installCount = counts.install,
            visitCount = counts.visit,
            addToCartCount = counts.addToCart,
            purchaseCount = purchase,
            breakdown = breakdown,
            recentEvents = recent,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsUiState(),
    )
}

class StatsViewModelFactory(
    private val repository: EventRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(StatsViewModel::class.java))
        return StatsViewModel(repository) as T
    }
}
