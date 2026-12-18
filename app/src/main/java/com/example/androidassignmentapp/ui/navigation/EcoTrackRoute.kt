package com.example.androidassignmentapp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class EcoTrackRoute(val route: String, val title: String, val icon: ImageVector? = null) {
    object Home : EcoTrackRoute("home", "Home", Icons.Default.Home)
    object List : EcoTrackRoute("list", "Observations", Icons.Default.List)
    object Add : EcoTrackRoute("add", "New Entry", Icons.Default.Add)
    object Edit : EcoTrackRoute("edit/{observationId}", "Edit Entry") {
        fun createRoute(id: Int) = "edit/$id"
    }
    object Detail : EcoTrackRoute("detail/{observationId}", "Detail") {
        fun createRoute(id: Int) = "detail/$id"
    }
    object Settings : EcoTrackRoute("settings", "Settings", Icons.Default.Settings)
}

val topLevelRoutes = listOf(
    EcoTrackRoute.Home,
    EcoTrackRoute.List,
    EcoTrackRoute.Add,
    EcoTrackRoute.Settings
)
