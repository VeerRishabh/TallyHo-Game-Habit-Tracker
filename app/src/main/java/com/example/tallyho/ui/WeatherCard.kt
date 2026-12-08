package com.example.tallyho.ui

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.tallyho.WeatherState

/**
 * Today's weather, centred at the top of the Home screen. Handles every state (no city, loading, success, offline,
 * city not found, error) and has a "Hide weather" button; it can be switched back on in Settings.
 */
@Composable
fun WeatherCard(state: WeatherState, onRetry: () -> Unit, onHide: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (state) {
                WeatherState.NoCity -> Text(
                    "Set your city in Settings to see today\u2019s weather.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )

                WeatherState.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(12.dp))
                    Text("Loading weather\u2026", style = MaterialTheme.typography.bodyMedium)
                }

                is WeatherState.Success -> {
                    val w = state.weather
                    val tip = if (w.outdoorFriendly) "Great weather for a walk, run or ride!"
                    else "Not ideal outside \u2013 an indoor habit might suit today."
                    Column(
                        Modifier.semantics(mergeDescendants = true) {
                            contentDescription =
                                "Weather in ${w.city}: ${w.temperatureC} degrees Celsius, ${w.description}. $tip"
                        },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(w.emoji, style = MaterialTheme.typography.headlineLarge)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("${w.temperatureC}\u00B0C", style = MaterialTheme.typography.headlineMedium)
                                Text(w.description, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        Text(w.city, style = MaterialTheme.typography.titleSmall)
                        Text(tip, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                    }
                    if (state.stale) {
                        Text("Offline \u2013 showing the last update", style = MaterialTheme.typography.labelSmall)
                    }
                }

                WeatherState.CityNotFound -> Text(
                    "We couldn\u2019t find that city. Check the spelling in Settings.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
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
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                // Open-Meteo asks for a link next to the data, so the credit opens their website
                Text(
                    "Weather data by Open-Meteo.com",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f).clickable { uriHandler.openUri("https://open-meteo.com/") }
                )
                TextButton(onClick = onHide) { Text("Hide weather") }
            }
        }
    }
}
