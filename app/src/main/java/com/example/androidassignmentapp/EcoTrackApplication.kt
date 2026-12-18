package com.example.androidassignmentapp

import android.app.Application
import com.example.androidassignmentapp.data.AppContainer
import com.example.androidassignmentapp.data.DefaultAppContainer

class EcoTrackApplication : Application() {
    //prevent multiple instances of the database
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
