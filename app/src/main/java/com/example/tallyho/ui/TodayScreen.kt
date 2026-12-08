package com.example.tallyho.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tallyho.HabitUi
import com.example.tallyho.HabitViewModel
import com.example.tallyho.R
import com.example.tallyho.data.Habit
import com.example.tallyho.data.StreakTiers
import kotlinx.coroutines.launch

@Composable
fun TodayScreen(vm: HabitViewModel, onOpen: (Long) -> Unit) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val game by vm.game.collectAsStateWithLifecycle()
    val milestone by vm.milestone.collectAsStateWithLifecycle()
    val levelUp by vm.levelUp.collectAsStateWithLifecycle()
    val weatherState by vm.weather.collectAsStateWithLifecycle()
    val family by vm.settings.familyMode.collectAsStateWithLifecycle()
    val weatherEnabled by vm.settings.weatherEnabled.collectAsStateWithLifecycle()

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    var showAdd by remember { mutableStateOf(false) }
    var toEdit by remember { mutableStateOf<Habit?>(null) }
    var toDelete by remember { mutableStateOf<Habit?>(null) }
    var confetti by remember { mutableIntStateOf(0) }

    // Celebrate level-ups and milestones with confetti
    LaunchedEffect(levelUp) { if (levelUp != null) confetti++ }
    LaunchedEffect(milestone) { if (milestone != null) confetti++ }

    val doneCount = state.habits.count { it.doneToday }
    val total = state.habits.size

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbar) },
            floatingActionButton = {
                FloatingActionButton(onClick = { showAdd = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add habit")
                }
            }
        ) { pad ->
            LazyColumn(
                modifier = Modifier.padding(pad).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.tallyho_logo),
                            contentDescription = "TallyHo logo",
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                "Today",
                                style = MaterialTheme.typography.headlineMedium,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text("$doneCount of $total done", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                if (!family && weatherEnabled) {
                    item {
                        WeatherCard(
                            state = weatherState,
                            onRetry = { vm.loadWeather(force = true) },
                            onHide = { vm.setWeatherEnabled(false) }
                        )
                    }
                }
                item {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        RankMedal(game)
                        Text(
                            game.title,
                            style = MaterialTheme.typography.headlineLarge,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            "Level ${game.level} \u00B7 ${game.buddy.name} buddy",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(12.dp))
                        XpBar(game)
                        Spacer(Modifier.height(16.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatTile(
                                "Done today",
                                "$doneCount/$total",
                                MaterialTheme.colorScheme.primary,
                                Modifier.weight(1f)
                            )
                            StatTile(
                                "Best streak",
                                "${game.bestStreak}",
                                Color(StreakTiers.forStreak(game.bestStreak).colorArgb),
                                Modifier.weight(1f)
                            )
                            StatTile(
                                "Perfect days",
                                "${game.perfectDays}",
                                Color(0xFFB98700),
                                Modifier.weight(1f)
                            )
                        }
                    }
                }
                item { QuestsCard(doneCount, total) }
                item {
                    Text(
                        "Your habits",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() }
                    )
                }
                if (state.habits.isEmpty()) {
                    item {
                        Column {
                            Text("No habits yet", style = MaterialTheme.typography.titleMedium)
                            Text("Tap the + button to add your first habit and start a streak.")
                        }
                    }
                } else {
                    items(state.habits, key = { it.habit.id }) { item ->
                        HabitCard(
                            item = item,
                            onClick = { onOpen(item.habit.id) },
                            onEdit = { toEdit = item.habit },
                            onDelete = { toDelete = item.habit },
                            onToggle = { checked ->
                                vm.setDone(item, checked)
                                if (checked) {
                                    confetti++
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    scope.launch {
                                        snackbar.currentSnackbarData?.dismiss()
                                        val result = snackbar.showSnackbar(
                                            message = "${item.habit.name} done \u2013 nice one!",
                                            actionLabel = "Undo",
                                            duration = SnackbarDuration.Short
                                        )
                                        if (result == SnackbarResult.ActionPerformed) vm.setDone(item, false)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
        ConfettiBurst(confetti)
    }

    if (showAdd) {
        HabitFormDialog(
            title = "New habit",
            confirmLabel = "Add",
            onDismiss = { showAdd = false },
            onSave = { name, color -> vm.addHabit(name, color); showAdd = false }
        )
    }

    toEdit?.let { habit ->
        HabitFormDialog(
            title = "Edit habit",
            confirmLabel = "Save",
            initialName = habit.name,
            initialColor = habit.colorArgb,
            onDismiss = { toEdit = null },
            onSave = { name, color -> vm.updateHabit(habit, name, color); toEdit = null }
        )
    }

    levelUp?.let { level -> LevelUpDialog(level, onDismiss = { vm.dismissLevelUp() }) }

    milestone?.let { message ->
        AlertDialog(
            onDismissRequest = { vm.clearMilestone() },
            title = { Text("Milestone reached!") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { vm.clearMilestone() }) { Text("Nice!") } }
        )
    }

    toDelete?.let { habit ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete habit?") },
            text = { Text("\"${habit.name}\" and its history will be permanently deleted.") },
            confirmButton = { TextButton(onClick = { vm.deleteHabit(habit); toDelete = null }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun HabitCard(
    item: HabitUi,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggle: (Boolean) -> Unit
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(16.dp).clip(CircleShape).background(Color(item.habit.colorArgb)))
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(item.habit.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    "\uD83D\uDD25 ${item.currentStreak}-day streak",
                    style = MaterialTheme.typography.bodySmall,
                    // Screen readers shouldn't read the emoji; give them a plain-language description
                    modifier = Modifier.semantics { contentDescription = "Current streak: ${item.currentStreak} days" }
                )
            }
            Checkbox(
                checked = item.doneToday,
                onCheckedChange = onToggle,
                modifier = Modifier.semantics { contentDescription = "Mark ${item.habit.name} as done" }
            )
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit ${item.habit.name}")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete ${item.habit.name}")
            }
        }
    }
}
