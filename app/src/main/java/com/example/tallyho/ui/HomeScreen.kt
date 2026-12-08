package com.example.tallyho.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tallyho.HabitViewModel
import com.example.tallyho.data.StreakTiers

/**
 * Home: weather at the top centre (can be hidden), your rank medal in the middle, then your level progress,
 * quick stats, today's progress and the daily quests. The habits themselves live on the Habits page.
 */
@Composable
fun HomeScreen(vm: HabitViewModel, onOpenHabits: () -> Unit) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val game by vm.game.collectAsStateWithLifecycle()
    val weatherState by vm.weather.collectAsStateWithLifecycle()
    val family by vm.settings.familyMode.collectAsStateWithLifecycle()
    val weatherEnabled by vm.settings.weatherEnabled.collectAsStateWithLifecycle()

    val doneCount = state.habits.count { it.doneToday }
    val total = state.habits.size
    val dayProgress = if (total == 0) 0f else doneCount.toFloat() / total
    val animatedDay by animateFloatAsState(dayProgress, animationSpec = tween(600), label = "dayProgress")
    val percent = (dayProgress * 100).toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!family && weatherEnabled) {
            WeatherCard(
                state = weatherState,
                onRetry = { vm.loadWeather(force = true) },
                onHide = { vm.setWeatherEnabled(false) }
            )
            Spacer(Modifier.height(8.dp))
        }

        RankMedal(game)
        Text(
            game.title,
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.semantics { heading() }
        )
        Text("Level ${game.level} \u00B7 ${game.buddy.name} buddy", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(12.dp))
        XpBar(game)
        Spacer(Modifier.height(16.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatTile("Done today", "$doneCount/$total", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            StatTile(
                "Best streak",
                "${game.bestStreak}",
                Color(StreakTiers.forStreak(game.bestStreak).colorArgb),
                Modifier.weight(1f)
            )
            StatTile("Perfect days", "${game.perfectDays}", Color(0xFFB98700), Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp))

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Today\u2019s habits", style = MaterialTheme.typography.titleMedium)
                    Text("$percent%", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { animatedDay },
                    modifier = Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(7.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                if (total > 0 && doneCount == total) {
                    Spacer(Modifier.height(6.dp))
                    Text("Perfect day! You\u2019re on fire!", style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(12.dp))
                Button(onClick = onOpenHabits, modifier = Modifier.fillMaxWidth()) {
                    Text(if (total == 0) "Add my first habit" else "Open my habits")
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        QuestsCard(doneCount, total)
        Spacer(Modifier.height(8.dp))
    }
}
