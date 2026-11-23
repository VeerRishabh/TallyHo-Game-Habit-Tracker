package com.example.tallyho.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.tallyho.WeatherState

/** Today's weather (from the internet) with a habit-friendly tip. Handles every state: no city, loading, error... */
@Composable
fun WeatherCard(state: WeatherState, onRetry: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            when (state) {
                WeatherState.NoCity ->
                    Text("Set your city in Settings to see today\u2019s weather.", style = MaterialTheme.typography.bodyMedium)

                WeatherState.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(12.dp))
                    Text("Loading weather\u2026", style = MaterialTheme.typography.bodyMedium)
                }

                is WeatherState.Success -> {
                    val w = state.weather
                    val tip = if (w.outdoorFriendly) "Great weather for a walk, run or ride!"
                    else "Not ideal outside \u2013 an indoor habit might suit today."
                    Row(
                        Modifier.semantics(mergeDescendants = true) {
                            contentDescription =
                                "Weather in ${w.city}: ${w.temperatureC} degrees Celsius, ${w.description}. $tip"
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(w.emoji, style = MaterialTheme.typography.headlineMedium)
                        Column(Modifier.padding(start = 12.dp)) {
                            Text(
                                "${w.temperatureC}\u00B0C \u00B7 ${w.description} \u00B7 ${w.city}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(tip, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (state.stale) {
                        Text("Offline \u2013 showing the last update", style = MaterialTheme.typography.labelSmall)
                    }
                    Text("Weather data by Open-Meteo.com", style = MaterialTheme.typography.labelSmall)
                }

                WeatherState.CityNotFound ->
                    Text(
                        "We couldn\u2019t find that city. Check the spelling in Settings.",
                        style = MaterialTheme.typography.bodyMedium
                    )

                WeatherState.Error -> Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Couldn\u2019t load the weather.", style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = onRetry) { Text("Retry") }
                }
            }
        }
    }
}
