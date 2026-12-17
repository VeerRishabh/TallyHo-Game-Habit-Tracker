package com.example.tallyho.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tallyho.HabitViewModel

@Composable
fun SettingsScreen(vm: HabitViewModel) {
    val context = LocalContext.current
    var showExit by remember { mutableStateOf(false) }
    val dark by vm.settings.darkTheme.collectAsStateWithLifecycle()
    val family by vm.settings.familyMode.collectAsStateWithLifecycle()
    val weatherOn by vm.settings.weatherEnabled.collectAsStateWithLifecycle()
    val savedCity by vm.settings.city.collectAsStateWithLifecycle()
    var cityInput by remember(savedCity) { mutableStateOf(savedCity) }
    val reminderOn by vm.settings.reminderEnabled.collectAsStateWithLifecycle()
    val hour by vm.settings.reminderHour.collectAsStateWithLifecycle()

    // Android 13+ requires the user to grant the notification permission at runtime.
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        vm.setReminder(granted, hour)
    }

    fun onReminderToggle(enabled: Boolean) {
        val needsPermission = enabled && Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        if (needsPermission) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        else vm.setReminder(enabled, hour)
    }

    Column(Modifier.padding(16.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(16.dp))

        Text("Weather location", style = MaterialTheme.typography.titleMedium)
        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = cityInput,
                onValueChange = { cityInput = it },
                label = { Text("City") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = { vm.setCity(cityInput.trim()) }, enabled = cityInput.trim() != savedCity) { Text("Save") }
        }
        Spacer(Modifier.height(16.dp))

        SettingRow("Show weather on Home") {
            Switch(checked = weatherOn && !family, onCheckedChange = { vm.setWeatherEnabled(it) }, enabled = !family)
        }
        SettingRow("Dark theme") { Switch(checked = dark, onCheckedChange = { vm.setDark(it) }) }
        SettingRow("Family-safe mode") { Switch(checked = family, onCheckedChange = { vm.setFamilyMode(it) }) }
        Text(
            "Turns off the weather card and the Friends tab, so nothing is sent over the internet. Good for younger players.",
            style = MaterialTheme.typography.bodySmall
        )
        SettingRow("Daily reminder") { Switch(checked = reminderOn, onCheckedChange = { onReminderToggle(it) }) }

        SettingRow("Reminder time") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { vm.setReminder(reminderOn, (hour + 23) % 24) }) { Text("\u2212") }
                Text("%02d:00".format(hour), style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = { vm.setReminder(reminderOn, (hour + 1) % 24) }) { Text("+") }
            }
        }

        Spacer(Modifier.height(24.dp))
        Button(onClick = { showExit = true }) { Text("Exit TallyHo") }
    }

    if (showExit) ExitDialog(onDismiss = { showExit = false })
}

@Composable
private fun SettingRow(label: String, control: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        control()
    }
}
