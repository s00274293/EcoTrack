package com.example.androidassignmentapp.ui.add

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidassignmentapp.data.Observation
import com.example.androidassignmentapp.data.ObservationsRepository
import kotlinx.coroutines.launch

data class ObservationDetails(
    val id: Int = 0,
    val title: String = "",
    val category: String = "Plants",
    val notes: String = "",
    val photoPath: String = "",
    val lightLux: Float = 0f,
    val tiltAngle: Float = 0f
)

data class AddEditUiState(
    val observationDetails: ObservationDetails = ObservationDetails(),
    val isEntryValid: Boolean = false
)

class AddEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val observationsRepository: ObservationsRepository
) : ViewModel() {

    var uiState by mutableStateOf(AddEditUiState())
        private set

    private val observationId: Int? = savedStateHandle.get<Int>("observationId")
        ?: savedStateHandle.get<String>("observationId")?.toIntOrNull()

    init {
        val id = observationId
        if (id != null && id > 0) {
            viewModelScope.launch {
                val obs = observationsRepository.getObservationById(id)
                if (obs != null) {
                    uiState = AddEditUiState(
                        observationDetails = obs.toObservationDetails(),
                        isEntryValid = true
                    )
                }
            }
        }
    }

    fun updateUiState(details: ObservationDetails) {
        uiState = AddEditUiState(
            observationDetails = details,
            isEntryValid = validateInput(details)
        )
    }

    suspend fun saveObservation() {
        if (validateInput(uiState.observationDetails)) {
            val observation = uiState.observationDetails.toObservation()
            if (observation.id > 0) {
                observationsRepository.updateObservation(observation)
            } else {
                observationsRepository.insertObservation(observation)
            }
        }
    }

    private fun validateInput(uiState: ObservationDetails = this.uiState.observationDetails): Boolean {
        return uiState.title.isNotBlank() && uiState.category.isNotBlank()
    }
}

fun ObservationDetails.toObservation(): Observation = Observation(
    id = id,
    title = title,
    category = category,
    notes = notes,
    photoPath = photoPath,
    lightLux = lightLux,
    tiltAngle = tiltAngle
)

fun Observation.toObservationDetails(): ObservationDetails = ObservationDetails(
    id = id,
    title = title,
    category = category,
    notes = notes,
    photoPath = photoPath,
    lightLux = lightLux,
    tiltAngle = tiltAngle
)
