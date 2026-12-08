package com.example.tallyho.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tallyho.HabitViewModel
import com.example.tallyho.data.StreakTiers

@Composable
fun DetailScreen(vm: HabitViewModel, habitId: Long, onBack: () -> Unit) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val item = state.habits.firstOrNull { it.habit.id == habitId }

    Column(Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                item?.habit?.name ?: "Habit",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() }
            )
        }
        if (item == null) {
            Text("This habit no longer exists.", Modifier.padding(16.dp))
            return@Column
        }

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Current", "${item.currentStreak}", Modifier.weight(1f), Color(StreakTiers.forStreak(item.currentStreak).colorArgb))
            StatCard("Longest", "${item.longestStreak}", Modifier.weight(1f), Color(StreakTiers.forStreak(item.longestStreak).colorArgb))
            StatCard("Total", "${item.totalDone}", Modifier.weight(1f))
        }

        Spacer(Modifier.height(24.dp))
        Text("Last 28 days", style = MaterialTheme.typography.titleMedium)
        // Text summary of the grid (useful for screen readers, and nice for everyone else too)
        Text(
            "${(0L..27L).count { (state.today - it) in item.doneDays }} of 28 days completed",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(8.dp))

        val habitColor = Color(item.habit.colorArgb)
        // 4 rows x 7 columns, oldest day top-left, today bottom-right
        (27 downTo 0).map { state.today - it }.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                week.forEach { day ->
                    Box(
                        Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (day in item.doneDays) habitColor else MaterialTheme.colorScheme.surfaceVariant)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier, valueColor: Color = Color.Unspecified) {
    Card(modifier) {
        Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = valueColor)
            Text(label, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        }
    }
}
