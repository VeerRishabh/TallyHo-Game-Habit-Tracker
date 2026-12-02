# TallyHo – Test plan and results

Fill in the **Result** column as you test on a real device/emulator. Screenshot the passing automated tests too.

## Automated tests
| Suite | Type | Where | Covers |
|-------|------|-------|--------|
| HabitRepositoryTest (6) | JVM unit | test/data | add/trim, update, complete/undo, no duplicates, XP stored, cascade delete |
| StreakCalculatorTest (5) | JVM unit | test/data | basic current/longest streak rules |
| StreakCalculatorEdgeCaseTest (5) | JVM unit | test/data | single day, yesterday-only, gaps, 100 days, 2-day miss |
| GamificationTest (12) | JVM unit | test/data | XP awards, streak cap, weather bonus, levels, quest bonuses, perfect days, badges, titles, buddies, daily quests |
| ReminderTimeTest (4) | JVM unit | test/work | minutes until next reminder |
| WeatherRepositoryTest (9) | JVM unit | test/data | geocode + forecast, 30-min cache, force refresh, city not found, offline fallback, weather codes |
| FriendCodeTest / LeaderboardTest / SocialRepositoryTest (15) | JVM unit | test/social | code format, ranking and ties, join, add/duplicate/limit/self, leave (**Part B only**) |
| HabitDaoTest (4) | Instrumented | androidTest/data | real Room queries, cascade, duplicate ignore |
| HabitFormDialogTest (3) | Compose UI | androidTest/ui | button enabled state, trimming, edit prefill |

## Manual test cases
| # | Steps | Expected | Result |
|---|-------|----------|--------|
| 1 | Add habit "Read" | Appears on Today list, 0-day streak | |
| 2 | Add blank/space-only name | Add button stays disabled | |
| 3 | Type 45 characters in name | Input stops at 40 | |
| 4 | Tick habit | Checkbox ticked, snackbar with Undo, streak 1, XP +11 | |
| 5 | Tap Undo | Habit un-ticked, streak 0, XP back to previous | |
| 6 | Edit habit name/colour | Card updates, history kept | |
| 7 | Delete habit | Confirmation shown; habit and history removed | |
| 8 | Close and reopen app | Habits, ticks and XP still there | |
| 9 | Open habit detail | Stats and 28-day grid shown | |
| 10 | Delete habit while on its detail screen (via back) | No crash | |
| 11 | Progress tab with no habits | Shows 0%, trophies locked, no crash | |
| 12 | Turn reminder on (Android 13+) | Permission prompt appears | |
| 13 | Deny permission | Switch returns to off | |
| 14 | Reminder with all habits done | No notification | |
| 15 | Toggle dark theme | All screens readable | |
| 16 | Rotate device | State preserved | |
| 17 | TalkBack on Today screen | Reads habit, streak, weather and level | |
| 18 | Leave app open past midnight (or change device date) | Today list resets within ~30 s | |
| 19 | Settings > enter a city > Save | Weather card shows temperature, conditions and tip | |
| 20 | Enter a nonsense city | "couldn't find that city" message | |
| 21 | Reopen app within 30 min | Weather shows instantly from cache | |
| 22 | No city set (fresh install) | Card asks you to set a city in Settings | |
| 23 | Airplane mode with a saved city | Last weather shown with "Offline" note | |
| 24 | Airplane mode, no cached weather, then Retry online | Error with Retry; Retry loads | |
| 25 | Tick a habit while weather is harsh (rain/snow/freezing – or fake it in a debug build) | XP is +5 higher | |
| 26 | Level up (reach 50 XP) | Level changes to 2, bar resets | |
| 27 | Progress > Trophies | Earned badges full colour, locked faded | |
| 28 | *(Part B)* Join leaderboard with a name | Friend code appears | |
| 29 | *(Part B)* Add friend using their code on a 2nd device | Both appear on each other's leaderboard | |
| 30 | *(Part B)* Enter your own code / a wrong code / a code twice | Friendly error messages | |
| 31 | *(Part B)* Tick a habit, wait ~3 s, tap Refresh on the friend's phone | Your XP updated | |
| 32 | *(Part B)* Airplane mode on Friends tab | "Couldn't reach the leaderboard", no crash | |
| 33 | *(Part B)* Leave leaderboard | Profile removed; friend no longer sees you | |
| 34 | Check in on a habit | Confetti, a short vibration, the snackbar with Undo, and the XP bar animates up | |
| 35 | Daily quests card | "Check in" quest ticks after one habit, "half" after half, "perfect day" after all | |
| 36 | Finish every habit in a day | Perfect-day message on the player card and the Perfect Day badge unlocks | |
| 37 | Reach 50 XP | Level-up pop-up appears once with confetti; it does not reappear after restarting the app | |
| 38 | Undo a check-in that completed a quest | XP drops by the check-in XP and the quest bonus | |
| 39 | Restart the app with existing progress | No level-up pop-up appears at start-up | |
| 40 | Settings > Family-safe mode on | Weather card and Friends tab disappear; no network use | |
| 41 | Family-safe mode off again | Weather card and Friends tab return | |
| 42 | Look at the launcher | The purple Tallyho icon shows (round and square launcher shapes) | |

## Bugs found and fixed in week 7
1. **App left open past midnight showed yesterday's ticks.** "Today" was only recalculated when the database changed.
   Fix: `HabitViewModel.todayFlow` re-checks the date every 30 s and feeds it into the combined state.
2. **Habit names had no length limit** (long names broke the card layout). Fix: names capped at 40 characters with a
   live counter, and trimmed on save.
3. *(add your own findings here)*
