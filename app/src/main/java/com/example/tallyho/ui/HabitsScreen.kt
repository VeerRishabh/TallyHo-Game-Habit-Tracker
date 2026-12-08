package com.example.tallyho.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tallyho.HabitUi
import com.example.tallyho.HabitViewModel
import com.example.tallyho.data.Habit
import com.example.tallyho.data.HabitCategories
import com.example.tallyho.data.HabitCategory
import com.example.tallyho.data.HabitGrouping
import com.example.tallyho.data.StreakTiers
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** The Habits page: every habit as a game card with a 30-day percentage bar and a colour-coded streak number. */
@Composable
fun HabitsScreen(vm: HabitViewModel, onOpen: (Long) -> Unit) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    var showAdd by remember { mutableStateOf(false) }
    var toEdit by remember { mutableStateOf<Habit?>(null) }
    var toDelete by remember { mutableStateOf<Habit?>(null) }

    val doneCount = state.habits.count { it.doneToday }
    val total = state.habits.size
    // Habits grouped by type (category), in the same order as the colour key
    val groups = HabitGrouping.byCategory(state.habits, { it.habit.colorArgb }, { it.habit.name })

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
            contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp)
        ) {
            item {
                Column {
                    Text(
                        "My habits",
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text("$doneCount of $total done today", style = MaterialTheme.typography.bodyMedium)
                }
            }
            item { ColourGuideCard() }
            if (state.habits.isEmpty()) {
                item {
                    Column {
                        Text("No habits yet", style = MaterialTheme.typography.titleMedium)
                        Text("Tap the + button to add your first habit and start a streak.")
                    }
                }
            } else {
                groups.forEach { group ->
                    item(key = "header-${group.category?.name ?: "custom"}") {
                        CategoryHeader(
                            category = group.category,
                            doneInGroup = group.items.count { it.doneToday },
                            total = group.items.size
                        )
                    }
                    items(group.items, key = { it.habit.id }) { item ->
                        HabitGameCard(
                            item = item,
                            onClick = { onOpen(item.habit.id) },
                            onEdit = { toEdit = item.habit },
                            onDelete = { toDelete = item.habit },
                            onToggle = { checked ->
                                vm.setDone(item, checked)
                                if (checked) {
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
private fun HabitGameCard(
    item: HabitUi,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggle: (Boolean) -> Unit
) {
    val category = HabitCategories.forColor(item.habit.colorArgb)
    val color = Color(item.habit.colorArgb)
    val streakColor = Color(StreakTiers.forStreak(item.currentStreak).colorArgb)
    val animatedRate by animateFloatAsState(item.completion30, animationSpec = tween(600), label = "rate")
    val percent = (item.completion30 * 100).roundToInt()
    var menuOpen by remember { mutableStateOf(false) }

    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Emblem: its colour and emoji show the category
                Box(
                    Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.2f))
                        .border(2.dp, color, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(category?.emoji ?: "\u2B50", fontSize = 26.sp)
                }
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text(
                        item.habit.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(category?.name ?: "Custom", style = MaterialTheme.typography.labelMedium)
                }
                // Streak: just a number, coloured by how long it is
                Column(
                    Modifier
                        .padding(end = 8.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Streak: ${item.currentStreak} days"
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "${item.currentStreak}",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = streakColor
                    )
                    Text("streak", style = MaterialTheme.typography.labelSmall)
                }
                CheckButton(checked = item.doneToday, color = color, habitName = item.habit.name, onToggle = onToggle)
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More options for ${item.habit.name}")
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(text = { Text("Edit") }, onClick = { menuOpen = false; onEdit() })
                        DropdownMenuItem(text = { Text("Delete") }, onClick = { menuOpen = false; onDelete() })
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            // Percentage bar: how much of the last 30 days this habit was done
            Row(
                Modifier.semantics(mergeDescendants = true) {
                    contentDescription = "Last 30 days: $percent percent completed"
                },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("30 days", style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.width(8.dp))
                LinearProgressIndicator(
                    progress = { animatedRate },
                    modifier = Modifier.weight(1f).height(12.dp).clip(RoundedCornerShape(6.dp)),
                    color = color,
                    trackColor = color.copy(alpha = 0.2f)
                )
                Spacer(Modifier.width(8.dp))
                Text("$percent%", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** A big round tick button in the habit's own colour. */
@Composable
private fun CheckButton(checked: Boolean, color: Color, habitName: String, onToggle: (Boolean) -> Unit) {
    Box(
        Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (checked) color else Color.Transparent)
            .border(3.dp, color, CircleShape)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onToggle)
            .semantics { contentDescription = "Mark $habitName as done" },
        contentAlignment = Alignment.Center
    ) {
        if (checked) Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
    }
}

/** Heading above each group of habits: the category colour, emoji, name and how many are done. */
@Composable
private fun CategoryHeader(category: HabitCategory?, doneInGroup: Int, total: Int) {
    val color = category?.let { Color(it.colorArgb) } ?: MaterialTheme.colorScheme.outline
    val name = category?.name ?: "Custom"
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .semantics(mergeDescendants = true) {
                heading()
                contentDescription = "$name: $doneInGroup of $total done"
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(14.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(8.dp))
        Text("${category?.emoji ?: "\u2B50"} $name", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Text("$doneInGroup/$total done", style = MaterialTheme.typography.labelMedium)
    }
}

/** The colour key: what every habit colour and every streak colour means. Can be hidden. */
@Composable
private fun ColourGuideCard() {
    var expanded by rememberSaveable { mutableStateOf(true) }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Colour key",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f).semantics { heading() }
                )
                TextButton(onClick = { expanded = !expanded }) { Text(if (expanded) "Hide" else "Show") }
            }
            if (expanded) {
                Text("Habit colours = type of habit (your habits below are grouped this way):", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(4.dp))
                HabitCategories.all.forEach { c ->
                    Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(18.dp).clip(CircleShape).background(Color(c.colorArgb)))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "${c.emoji} ${c.name}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(124.dp)
                        )
                        Text(c.meaning, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Streak number colours (days in a row):", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    StreakTiers.all.forEach { tier ->
                        Text(
                            tier.label,
                            color = Color(tier.colorArgb),
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}
