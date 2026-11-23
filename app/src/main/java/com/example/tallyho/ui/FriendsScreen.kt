package com.example.tallyho.ui

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tallyho.HabitViewModel
import com.example.tallyho.social.RankedProfile
import com.example.tallyho.social.SocialRepository

@Composable
fun FriendsScreen(vm: HabitViewModel) {
    val state by vm.social.collectAsStateWithLifecycle()
    val game by vm.game.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var nameInput by remember { mutableStateOf("") }
    var codeInput by remember { mutableStateOf("") }
    var confirmLeave by remember { mutableStateOf(false) }

    LaunchedEffect(state.joined) { if (state.joined) vm.refreshLeaderboard() }

    Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("Friends", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(12.dp))

        if (!state.joined) {
            Text(
                "Compete with friends! Join the leaderboard to get a friend code, then add your friends\u2019 codes " +
                    "to compare XP, levels and best streaks.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Privacy: only your display name, level, XP and best streak are shared. " +
                    "Habit names and history stay on this phone.",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = nameInput,
                onValueChange = { if (it.length <= 20) nameInput = it },
                label = { Text("Display name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Button(onClick = { vm.joinLeaderboard(nameInput) }, enabled = !state.loading && nameInput.isNotBlank()) {
                Text("Join leaderboard")
            }
        } else {
            val me = state.me
            if (me != null) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Your friend code", style = MaterialTheme.typography.labelMedium)
                        Text(me.friendCode, style = MaterialTheme.typography.headlineMedium)
                        Text("Level ${game.level} \u00B7 ${game.totalXp} XP", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Add me on TallyHo! My friend code: ${me.friendCode}")
                            }
                            context.startActivity(Intent.createChooser(send, "Share friend code"))
                        }) { Text("Share code") }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("Add a friend", style = MaterialTheme.typography.titleMedium)
            Row(
                Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { if (it.length <= 8) codeInput = it },
                    label = { Text("Friend code") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { vm.addFriend(codeInput); codeInput = "" },
                    enabled = !state.loading && codeInput.isNotBlank()
                ) { Text("Add") }
            }

            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Leaderboard", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (state.loading) CircularProgressIndicator(Modifier.padding(end = 8.dp), strokeWidth = 2.dp)
                TextButton(onClick = { vm.refreshLeaderboard() }, enabled = !state.loading) { Text("Refresh") }
            }
            state.board.forEach { entry ->
                LeaderboardRow(entry, onRemove = { vm.removeFriend(entry.profile.uid) })
                Spacer(Modifier.height(6.dp))
            }
            if (state.board.size <= 1 && !state.loading) {
                Text("Add a friend with their code to start competing.", style = MaterialTheme.typography.bodySmall)
            }
            Text(
                "You can have up to ${SocialRepository.MAX_FRIENDS} friends.",
                style = MaterialTheme.typography.labelSmall
            )

            Spacer(Modifier.height(16.dp))
            TextButton(onClick = { confirmLeave = true }) { Text("Leave leaderboard") }
        }

        state.message?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
        }
    }

    if (confirmLeave) {
        AlertDialog(
            onDismissRequest = { confirmLeave = false },
            title = { Text("Leave leaderboard?") },
            text = { Text("Your profile and friend list will be deleted from the server. Your habits stay on this phone.") },
            confirmButton = { TextButton(onClick = { vm.leaveLeaderboard(); confirmLeave = false }) { Text("Leave") } },
            dismissButton = { TextButton(onClick = { confirmLeave = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun LeaderboardRow(entry: RankedProfile, onRemove: () -> Unit) {
    val p = entry.profile
    Card(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            contentDescription = "Rank ${entry.rank}, ${p.displayName}${if (entry.isMe) ", you" else ""}, " +
                "level ${p.level}, ${p.xp} experience points, best streak ${p.bestStreak} days"
        },
        colors = if (entry.isMe) CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        else CardDefaults.cardColors()
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("#${entry.rank}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.width(40.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    p.displayName + if (entry.isMe) " (you)" else "",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    "Level ${p.level} \u00B7 \uD83D\uDD25 best ${p.bestStreak}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text("${p.xp} XP", style = MaterialTheme.typography.titleSmall)
            if (!entry.isMe) {
                IconButton(onClick = onRemove) {
                    Icon(Icons.Default.Delete, contentDescription = "Remove ${p.displayName}")
                }
            }
        }
    }
}
