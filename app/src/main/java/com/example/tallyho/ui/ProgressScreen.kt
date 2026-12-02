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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProgressScreen(vm: HabitViewModel) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val game by vm.game.collectAsStateWithLifecycle()
    val rates = state.dayRates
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
        Text("Consistency heatmap (5 weeks)", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        (34 downTo 0).map { today - it }.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                week.forEach { day ->
                    val rate = rates[day] ?: 0f
                    Box(
                        Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (rate == 0f) MaterialTheme.colorScheme.surfaceVariant
                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f + 0.75f * rate)
                            )
                    )
                }
            }
        }
        Text("Darker = more of your habits completed that day.", style = MaterialTheme.typography.bodySmall)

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
