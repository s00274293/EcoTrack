package com.example.androidassignmentapp.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.androidassignmentapp.EcoTrackApplication
import com.example.androidassignmentapp.ui.add.AddEditViewModel
import com.example.androidassignmentapp.ui.detail.DetailViewModel
import com.example.androidassignmentapp.ui.home.HomeViewModel
import com.example.androidassignmentapp.ui.list.ListViewModel
import com.example.androidassignmentapp.ui.settings.SettingsViewModel


//Repurpose Unit 4 code. Factory pattern. To init ViewModels.
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            HomeViewModel(
                ecoTrackApplication().container.observationsRepository
            )
        }
        initializer {
            ListViewModel(
                ecoTrackApplication().container.observationsRepository
            )
        }
        initializer {
            DetailViewModel(
                this.createSavedStateHandle(),
                ecoTrackApplication().container.observationsRepository
            )
        }
        initializer {
            AddEditViewModel(
                this.createSavedStateHandle(),
                ecoTrackApplication().container.observationsRepository
            )
        }
        initializer {
            SettingsViewModel(
                ecoTrackApplication().container.observationsRepository
            )
        }
    }
}

fun CreationExtras.ecoTrackApplication(): EcoTrackApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as EcoTrackApplication)
