package com.example.tallyho.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tallyho.data.HabitCategories
import com.example.tallyho.data.HabitCategory

/** The saved habit colours. Each one is a category (see HabitCategories), so the colour has a meaning. */
val HabitColors = HabitCategories.all.map { it.colorArgb }

private const val MAX_NAME_LENGTH = 40

/** One dialog used for both "New habit" and "Edit habit". Picking a category sets the habit's colour. */
@Composable
fun HabitFormDialog(
    title: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onSave: (String, Int) -> Unit,
    initialName: String = "",
    initialColor: Int = HabitColors[0]
) {
    var name by remember { mutableStateOf(initialName) }
    var color by remember { mutableStateOf(initialColor) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= MAX_NAME_LENGTH) name = it },
                    label = { Text("Habit name") },
                    singleLine = true,
                    supportingText = { Text("${name.length}/$MAX_NAME_LENGTH") }
                )
                Spacer(Modifier.height(12.dp))
                Text("Category (the colour shows what it is about)", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(8.dp))
                HabitCategories.all.chunked(3).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        rowItems.forEach { category ->
                            CategoryOption(
                                category = category,
                                selected = category.colorArgb == color,
                                modifier = Modifier.weight(1f),
                                onClick = { color = category.colorArgb }
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name.trim(), color) }, enabled = name.isNotBlank()) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun CategoryOption(category: HabitCategory, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val categoryColor = Color(category.colorArgb)
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) categoryColor.copy(alpha = 0.25f) else Color.Transparent)
            .then(
                if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, RoundedCornerShape(14.dp))
                else Modifier.border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(34.dp).clip(CircleShape).background(categoryColor),
            contentAlignment = Alignment.Center
        ) {
            Text(category.emoji, fontSize = 18.sp)
        }
        Text(
            category.name,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            maxLines = 2,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
