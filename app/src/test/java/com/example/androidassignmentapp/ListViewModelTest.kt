package com.example.androidassignmentapp

import com.example.androidassignmentapp.data.Observation
import com.example.androidassignmentapp.data.ObservationsRepository
import com.example.androidassignmentapp.ui.list.ListViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class FakeObservationsRepository : ObservationsRepository {
    private val _observations = MutableStateFlow<List<Observation>>(emptyList())

    fun setObservations(list: List<Observation>) {
        _observations.value = list
    }

    override fun getAllObservationsStream(): Flow<List<Observation>> = _observations
    override fun getObservationStream(id: Int): Flow<Observation?> = MutableStateFlow(_observations.value.find { it.id == id })
    override suspend fun getObservationById(id: Int): Observation? = _observations.value.find { it.id == id }
    override fun getObservationsByCategoryStream(category: String): Flow<List<Observation>> = MutableStateFlow(_observations.value.filter { it.category == category })
    override fun getObservationCountStream(): Flow<Int> = MutableStateFlow(_observations.value.size)
    override suspend fun getObservationCount(): Int = _observations.value.size
    override suspend fun insertObservation(observation: Observation): Long {
        _observations.value = _observations.value + observation
        return observation.id.toLong()
    }
    override suspend fun updateObservation(observation: Observation) {
        _observations.value = _observations.value.map { if (it.id == observation.id) observation else it }
    }
    override suspend fun deleteObservation(observation: Observation) {
        _observations.value = _observations.value.filter { it.id != observation.id }
    }
    override suspend fun deleteAllObservations() {
        _observations.value = emptyList()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ListViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var repository: FakeObservationsRepository
    private lateinit var viewModel: ListViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeObservationsRepository()
        repository.setObservations(
            listOf(
                Observation(id = 1, title = "Fern Plant", category = "Plants", notes = "Green leaf"),
                Observation(id = 2, title = "Stream Sample", category = "Water", notes = "Clean water"),
                Observation(id = 3, title = "Clay Soil", category = "Soil", notes = "Moist soil")
            )
        )
        viewModel = ListViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun listViewModel_InitialState_ShowsAllObservations() = runTest {
        backgroundScope.launch(testDispatcher) { viewModel.listUiState.collect {} }
        val state = viewModel.listUiState.value
        assertEquals(3, state.observations.size)
    }

    @Test
    fun listViewModel_SearchQueryFilter_ReturnsMatching() = runTest {
        backgroundScope.launch(testDispatcher) { viewModel.listUiState.collect {} }
        viewModel.updateSearchQuery("Fern")
        val state = viewModel.listUiState.value
        assertEquals(1, state.observations.size)
        assertEquals("Fern Plant", state.observations.first().title)
    }

    @Test
    fun listViewModel_CategoryFilter_ReturnsCategoryOnly() = runTest {
        backgroundScope.launch(testDispatcher) { viewModel.listUiState.collect {} }
        viewModel.updateCategory("Water")
        val state = viewModel.listUiState.value
        assertEquals(1, state.observations.size)
        assertEquals("Stream Sample", state.observations.first().title)
    }
}
