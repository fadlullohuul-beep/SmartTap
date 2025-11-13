package com.smarttap.attendance.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.hilt.navigation.compose.hiltViewModel
import com.smarttap.attendance.NfcEventBus
import com.smarttap.attendance.ui.attendance.AttendanceScreen
import com.smarttap.attendance.ui.attendance.AttendanceViewModel
import com.smarttap.attendance.ui.dashboard.DashboardScreen
import com.smarttap.attendance.ui.dashboard.DashboardViewModel
import com.smarttap.attendance.ui.recap.MonthlyRecapScreen
import com.smarttap.attendance.ui.recap.MonthlyRecapViewModel
import com.smarttap.attendance.ui.settings.SettingsScreen
import com.smarttap.attendance.ui.settings.SettingsViewModel
import com.smarttap.attendance.ui.violations.ViolationScreen
import com.smarttap.attendance.ui.violations.ViolationViewModel

private enum class AppDestination(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Dashboard("dashboard", "Dashboard", Icons.Outlined.Dashboard),
    Attendance("attendance", "Absensi", Icons.Outlined.CalendarMonth),
    Recap("recap", "Rekap", Icons.Outlined.Assignment),
    Violations("violations", "Pelanggaran", Icons.Outlined.VerifiedUser),
    Settings("settings", "Pengaturan", Icons.Outlined.Settings);

    companion object {
        val bottomNavigationItems = listOf(Dashboard, Attendance, Recap, Violations, Settings)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(
    attendanceViewModel: AttendanceViewModel,
    nfcEventBus: NfcEventBus
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            BottomNavigationBar(
                currentDestination = currentDestination,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Dashboard.route,
            modifier = Modifier
                .padding(innerPadding)
                .navigationBarsPadding()
        ) {
            composable(AppDestination.Dashboard.route) {
                val viewModel: DashboardViewModel = hiltViewModel()
                DashboardScreen(
                    viewModel = viewModel
                )
            }
            composable(AppDestination.Attendance.route) {
                AttendanceScreen(
                    viewModel = attendanceViewModel,
                    snackbarHostState = snackbarHostState
                )
            }
            composable(AppDestination.Recap.route) {
                val viewModel: MonthlyRecapViewModel = hiltViewModel()
                MonthlyRecapScreen(viewModel = viewModel)
            }
            composable(AppDestination.Violations.route) {
                val viewModel: ViolationViewModel = hiltViewModel()
                ViolationScreen(
                    viewModel = viewModel,
                    snackbarHostState = snackbarHostState
                )
            }
            composable(AppDestination.Settings.route) {
                val viewModel: SettingsViewModel = hiltViewModel()
                SettingsScreen(
                    viewModel = viewModel,
                    snackbarHostState = snackbarHostState
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        nfcEventBus.events.collect { card ->
            snackbarHostState.showSnackbar("Kartu terdeteksi: $card")
        }
    }
}

@Composable
private fun BottomNavigationBar(
    currentDestination: NavDestination?,
    onNavigate: (String) -> Unit
) {
    NavigationBar {
        AppDestination.bottomNavigationItems.forEach { destination ->
            val selected = currentDestination.isDestinationInHierarchy(destination.route)
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(destination.route) },
                icon = {
                    androidx.compose.material3.Icon(
                        imageVector = destination.icon,
                        contentDescription = destination.label
                    )
                },
                label = { Text(destination.label) },
                colors = NavigationBarItemDefaults.colors()
            )
        }
    }
}

private fun NavDestination?.isDestinationInHierarchy(route: String): Boolean {
    return this?.hierarchy?.any { it.route == route } == true
}


