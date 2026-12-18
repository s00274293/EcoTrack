package com.example.androidassignmentapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ObservationDao {
    @Query("SELECT * FROM observations ORDER BY timestamp DESC")
    fun getAllObservations(): Flow<List<Observation>>

    @Query("SELECT * FROM observations WHERE id = :id")
    fun getObservationStream(id: Int): Flow<Observation?>

    @Query("SELECT * FROM observations WHERE id = :id")
    suspend fun getObservationById(id: Int): Observation?

    @Query("SELECT * FROM observations WHERE category = :category ORDER BY timestamp DESC")
    fun getObservationsByCategory(category: String): Flow<List<Observation>>

    @Query("SELECT COUNT(*) FROM observations")
    fun getObservationCountStream(): Flow<Int>

    @Query("SELECT COUNT(*) FROM observations")
    suspend fun getObservationCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(observation: Observation): Long

    @Update
    suspend fun update(observation: Observation)

    @Delete
    suspend fun delete(observation: Observation)

    @Query("DELETE FROM observations")
    suspend fun deleteAll()
}
