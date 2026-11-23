# Week 3 (9–13 Nov): Today screen, add/edit form, navigation  — CW1 due 13 Nov!

## Steps
1. Copy `HabitViewModel.kt` and `MainActivity.kt` into `app/src/main/java/com/example/tallyho/`
   (replace the Week 1 MainActivity).
2. Copy the four files in `ui/` into `.../tallyho/ui/`.
3. Run the app. You should be able to: add a habit, tick it (with Undo), edit it, delete it (with
   confirmation) and switch between three tabs. Habits survive closing the app.
4. Commit:
   ```
   git add .
   git commit -m "Week 3: Today screen, add/edit form and navigation"
   ```

## How it works
- **`MainActivity` + `NavHost`:** a `Scaffold` with a bottom `NavigationBar` and a `NavHost` that swaps between
  the `today`, `progress` and `settings` destinations. The bar is hidden on any other route (the detail screen
  added next week).
- **`HabitViewModel`:** `combine(habits, completions)` merges the two Room flows into one `UiState`
  (a list of `HabitUi` = habit + "is it done today?"). `stateIn(...)` turns it into a `StateFlow` that Compose
  collects. Every user action calls a `viewModelScope.launch { repo... }`, and because Room flows re-emit,
  the screen refreshes automatically — the UI never edits its own list.
- **`TodayScreen`:** reads state with `collectAsStateWithLifecycle()`, shows a progress bar and a `LazyColumn` of
  cards. Dialog visibility is local UI state (`showAdd`, `toEdit`, `toDelete`).
- **Undo snackbar:** after ticking, a coroutine shows a snackbar; if "Undo" is pressed it un-ticks the habit.
- **`HabitFormDialog`:** one reusable dialog for both New and Edit (the edit version passes the initial name
  and colour).
- **Placeholders:** `ProgressScreen` and `SettingsScreen` just show text so navigation is complete now;
  they are replaced in week 5.

## Before you submit CW1 (13 Nov)
This week is also your CW1 deadline: export the proposal + badges as one PDF.
