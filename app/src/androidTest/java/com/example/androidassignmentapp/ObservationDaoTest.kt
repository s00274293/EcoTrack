package com.example.androidassignmentapp

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.androidassignmentapp.data.Observation
import com.example.androidassignmentapp.data.ObservationDao
import com.example.androidassignmentapp.data.ObservationDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ObservationDaoTest {

    private lateinit var database: ObservationDatabase
    private lateinit var dao: ObservationDao

    @Before
    fun createDb() {
        val context: Context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, ObservationDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.observationDao()
    }

    @After
    fun closeDb() {
        database.close()
    }

    @Test
    fun daoInsertAndGetObservation() = runBlocking {
        val obs = Observation(
            title = "Oak Tree Leaf",
            category = "Plants",
            notes = "Found in park",
            lightLux = 450f,
            tiltAngle = 2f
        )
        val id = dao.insert(obs).toInt()
        val loaded = dao.getObservationById(id)

        assertEquals("Oak Tree Leaf", loaded?.title)
        assertEquals("Plants", loaded?.category)
    }

    @Test
    fun daoUpdateObservation() = runBlocking {
        val obs = Observation(title = "Original Title", category = "Plants", notes = "")
        val id = dao.insert(obs).toInt()

        val updated = Observation(id = id, title = "Updated Title", category = "Plants", notes = "Updated note")
        dao.update(updated)

        val loaded = dao.getObservationById(id)
        assertEquals("Updated Title", loaded?.title)
        assertEquals("Updated note", loaded?.notes)
    }

    @Test
    fun daoDeleteObservation() = runBlocking {
        val obs = Observation(title = "To Delete", category = "Soil", notes = "")
        val id = dao.insert(obs).toInt()

        val loadedBefore = dao.getObservationById(id)
        assertEquals("To Delete", loadedBefore?.title)

        dao.delete(loadedBefore!!)

        val loadedAfter = dao.getObservationById(id)
        assertNull(loadedAfter)
    }

    @Test
    fun daoGetAllObservationsFlow() = runBlocking {
        dao.insert(Observation(title = "Item 1", category = "Plants", notes = ""))
        dao.insert(Observation(title = "Item 2", category = "Water", notes = ""))

        val list = dao.getAllObservations().first()
        assertEquals(2, list.size)
    }
}
