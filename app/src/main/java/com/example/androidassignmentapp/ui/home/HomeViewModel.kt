package com.example.androidassignmentapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidassignmentapp.data.Observation
import com.example.androidassignmentapp.data.ObservationsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val recentObservations: List<Observation> = emptyList(),
    val totalCount: Int = 0,
    val isLoading: Boolean = false
)

class HomeViewModel(
    private val observationsRepository: ObservationsRepository
) : ViewModel() {

    val homeUiState: StateFlow<HomeUiState> =
        observationsRepository.getAllObservationsStream().map { observations ->
            HomeUiState(
                recentObservations = observations.take(5),
                totalCount = observations.size,
                isLoading = false
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = HomeUiState(isLoading = true)
        )
}
