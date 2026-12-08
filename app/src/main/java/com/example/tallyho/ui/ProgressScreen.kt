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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tallyho.HabitViewModel
import com.example.tallyho.data.Badge
import com.example.tallyho.data.HabitDays
import com.example.tallyho.data.HabitSeries
import com.example.tallyho.data.Trend
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProgressScreen(vm: HabitViewModel) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val game by vm.game.collectAsStateWithLifecycle()
    val rates = state.dayRates
    var range by remember { mutableIntStateOf(14) } // days shown on the line chart
    val today = state.today

    fun average(days: Int): Int =
        ((0 until days).map { rates[today - it] ?: 0f }.average() * 100).roundToInt()

    Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("Progress", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(16.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SummaryCard("This week", "${average(7)}%", Modifier.weight(1f))
            SummaryCard("Last 30 days", "${average(30)}%", Modifier.weight(1f))
        }

        // ---- Progression: line chart of habits completed per day ----
        val points = HabitSeries.dailyPoints(
            state.habits.map { HabitDays(it.habit.createdEpochDay, it.doneDays) },
            today,
            range
        )
        val trend = HabitSeries.trend(points)
        Spacer(Modifier.height(24.dp))
        Text("Progression", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
        Text("Habits you completed each day", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(7, 14, 30).forEach { days ->
                FilterChip(selected = range == days, onClick = { range = days }, label = { Text("$days days") })
            }
        }
        Spacer(Modifier.height(8.dp))
        HabitsLineChart(points)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniStat("Average", "${"%.1f".format(HabitSeries.averageDone(points))} a day", Modifier.weight(1f))
            MiniStat("Best day", "${HabitSeries.bestDay(points)}", Modifier.weight(1f))
            MiniStat(
                "Trend",
                when (trend) {
                    Trend.UP -> "\u25B2 Rising"
                    Trend.STEADY -> "\u25CF Steady"
                    Trend.DOWN -> "\u25BC Dipping"
                },
                Modifier.weight(1f)
            )
        }
        if (trend == Trend.DOWN) {
            Text("Every tick counts \u2013 you can bounce back!", style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(24.dp))
        Text("Last 7 days", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth().height(160.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            (6 downTo 0).map { today - it }.forEach { day ->
                val rate = rates[day] ?: 0f
                val label = LocalDate.ofEpochDay(day).dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                Column(
                    Modifier.weight(1f).semantics(mergeDescendants = true) {
                        contentDescription = "$label: ${(rate * 100).roundToInt()} percent of habits completed"
                    },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height((110 * rate).dp.coerceAtLeast(3.dp))
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Text(label, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Text(
            "Calendar",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() }
        )
        Text("Gold = perfect day, green = some habits done", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(8.dp))
        MonthCalendar(state.habits.map { HabitDays(it.habit.createdEpochDay, it.doneDays) }, today)

        Spacer(Modifier.height(24.dp))
        Text("Trophies", style = MaterialTheme.typography.titleMedium)
        Text(
            "Level ${game.level} ${game.title} \u00B7 ${game.totalXp} XP \u00B7 ${game.perfectDays} perfect days",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(8.dp))
        game.badges.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { BadgeCard(it, Modifier.weight(1f)) }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SummaryCard(label: String, value: String, modifier: Modifier) {
    Card(modifier) {
        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineMedium)
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun BadgeCard(badge: Badge, modifier: Modifier) {
    Card(
        modifier.alpha(if (badge.earned) 1f else 0.4f).semantics(mergeDescendants = true) {
            contentDescription = "${badge.title}: ${badge.description}. ${if (badge.earned) "Earned" else "Locked"}"
        }
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(badge.emoji, style = MaterialTheme.typography.headlineMedium)
            Text(badge.title, style = MaterialTheme.typography.titleSmall)
            Text(badge.description, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier) {
    Card(modifier) {
        Column(Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleMedium)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}
