# Week 4 (16–20 Nov): Streak logic, habit detail screen, XP and levels (gamification)

## Steps
1. Add `data/StreakCalculator.kt` and `data/Gamification.kt`.
2. Add the tests `StreakCalculatorTest.kt` and `GamificationTest.kt` (-> `app/src/test/.../data/`).
3. **Replace** `HabitViewModel.kt`, `MainActivity.kt`, `ui/TodayScreen.kt`.
4. Add `ui/DetailScreen.kt`.
5. Run the unit tests, then the app: cards show a 🔥 streak, a **Level / XP bar** sits under the progress bar,
   tapping a card opens the detail screen, and ticking a habit shows the snackbar; on a 7/30/100-day streak you
   get a milestone dialog.
   (To see a milestone quickly while testing, temporarily change `MILESTONES` to `setOf(1, 7, 30, 100)`.)
6. Commit:
   ```
   git add .
   git commit -m "Week 4: streak logic, detail screen, XP and levels"
   ```

## How the streak logic works
- **`StreakCalculator`** is plain Kotlin with no Android classes, so it is easy to test.
  - `currentStreak`: start at today (or yesterday if today isn't ticked yet) and walk backwards while each day is in
    the set. The streak is not broken until a whole day is missed.
  - `longestStreak`: sort the days, then scan once, counting runs of consecutive days.
- **`HabitViewModel`** groups completions by habit and builds a richer `HabitUi` (current/longest streak, total, done
  days). Milestones are detected in `setDone`: the new streak would be `currentStreak + 1`; if that is 7, 30 or 100
  a message is published and `TodayScreen` shows it in a dialog.
- **Detail route** `detail/{id}` takes a `Long`; `DetailScreen` finds the habit in the shared `uiState`, so it updates live.

## How the gamification works
- **XP per check-in** = 10 base + 1 per streak day (capped at +10) [+5 weather bonus, added in week 6].
  The amount is stored on the completion row, so un-ticking (Undo) removes exactly that XP.
- **Levels:** `level = floor(sqrt(totalXp / 50)) + 1`. Level 2 needs 50 XP, level 3 needs 200, level 4 needs 450 ...
  Each level takes longer than the last, which keeps early levels fast and later ones meaningful.
- **`Gamification.compute`** turns the list of completions into a `GameState` (total XP, level, progress to next
  level, badges). The ViewModel exposes it as `game`, recomputed whenever completions or streaks change.
- **Badges:** First Step, Week Warrior (7-day streak), Month Master (30), Centurion (100), Dedicated (50 check-ins) and
  Storm Warrior (unlocks with the week 6 weather bonus). They are shown on the Progress screen from week 5.
- **Why compute instead of store?** Totals derived from the completions can never get out of sync with the data.

## Done when
- Streak and gamification tests pass; XP rises when you tick a habit and falls when you Undo.
