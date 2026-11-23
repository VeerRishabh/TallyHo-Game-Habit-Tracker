package com.example.tallyho.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tallyho.HabitUi
import com.example.tallyho.HabitViewModel
import com.example.tallyho.data.GameState
import com.example.tallyho.data.Habit
import kotlinx.coroutines.launch

@Composable
fun TodayScreen(vm: HabitViewModel, onOpen: (Long) -> Unit) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val game by vm.game.collectAsStateWithLifecycle()
    val milestone by vm.milestone.collectAsStateWithLifecycle()
    val weatherState by vm.weather.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showAdd by remember { mutableStateOf(false) }
    var toEdit by remember { mutableStateOf<Habit?>(null) }
    var toDelete by remember { mutableStateOf<Habit?>(null) }

    val doneCount = state.habits.count { it.doneToday }
    val total = state.habits.size

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add habit")
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad).padding(horizontal = 16.dp)) {
            Text("Today", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.semantics { heading() })
            Text("$doneCount of $total done", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { if (total == 0) 0f else doneCount.toFloat() / total },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            WeatherCard(weatherState, onRetry = { vm.loadWeather(force = true) })
            Spacer(Modifier.height(16.dp))
            LevelBar(game)
            Spacer(Modifier.height(16.dp))

            if (state.habits.isEmpty()) {
                Column {
                    Text("No habits yet", style = MaterialTheme.typography.titleMedium)
                    Text("Tap the + button to add your first habit and start a streak.")
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(state.habits, key = { it.habit.id }) { item ->
                        HabitCard(
                            item = item,
                            onClick = { onOpen(item.habit.id) },
                            onEdit = { toEdit = item.habit },
                            onDelete = { toDelete = item.habit },
                            onToggle = { checked ->
                                vm.setDone(item, checked)
                                if (checked) {
                                    scope.launch {
                                        snackbar.currentSnackbarData?.dismiss()
                                        val result = snackbar.showSnackbar(
                                            message = "${item.habit.name} done",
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
            Box(Modifier.size(14.dp).clip(CircleShape).background(Color(item.habit.colorArgb)))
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

@Composable
private fun LevelBar(game: GameState) {
    Column(
        Modifier.semantics(mergeDescendants = true) {
            contentDescription = "Level ${game.level}, ${game.totalXp} experience points, ${game.xpToNext} to next level"
        }
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Level ${game.level}", style = MaterialTheme.typography.titleSmall)
            Text("${game.totalXp} XP \u00B7 ${game.xpToNext} to next level", style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(progress = { game.levelProgress }, modifier = Modifier.fillMaxWidth())
    }
}
