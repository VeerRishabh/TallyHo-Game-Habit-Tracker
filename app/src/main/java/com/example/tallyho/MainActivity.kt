package com.example.tallyho

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.tallyho.ui.ConfettiBurst
import com.example.tallyho.ui.DetailScreen
import com.example.tallyho.ui.ExitDialog
import com.example.tallyho.ui.FriendsScreen
import com.example.tallyho.ui.HabitsScreen
import com.example.tallyho.ui.HomeScreen
import com.example.tallyho.ui.LevelUpDialog
import com.example.tallyho.ui.ProgressScreen
import com.example.tallyho.ui.SettingsScreen
import com.example.tallyho.ui.TallyHoTheme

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
    val family by vm.settings.familyMode.collectAsStateWithLifecycle()
    val levelUp by vm.levelUp.collectAsStateWithLifecycle()
    val milestone by vm.milestone.collectAsStateWithLifecycle()
    val confetti by vm.confetti.collectAsStateWithLifecycle()

    TallyHoTheme(dark = dark) {
        val nav = rememberNavController()
        val route = nav.currentBackStackEntryAsState().value?.destination?.route
        var showExit by remember { mutableStateOf(false) }
        // Back on the Home screen asks before closing the app (controlled shutdown)
        BackHandler(enabled = route == "home") { showExit = true }
        val tabs = listOf(
            Tab("home", "Home", Icons.Default.Home),
            Tab("habits", "Habits", Icons.Default.CheckCircle),
            Tab("progress", "Progress", Icons.Default.DateRange),
            Tab("friends", "Friends", Icons.Default.Person),
            Tab("settings", "Settings", Icons.Default.Settings)
        ).filter { !(family && it.route == "friends") } // family-safe mode: no online features

        val goToTab: (String) -> Unit = { target ->
            nav.navigate(target) {
                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        Box(Modifier.fillMaxSize()) {
            Scaffold(
                bottomBar = {
                    // Only show the bottom bar on the main tabs
                    if (route in tabs.map { it.route }) {
                        NavigationBar {
                            tabs.forEach { tab ->
                                NavigationBarItem(
                                    selected = route == tab.route,
                                    onClick = { goToTab(tab.route) },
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
                    startDestination = "home",
                    modifier = Modifier.padding(padding).consumeWindowInsets(padding)
                ) {
                    composable("home") { HomeScreen(vm, onOpenHabits = { goToTab("habits") }) }
                    composable("habits") { HabitsScreen(vm, onOpen = { id -> nav.navigate("detail/$id") }) }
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
            // Confetti floats above every screen
            ConfettiBurst(confetti)
        }

        if (showExit) ExitDialog(onDismiss = { showExit = false })

        // Celebration pop-ups can appear on any screen
        levelUp?.let { level -> LevelUpDialog(level, onDismiss = { vm.dismissLevelUp() }) }

        milestone?.let { message ->
            AlertDialog(
                onDismissRequest = { vm.clearMilestone() },
                title = { Text("Milestone reached!") },
                text = { Text(message) },
                confirmButton = { TextButton(onClick = { vm.clearMilestone() }) { Text("Nice!") } }
            )
        }
    }
}
