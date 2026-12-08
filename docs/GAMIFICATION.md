# TallyHo – Gamification and game-style design

## Goals
Make small daily actions feel rewarding and fun for any age, without pressure. Everything is positive: you only ever gain
XP, and missing a day never takes anything away (your streak resets, but your XP, level and badges stay).

## Screens
- **Home:** weather at the top centre (can be hidden), a big **rank medal** in the middle with your buddy floating inside it, your rank
  title, an animated XP bar with a percentage, three quick stats (done today, best streak, perfect days), today's progress bar and the
  daily quests.
- **Habits:** one game card per habit (see below), a round tick button, and a colour guide.

## Rank medals
There is one medal image per rank. The colour changes and one more gem is added at every rank, and higher ranks get a sunburst.

| Level | Rank | Medal colour | Gems |
|---|---|---|---|
| 1 | Seedling | Green | 1 |
| 2 | Sprout | Teal | 2 |
| 3 | Explorer | Sky blue | 3 |
| 4 | Adventurer | Indigo | 4 |
| 5 | Hero | Purple | 5 |
| 6 | Champion | Orange | 6 |
| 7 | Master | Red | 7 |
| 8+ | Legend | Gold, double ring | 8 |

The buddy inside the medal grows too: Egg (levels 1-2), Chick (3-4), Fox (5-7), Owl (8-11), Dragon (12+).

## Habit cards
- **Grouped by type:** habits are sorted into groups by category (in the order of the colour key) with a heading per group, and are in alphabetical order inside a group.
- **Colour key:** a list at the top of the Habits page explains every habit colour and streak colour (it can be hidden).
- **Emblem:** a circle in the habit's category colour with the category emoji.
- **Percentage bar:** how much of the last 30 days the habit was done (a new habit is judged only over the days it has existed).
- **Streak number:** just a number, coloured by how long the streak is.
- **Tick button:** a big round button in the habit's colour.

### What the colours mean
**Habit colours are categories** (pick one when you create a habit):

| Colour | Category | Examples |
|---|---|---|
| Red | Fitness | exercise, sport, stretching |
| Orange | Nutrition | water, fruit, healthy meals |
| Green | Outdoors | walks, nature, sunshine |
| Blue | Learning | study, reading, new skills |
| Purple | Mind & Calm | sleep, meditation, journaling |
| Teal | Home & Life | chores, tidying, planning |

**Streak number colours** get hotter as the streak grows: grey (0), blue (1-2), green (3-6), orange (7-13), red (14-29), purple (30-99), gold (100+).

## Rules
| Element | Rule |
|---|---|
| Check-in XP | 10 base + 1 per streak day (max +10) + 5 if the weather is harsh |
| Daily quests | Check in on a habit +5, finish half of your habits +5, perfect day (all habits) +10 |
| Levels | `level = floor(sqrt(totalXp / 50)) + 1` (level 2 at 50 XP, level 3 at 200, level 4 at 450 ...) |
| Feedback | Confetti and a short vibration on check-in; confetti and a pop-up on level-ups and streak milestones |

## Badges (nine)
First Step, Perfect Day, Week Warrior (7-day streak), Dedicated (50 check-ins), Hero Rank (level 5), Month Master (30-day streak),
Quest Master (10 perfect days), Storm Warrior (5 check-ins in harsh weather) and Centurion (100-day streak).

## Everything is derived
XP is stored per check-in. Quest bonuses, total XP, level, perfect days, badges, streak colours and percentages are calculated from the
saved check-ins and your habit list each time, so they can never get out of sync and Undo removes exactly the right amount. The logic lives in
`data/Gamification.kt` and `data/HabitStyle.kt` (pure Kotlin, unit tested).

## Designed for all ages
- No ads, no purchases and no chance-based or loot-box rewards.
- No guilt messaging and no penalties for missed days.
- **Family-safe mode** (Settings) removes every internet feature: no weather request and no Friends tab. The weather can also be switched off on its own.
- The friends leaderboard is optional, uses anonymous sign-in and shares only a display name, level, XP and best streak.
- Colours are never the only signal: every number and bar also has text, and the screen-reader descriptions include the streak and percentage values.
- Younger children should use the app with an adult. If you publish an app like this for children, privacy law (for example the UK
  Children's Code and the US COPPA rules) applies, so keep online features off by default for under-13s and avoid free-text names.
- Display names on the leaderboard are free text, so only add people you know. A production app would filter names or use preset nicknames.
- Confetti and the buddy animation are short and subtle. A future improvement is to respect the system "remove animations" setting.
