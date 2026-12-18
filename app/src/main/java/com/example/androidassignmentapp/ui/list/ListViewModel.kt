package com.example.androidassignmentapp.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidassignmentapp.data.Observation
import com.example.androidassignmentapp.data.ObservationsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ListUiState(
    val observations: List<Observation> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val isLoading: Boolean = false
)


class ListViewModel(
    private val observationsRepository: ObservationsRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow("All")

    val listUiState: StateFlow<ListUiState> = combine(
        observationsRepository.getAllObservationsStream(),
        _searchQuery,
        _selectedCategory
    ) { observations, query, category ->
        val filtered = observations.filter { obs ->
            val matchesQuery = query.isBlank() ||
                    obs.title.contains(query, ignoreCase = true) ||
                    obs.notes.contains(query, ignoreCase = true)
            val matchesCategory = category == "All" || obs.category.equals(category, ignoreCase = true)
            matchesQuery && matchesCategory
        }
        ListUiState(
            observations = filtered,
            searchQuery = query,
            selectedCategory = category,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = ListUiState(isLoading = true)
    )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateCategory(category: String) {
        _selectedCategory.value = category
    }

    fun deleteObservation(observation: Observation) {
        viewModelScope.launch {
            observationsRepository.deleteObservation(observation)
        }
    }
}
