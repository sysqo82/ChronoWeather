package com.chronoweather.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chronoweather.app.AppContainer
import com.chronoweather.app.data.SavedPlace
import com.chronoweather.app.data.Settings
import com.chronoweather.app.data.local.DailyEntity
import com.chronoweather.app.data.local.ForecastMetaEntity
import com.chronoweather.app.data.local.HourlyEntity
import com.chronoweather.app.data.remote.PlaceDto
import com.chronoweather.app.domain.RefreshInterval
import com.chronoweather.app.domain.UnitSystem
import com.chronoweather.app.widget.updateAllWidgets
import com.chronoweather.app.work.SyncScheduler
import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UiState(
    val meta: ForecastMetaEntity? = null,
    val hourly: List<HourlyEntity> = emptyList(),
    val daily: List<DailyEntity> = emptyList(),
    val settings: Settings = Settings(),
    val refreshing: Boolean = false,
    val error: String? = null,
)

private data class Status(val refreshing: Boolean = false, val error: String? = null)

class MainViewModel(private val appContext: Context, private val container: AppContainer) : ViewModel() {
    private val status = MutableStateFlow(Status())
    val searchResults = MutableStateFlow<List<PlaceDto>>(emptyList())

    val state: StateFlow<UiState> = combine(
        container.repository.meta,
        container.repository.hourly,
        container.repository.daily,
        container.settings.settings,
        status,
    ) { meta, hourly, daily, settings, s ->
        val from = currentHourStart()
        UiState(meta, hourly.filter { it.time >= from }.take(48), daily, settings, s.refreshing, s.error)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState())

    fun refresh() {
        if (status.value.refreshing) return
        viewModelScope.launch {
            status.value = Status(refreshing = true)
            val error = runCatching { container.sync() }.exceptionOrNull()
            status.value = Status(error = error?.let { it.message ?: "Could not load weather" })
        }
    }

    fun dismissError() = status.update { it.copy(error = null) }

    fun setUnits(units: UnitSystem) {
        container.settings.setUnits(units)
        viewModelScope.launch { updateAllWidgets(appContext) }
    }

    fun setRefreshInterval(interval: RefreshInterval) {
        container.settings.setRefreshInterval(interval)
        SyncScheduler.schedule(appContext, interval)
    }

    fun search(query: String) {
        viewModelScope.launch {
            searchResults.value = if (query.length < 2) emptyList()
            else runCatching { container.repository.search(query) }.getOrDefault(emptyList())
        }
    }

    fun choosePlace(place: SavedPlace?) {
        container.settings.setPlace(place)
        searchResults.value = emptyList()
        refresh()
    }

    fun removePlace(place: SavedPlace) {
        val wasActive = container.settings.settings.value.place == place
        container.settings.removePlace(place)
        if (wasActive) refresh()
    }
}
