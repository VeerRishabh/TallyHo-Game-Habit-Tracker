# TallyHo – Wireframes (low fidelity)

Redraw these by hand or in Figma/draw.io for your report – lecturers like to see real sketches.

## Home
```
+------------------------------+
|   ⛅ 12°C  Partly cloudy      |
|   London      [Hide weather] |
|                              |
|         ,-----------.        |
|        (   🐣 medal   )       |   <- rank medal image in the middle
|         `---/ \-----'        |
|          Explorer            |
|   Level 3 · Chick buddy      |
|  Level 3 [=====-----] Lv 4   |
|  [2/4 done][ 7 ][ 3 perfect] |
|  Today's habits  50%         |
|  [=========-----------]      |
|  [   Open my habits   ]      |
|  Daily quests                |
|  ✅ Check in      +5 XP      |
+------------------------------+
| Home|Habits|Progress|Friends |
+------------------------------+
```

## Habits
```
+------------------------------+
| My habits   2 of 4 done      |
| Colour key            [Hide] |
|  red Fitness · orange Nutrit.|
|  green Outdoors · blue Learn.|
|  0  1+  3+  7+  14+  30+ 100+|
| ● 💪 Fitness          1/2 done|
| (💪) Run 20 min      7   (✓) ⋮|
|  30 days [=======---] 73%    |
| (💪) Swim            0   ( ) ⋮|
|  30 days [==--------] 20%    |
| ● 📚 Learning         0/1 done|
| (📚) Read            0   ( ) ⋮|
|  30 days [==--------] 20%    |
|                        ( + ) |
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
| Progression   [7][14][30]    |
| 4 |      ,-o                 |
|   |   o-'     o--o   (solid  |
|   |_o'   - - - - - -  = done|
| 0 +-----------------  dashed |
|   1 Nov   8 Nov   15 Nov     |
| [Average][Best day][Trend]   |
| Last 7 days (bar chart)      |
|  ▂ ▅ █ ▃ █ █ ▆               |
| ‹   November 2026   ›        |
| Mon Tue Wed Thu Fri Sat Sun  |
| [1][2★][3][4★][5][6★][7]     |
| gold★ perfect · green some   |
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
