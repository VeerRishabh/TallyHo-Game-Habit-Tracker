package com.example.tallyho

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.tallyho.ui.DetailScreen
import com.example.tallyho.ui.FriendsScreen
import com.example.tallyho.ui.ProgressScreen
import com.example.tallyho.ui.SettingsScreen
import com.example.tallyho.ui.TallyHoTheme
import com.example.tallyho.ui.TodayScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { TallyHoApp() }
    }
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

@Composable
fun TallyHoApp(vm: HabitViewModel = viewModel()) {
    val dark by vm.settings.darkTheme.collectAsStateWithLifecycle()

    TallyHoTheme(dark = dark) {
        val nav = rememberNavController()
        val route = nav.currentBackStackEntryAsState().value?.destination?.route
        val family by vm.settings.familyMode.collectAsStateWithLifecycle()
        val tabs = listOf(
            Tab("today", "Today", Icons.Default.CheckCircle),
            Tab("progress", "Progress", Icons.Default.DateRange),
            Tab("friends", "Friends", Icons.Default.Person),
            Tab("settings", "Settings", Icons.Default.Settings)
        ).filter { !(family && it.route == "friends") }

        Scaffold(
            bottomBar = {
                // Only show the bottom bar on the three main tabs
                if (route in tabs.map { it.route }) {
                    NavigationBar {
                        tabs.forEach { tab ->
                            NavigationBarItem(
                                selected = route == tab.route,
                                onClick = {
                                    nav.navigate(tab.route) {
                                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = null) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }
            }
        ) { padding ->
            NavHost(
                navController = nav,
                startDestination = "today",
                modifier = Modifier.padding(padding).consumeWindowInsets(padding)
            ) {
                composable("today") { TodayScreen(vm, onOpen = { id -> nav.navigate("detail/$id") }) }
                composable("progress") { ProgressScreen(vm) }
                composable("friends") { FriendsScreen(vm) }
                composable("settings") { SettingsScreen(vm) }
                composable(
                    "detail/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.LongType })
                ) { entry ->
                    DetailScreen(vm, entry.arguments!!.getLong("id"), onBack = { nav.popBackStack() })
                }
            }
        }
    }
}
