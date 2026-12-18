package com.example.androidassignmentapp

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.androidassignmentapp.sensor.SensorManagerHelper
import com.example.androidassignmentapp.ui.AppViewModelProvider
import com.example.androidassignmentapp.ui.add.AddEditObservationScreen
import com.example.androidassignmentapp.ui.add.AddEditViewModel
import com.example.androidassignmentapp.ui.detail.DetailViewModel
import com.example.androidassignmentapp.ui.detail.ObservationDetailScreen
import com.example.androidassignmentapp.ui.home.HomeScreen
import com.example.androidassignmentapp.ui.home.HomeViewModel
import com.example.androidassignmentapp.ui.list.ListViewModel
import com.example.androidassignmentapp.ui.list.ObservationListScreen
import com.example.androidassignmentapp.ui.navigation.EcoTrackRoute
import com.example.androidassignmentapp.ui.navigation.topLevelRoutes
import com.example.androidassignmentapp.ui.settings.SettingsScreen
import com.example.androidassignmentapp.ui.settings.SettingsViewModel
import com.example.androidassignmentapp.ui.theme.AndroidAssignmentAppTheme
import com.example.androidassignmentapp.worker.WorkManagerScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            //take up entire screen, including status bar and navigation bar
            enableEdgeToEdge()
        } catch (e: Exception) {
            //do nothing. Good for older phones.
        }

        setContent {
            var isDarkTheme by remember { mutableStateOf(false) }

            AndroidAssignmentAppTheme(darkTheme = isDarkTheme) {
                EcoTrackApp(
                    isDarkTheme = isDarkTheme,
                    onToggleDarkTheme = { isDarkTheme = !isDarkTheme }
                )
            }
        }
    }
}

@Composable
fun EcoTrackApp(
    isDarkTheme: Boolean = false,
    onToggleDarkTheme: () -> Unit = {}
) {
    //"Main" Screen
    val context = LocalContext.current
    val navController = rememberNavController()
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    //Clean up temp files and  notify user
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            try {
                WorkManagerScheduler.schedulePeriodicWork(context.applicationContext)
            } catch (e: Exception) {

            }
        }
    }

    //Only use sensors when app is in use
    val sensorHelper = remember { SensorManagerHelper(context) }
    val sensorData by sensorHelper.sensorData.collectAsState()

    DisposableEffect(Unit) {
        sensorHelper.startListening()
        onDispose {
            sensorHelper.stopListening()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    //Unit 4 Pathway 3 exercise
    if (isLandscape) {
        //NavigationRail on the left, Content on the right
        Row(modifier = Modifier.fillMaxSize()) {
            NavigationRail {
                topLevelRoutes.forEach { screen ->
                    val selected = currentRoute == screen.route
                    NavigationRailItem(
                        icon = {
                            screen.icon?.let {
                                Icon(it, contentDescription = screen.title)
                            }
                        },
                        label = { Text(screen.title) },
                        selected = selected,
                        onClick = {
                            if (currentRoute != screen.route) {
                                if (screen.route == EcoTrackRoute.Home.route) {
                                    navController.popBackStack(EcoTrackRoute.Home.route, inclusive = false)
                                } else {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        }
                    )
                }
            }

            NavHostContainer(
                navController = navController,
                sensorData = sensorData,
                isDarkTheme = isDarkTheme,
                onToggleDarkTheme = onToggleDarkTheme,
                modifier = Modifier.weight(1f)
            )
        }
    } else {
        //portrait mode
        Scaffold(
            bottomBar = {
                NavigationBar {
                    topLevelRoutes.forEach { screen ->
                        val selected = currentRoute == screen.route
                        NavigationBarItem(
                            icon = {
                                screen.icon?.let {
                                    Icon(it, contentDescription = screen.title)
                                }
                            },
                            label = { Text(screen.title) },
                            selected = selected,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    if (screen.route == EcoTrackRoute.Home.route) {
                                        navController.popBackStack(EcoTrackRoute.Home.route, inclusive = false)
                                    } else {
                                        navController.navigate(screen.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHostContainer(
                navController = navController,
                sensorData = sensorData,
                isDarkTheme = isDarkTheme,
                onToggleDarkTheme = onToggleDarkTheme,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
fun NavHostContainer(
    navController: androidx.navigation.NavHostController,
    sensorData: com.example.androidassignmentapp.sensor.SensorData,
    isDarkTheme: Boolean = false,
    onToggleDarkTheme: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    //set up ViewModels for navigation
    NavHost(
        navController = navController,
        startDestination = EcoTrackRoute.Home.route,
        modifier = modifier
    ) {
        composable(EcoTrackRoute.Home.route) {
            val homeViewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
            HomeScreen(
                viewModel = homeViewModel,
                sensorData = sensorData,
                onNavigateToAdd = { navController.navigate(EcoTrackRoute.Add.route) },
                onNavigateToList = { navController.navigate(EcoTrackRoute.List.route) },
                onNavigateToDetail = { id -> navController.navigate(EcoTrackRoute.Detail.createRoute(id)) }
            )
        }

        composable(EcoTrackRoute.List.route) {
            val listViewModel: ListViewModel = viewModel(factory = AppViewModelProvider.Factory)
            ObservationListScreen(
                viewModel = listViewModel,
                onNavigateToDetail = { id -> navController.navigate(EcoTrackRoute.Detail.createRoute(id)) }
            )
        }

        composable(EcoTrackRoute.Add.route) {
            val addViewModel: AddEditViewModel = viewModel(factory = AppViewModelProvider.Factory)
            AddEditObservationScreen(
                viewModel = addViewModel,
                sensorData = sensorData,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = EcoTrackRoute.Edit.route,
            arguments = listOf(navArgument("observationId") { type = NavType.IntType })
        ) {
            val editViewModel: AddEditViewModel = viewModel(factory = AppViewModelProvider.Factory)
            AddEditObservationScreen(
                viewModel = editViewModel,
                sensorData = sensorData,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = EcoTrackRoute.Detail.route,
            arguments = listOf(navArgument("observationId") { type = NavType.IntType })
        ) {
            val detailViewModel: DetailViewModel = viewModel(factory = AppViewModelProvider.Factory)
            ObservationDetailScreen(
                viewModel = detailViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id -> navController.navigate(EcoTrackRoute.Edit.createRoute(id)) }
            )
        }

        composable(EcoTrackRoute.Settings.route) {
            val settingsViewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory)
            SettingsScreen(
                viewModel = settingsViewModel,
                sensorData = sensorData,
                isDarkTheme = isDarkTheme,
                onToggleDarkTheme = onToggleDarkTheme
            )
        }
    }
}
