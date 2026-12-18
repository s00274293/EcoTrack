package com.example.androidassignmentapp.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidassignmentapp.data.Observation
import com.example.androidassignmentapp.data.ObservationsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


data class DetailUiState(
    val observation: Observation? = null,
    val isLoading: Boolean = false
)

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val observationsRepository: ObservationsRepository
) : ViewModel() {

    private val observationId: Int = checkNotNull(savedStateHandle["observationId"])

    val uiState: StateFlow<DetailUiState> =
        observationsRepository.getObservationStream(observationId)
            .filterNotNull()
            .map { DetailUiState(observation = it, isLoading = false) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = DetailUiState(isLoading = true)
            )

    fun deleteObservation() {
        viewModelScope.launch {
            uiState.value.observation?.let {
                observationsRepository.deleteObservation(it)
            }
        }
    }
}
