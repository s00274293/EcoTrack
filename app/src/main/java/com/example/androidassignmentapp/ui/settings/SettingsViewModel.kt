package com.example.androidassignmentapp.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidassignmentapp.data.ObservationsRepository
import com.example.androidassignmentapp.worker.WorkManagerScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val totalCount: Int = 0,
    val lastWorkerRunText: String = "Ready"
)

class SettingsViewModel(
    private val observationsRepository: ObservationsRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> =
        observationsRepository.getObservationCountStream().map { count ->
            SettingsUiState(totalCount = count)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = SettingsUiState()
        )

    fun triggerWorkManager(context: Context) {
        WorkManagerScheduler.scheduleOneTimeWork(context)
    }

    fun clearAllData() {
        viewModelScope.launch {
            observationsRepository.deleteAllObservations()
        }
    }
}
