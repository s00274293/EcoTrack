package com.example.androidassignmentapp.data

import kotlinx.coroutines.flow.Flow

//Don't really need an interface for this, but good practice
//Repository Pattern and MVVM architecture in practice
interface ObservationsRepository {
    fun getAllObservationsStream(): Flow<List<Observation>>
    fun getObservationStream(id: Int): Flow<Observation?>
    suspend fun getObservationById(id: Int): Observation?
    fun getObservationsByCategoryStream(category: String): Flow<List<Observation>>
    fun getObservationCountStream(): Flow<Int>
    suspend fun getObservationCount(): Int
    suspend fun insertObservation(observation: Observation): Long
    suspend fun updateObservation(observation: Observation)
    suspend fun deleteObservation(observation: Observation)
    suspend fun deleteAllObservations()
}

//Database actions. Acts as a controller between UI and DB context
//No need for Online. Cannot guarantee connection always available
class OfflineObservationsRepository(private val observationDao: ObservationDao) : ObservationsRepository {
    override fun getAllObservationsStream(): Flow<List<Observation>> = observationDao.getAllObservations()

    override fun getObservationStream(id: Int): Flow<Observation?> = observationDao.getObservationStream(id)

    override suspend fun getObservationById(id: Int): Observation? = observationDao.getObservationById(id)

    override fun getObservationsByCategoryStream(category: String): Flow<List<Observation>> =
        observationDao.getObservationsByCategory(category)

    override fun getObservationCountStream(): Flow<Int> = observationDao.getObservationCountStream()

    override suspend fun getObservationCount(): Int = observationDao.getObservationCount()

    override suspend fun insertObservation(observation: Observation): Long = observationDao.insert(observation)

    override suspend fun updateObservation(observation: Observation) = observationDao.update(observation)

    override suspend fun deleteObservation(observation: Observation) = observationDao.delete(observation)

    override suspend fun deleteAllObservations() = observationDao.deleteAll()
}
