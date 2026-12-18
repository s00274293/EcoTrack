package com.example.androidassignmentapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Observation::class], version = 1, exportSchema = false)
abstract class ObservationDatabase : RoomDatabase() {

    abstract fun observationDao(): ObservationDao

    companion object {
        @Volatile
        private var Instance: ObservationDatabase? = null

        fun getDatabase(context: Context): ObservationDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    ObservationDatabase::class.java,
                    "ecotrack_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
