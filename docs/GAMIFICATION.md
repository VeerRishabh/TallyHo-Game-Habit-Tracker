# TallyHo – Gamification design

## Goals
Make small daily actions feel rewarding and fun for any age, without pressure. Everything is positive: you only ever gain
XP, and missing a day never takes anything away (your streak resets, but your XP, level and badges stay).

## Look and feel
- Purple-and-yellow colour scheme matched to the app icon, with rounder shapes and bolder headings.
- **Player card:** a buddy that grows with your level, your rank title, an animated XP bar and an encouraging message.
- **Feedback:** confetti and a short vibration on check-in, confetti and a pop-up on level-ups and streak milestones.

## Rules
| Element | Rule |
|---|---|
| Check-in XP | 10 base + 1 per streak day (max +10) + 5 if the weather is harsh |
| Daily quests | Check in on a habit +5, finish half of your habits +5, perfect day (all habits) +10 |
| Levels | `level = floor(sqrt(totalXp / 50)) + 1` (level 2 at 50 XP, level 3 at 200, level 4 at 450 ...) |
| Rank titles | Seedling, Sprout, Explorer, Adventurer, Hero, Champion, Master, Legend |
| Buddy | Egg (levels 1-2), Chick (3-4), Fox (5-7), Owl (8-11), Dragon (12+) |

## Badges (nine)
First Step, Perfect Day, Week Warrior (7-day streak), Dedicated (50 check-ins), Hero Rank (level 5), Month Master (30-day streak),
Quest Master (10 perfect days), Storm Warrior (5 check-ins in harsh weather) and Centurion (100-day streak).

## Everything is derived
XP is stored per check-in. Quest bonuses, total XP, level, perfect days and badges are calculated from the saved check-ins and your
habit list each time, so they can never get out of sync and Undo removes exactly the right amount. The logic lives in
`data/Gamification.kt` (pure Kotlin, unit tested in `GamificationTest`).

## Designed for all ages
- No ads, no purchases and no chance-based or loot-box rewards.
- No guilt messaging and no penalties for missed days.
- **Family-safe mode** (Settings) removes every internet feature: no weather request and no Friends tab.
- The friends leaderboard is optional, uses anonymous sign-in and shares only a display name, level, XP and best streak.
- Younger children should use the app with an adult. If you publish an app like this for children, privacy law (for example the UK
  Children's Code and the US COPPA rules) applies, so keep online features off by default for under-13s and avoid free-text names.
- Display names on the leaderboard are free text, so only add people you know. A production app would filter names or use preset nicknames.
- Confetti and the buddy animation are short and subtle. A future improvement is to respect the system "remove animations" setting.
