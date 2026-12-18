package com.example.androidassignmentapp.data

import android.content.Context

interface AppContainer {
    val observationsRepository: ObservationsRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    override val observationsRepository: ObservationsRepository by lazy {
        OfflineObservationsRepository(ObservationDatabase.getDatabase(context).observationDao())
    }
}
