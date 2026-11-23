# TallyHo – Wireframes (low fidelity)

Redraw these by hand or in Figma/draw.io for your report – lecturers like to see real sketches.

## Today (home)
```
+------------------------------+
| Today                        |
| 2 of 4 done                  |
| [=========-----------]       |
| ⛅ 12°C Partly cloudy London |
|   Great weather for a walk!  |
| Level 3        240 XP        |
| [======--------]             |
|                              |
| (o) Read 20 min   [x] ✎ 🗑   |
|     🔥 5-day streak          |
| (o) Exercise      [ ] ✎ 🗑   |
|     🔥 0-day streak          |
|                        ( + ) |
+------------------------------+
| Today|Progress|Friends|Sett. |
+------------------------------+
```

## Add / Edit habit (dialog)
```
+------------------------------+
| New habit                    |
| [ Habit name______ ] 0/40    |
| (red)(orange)(green)(blue).. |
|            [Cancel] [Add]    |
+------------------------------+
```

## Habit detail
```
+------------------------------+
| <- Read 20 min               |
| [ 5 ]   [ 14 ]   [ 32 ]      |
| Current Longest   Total      |
| Last 28 days                 |
| ▢▢■■▢■■                      |
| ...                          |
+------------------------------+
```

## Progress (with trophies)
```
+------------------------------+
| Progress                     |
| [ 78% ]        [ 64% ]       |
| Last 7 days (bar chart)      |
|  ▂ ▅ █ ▃ █ █ ▆               |
| Consistency heatmap (5 wks)  |
| Trophies  Level 3 · 240 XP   |
| [🌱 First] [🔥 Week]         |
| [🏅 Month] [⛈ Storm]  (locked|
|                  = faded)    |
+------------------------------+
```

## Friends
```
+------------------------------+
| Friends                      |
| Your friend code  K7MQ4X     |
| Level 3 · 240 XP [Share code]|
| Add a friend [code____][Add] |
| Leaderboard        [Refresh] |
| #1 Ava (Lv 5)    820 XP      |
| #2 You (Lv 3)    240 XP      |
| #3 Sam (Lv 2)    120 XP  🗑  |
| [Leave leaderboard]          |
+------------------------------+
```

## Settings
```
+------------------------------+
| Settings                     |
| Weather location             |
| [ City_______ ]   [Save]     |
| Dark theme            [ o ]  |
| Daily reminder        [ o ]  |
| Reminder time    -  20:00  + |
+------------------------------+
```

## Interaction dialogues
- Tick habit -> snackbar "Read 20 min done  [Undo]" (+ XP awarded)
- Tap delete -> confirm dialog "Delete habit? ... [Cancel] [Delete]"
- Reach 7/30/100 days -> "Milestone reached!" dialog
- Leave leaderboard -> confirm dialog
