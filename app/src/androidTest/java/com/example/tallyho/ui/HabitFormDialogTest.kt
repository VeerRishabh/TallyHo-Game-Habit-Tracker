package com.example.tallyho.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HabitFormDialogTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun addButtonIsDisabledUntilNameIsEntered() {
        rule.setContent {
            MaterialTheme { HabitFormDialog("New habit", "Add", onDismiss = {}, onSave = { _, _ -> }) }
        }
        rule.onNodeWithText("Add").assertIsNotEnabled()
        rule.onNodeWithText("Habit name").performTextInput("Read")
        rule.onNodeWithText("Add").assertIsEnabled()
    }

    @Test
    fun saveReturnsTrimmedName() {
        var saved: String? = null
        rule.setContent {
            MaterialTheme { HabitFormDialog("New habit", "Add", onDismiss = {}, onSave = { name, _ -> saved = name }) }
        }
        rule.onNodeWithText("Habit name").performTextInput("  Read  ")
        rule.onNodeWithText("Add").performClick()
        assertEquals("Read", saved)
    }

    @Test
    fun editDialogStartsWithExistingName() {
        rule.setContent {
            MaterialTheme {
                HabitFormDialog(
                    "Edit habit", "Save", onDismiss = {}, onSave = { _, _ -> },
                    initialName = "Run", initialColor = HabitColors[1]
                )
            }
        }
        rule.onNodeWithText("Run").assertIsEnabled()
        rule.onNodeWithText("Save").assertIsEnabled()
    }
}
