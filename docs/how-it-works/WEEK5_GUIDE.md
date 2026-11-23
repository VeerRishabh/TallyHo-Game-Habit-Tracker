# Week 5 (23–27 Nov): Progress screen and WorkManager reminders

## Steps
1. **Replace** `HabitViewModel.kt` and the two placeholder screens `ui/ProgressScreen.kt`, `ui/SettingsScreen.kt`.
2. Add `SettingsStore.kt`, `work/ReminderTime.kt`, `work/ReminderWorker.kt`.
3. Add the test `ReminderTimeTest.kt` to `app/src/test/.../work/`.
4. Make sure the `POST_NOTIFICATIONS` permission from week 1 is in your manifest.
5. Run the app. Progress now shows percentages, a 7-day bar chart and a heatmap. In Settings, switch on the
   daily reminder (accept the permission on Android 13+).
6. **Test the notification quickly:** set the reminder hour to the *next* hour, leave at least one habit unticked, wait.
   WorkManager is approximate, so it may arrive a few minutes late. (In Android Studio you can also use
   App Inspection > Background Task Inspector to run the work immediately.)
7. Commit:
   ```
   git add .
   git commit -m "Week 5: progress screen and WorkManager reminders"
   ```

## How it works
- **Progress data:** the ViewModel builds `dayRates`, a map of day -> fraction of habits completed (only counting
  habits that already existed that day). The screen averages the last 7 / 30 days for the two percentages, draws
  bars whose heights are proportional to the rate, and colours each heatmap cell with the primary colour at a
  transparency that grows with the rate.
- **Trophies:** the bottom of the Progress screen shows your level and XP plus a grid of badges from
  `vm.game`; locked badges are faded and every badge has a screen-reader description ("... Earned" / "... Locked").
- **`SettingsStore`:** stores reminder on/off and hour in SharedPreferences and exposes them as `StateFlow`s.
- **`ReminderTime`:** pure function that works out minutes until the next HH:00 (today or tomorrow) — unit tested.
- **`ReminderScheduler`:** enqueues a unique `PeriodicWorkRequest` (every 24 h) with an initial delay so the first
  run lands at the chosen hour. `UPDATE` replaces the old schedule when the hour changes; switching off cancels it.
- **`ReminderWorker`:** runs in the background (even if the app is closed). It asks the database how many habits
  are not yet done today and only posts a notification if there are some. Android 13+ needs the runtime
  permission, which `SettingsScreen` requests when the user turns the reminder on.

## Done when
- 4 ReminderTime tests pass, percentages and charts render, and one test notification has appeared.
