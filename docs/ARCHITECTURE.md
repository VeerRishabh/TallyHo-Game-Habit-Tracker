# TallyHo – Architecture

## Layers (MVVM + Repository)
```mermaid
flowchart TD
    UI["Compose screens\nHome · Habits · Detail · Progress · Friends · Settings"] -->|user actions| VM["HabitViewModel"]
    VM -->|"UiState / GameState / WeatherState / SocialState (StateFlow)"| UI
    VM --> Repo["HabitRepository"]
    Repo --> DAO["HabitDao"]
    DAO --> DB[("Room / SQLite\nhabits, completions + xp")]
    VM --> Game["Gamification\nXpCalculator"]
    VM --> Settings["SettingsStore\n(SharedPreferences)"]
    VM --> Sched["ReminderScheduler"]
    Sched --> WM["WorkManager"]
    WM --> Worker["ReminderWorker"]
    Worker --> DAO
    Worker --> Notif["Notification"]
    VM --> WRepo["WeatherRepository"]
    WRepo --> Geo["GeocodingApi (Retrofit)"]
    WRepo --> Fc["ForecastApi (Retrofit)"]
    Geo --> Web(["Open-Meteo.com"])
    Fc --> Web
    WRepo --> WCache["Weather cache\n(SharedPreferences)"]
    VM --> SRepo["SocialRepository"]
    SRepo --> Backend["SocialBackend\n(FirebaseBackend)"]
    Backend --> Fire(["Firebase Auth +\nCloud Firestore"])
```
Paste the Mermaid text into https://mermaid.live to export a PNG for your report.

## Data model
| Table | Columns |
|-------|---------|
| habits | id (PK), name, colorArgb, frequency, createdEpochDay |
| completions | habitId (FK -> habits.id, CASCADE), epochDay, xp, weatherBonus — composite PK (habitId, epochDay) |

Dates are stored as epoch days so streak maths is integer arithmetic. Total XP is the sum of `completions.xp`.

Cloud Firestore (friends only): `users/{uid}` = displayName, friendCode, xp, level, bestStreak, updatedAt;
`users/{uid}/friends/{friendUid}` = addedAt.

## Data flow (ticking a habit)
1. User taps the checkbox -> `HabitsScreen` calls `vm.setDone(item, true)`.
2. ViewModel works out the XP (`XpCalculator.award`, with the weather bonus if the current weather is harsh) and calls
   `repo.setCompleted(...)` -> `dao.insertCompletion`.
3. Room re-emits `observeCompletions()`; `combine` rebuilds `UiState` (streaks, rates) and `GameState` (XP, level, badges).
4. Compose redraws. If joined to the leaderboard, the new stats are pushed to Firestore 2 s later (debounced).

## Key design decisions
- **Unidirectional data flow:** the UI sends events up and renders state down.
- **Pure, testable logic:** `StreakCalculator`, `XpCalculator`, `WeatherCodes`, `ReminderTime`, `Leaderboard` have no Android dependencies.
- **Interfaces at the edges:** `HabitDao`, `WeatherApi`/`ForecastApi`, `WeatherCache`, `SocialBackend` are interfaces, so repositories are
  tested with fakes (no device, no internet, no Firebase).
- **Derived gamification state:** XP/level/badges are computed from completions, so they can never get out of sync with the data
  (and Undo just works).
- **Offline-first networking:** weather is cached (30 min) and falls back to the last result; the network is never required for the core app.
- **Privacy by design:** anonymous Firebase sign-in; only name, level, XP and best streak are shared; "Leave leaderboard" deletes server data.
- **WorkManager** (not AlarmManager): survives app closes and reboots; trade-off is that timing is approximate.

## Limitations / future work
- Only daily habits (the `frequency` column is reserved for weekly/custom schedules).
- Reminder time is global rather than per habit.
- Friend search relies on Firestore rules that let signed-in users read profiles; a production app would use a Cloud Function for code lookup.
- Leaderboard updates on refresh/after a short delay rather than in real time; max 10 friends.
- Cannot back-fill missed days; no data export or cloud backup of habits.
