package com.example.tallyho.ui

import android.app.Activity
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * Controlled shutdown: asks before leaving, then closes every screen of the app (finishAffinity).
 * Nothing needs saving at this point because Room commits each change immediately; the ViewModel's coroutines are
 * cancelled automatically when the activity is destroyed, and the reminder stays scheduled on purpose.
 */
@Composable
fun ExitDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Leave TallyHo?") },
        text = { Text("Your habits and progress are already saved on this phone.") },
        confirmButton = {
            TextButton(onClick = {
                onDismiss()
                (context as? Activity)?.finishAffinity()
            }) { Text("Exit") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Stay") } }
    )
}
