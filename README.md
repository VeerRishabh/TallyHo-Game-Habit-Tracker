# TallyHo

A habit tracker for Android that makes consistency feel like a game. Create daily habits, tick them off with one tap,
build streaks, earn XP and badges, check the weather for outdoor habits, and (optionally) compete with friends.

## Features
- **Home page:** weather at the top centre (can be hidden), a big **rank medal** in the middle with your buddy inside, your level progress bar, quick stats, today's progress and daily quests
- **Habits page:** a **colour key** at the top, habits **grouped by type** (Fitness, Nutrition, Outdoors, Learning, Mind & Calm, Home & Life), and every habit is a game card with a coloured emblem, a **30-day percentage bar**, a **streak number whose colour changes as it grows**, and a big round tick button; add, edit and delete habits
- **Colours mean something:** a habit's colour is its category (Fitness, Nutrition, Outdoors, Learning, Mind & Calm, Home & Life) and streak numbers go grey, blue, green, orange, red, purple, gold as they grow
- Current and longest streaks, milestone messages at 7 / 30 / 100 days
- **Game look and feel:** purple-and-yellow theme matching the app icon, eight rank medals (Seedling to Legend), a buddy that grows as you level up (Egg, Chick, Fox, Owl, Dragon), animated bars, confetti and haptic feedback on check-in
- **Gamification:** XP for every check-in (streak bonus), levels with rank titles, **daily quests** with bonus XP, a level-up celebration, and nine badges (see `docs/GAMIFICATION.md`)
- **All ages:** positive-only messages (no guilt or penalties), no ads, no purchases, no gambling-style rewards, and a **Family-safe mode** that turns off all internet features
- **Weather (internet):** today's weather for your city from the Open-Meteo API, cached for offline use, with a tip for outdoor habits
- **Weather bonus:** extra XP for checking in during harsh weather ("Storm Warrior")
- **Friends leaderboard (internet, optional):** anonymous sign-in, friend codes, compare XP / level / best streak (Firebase)
- Progress screen: weekly and 30-day completion, a **line chart of habits completed per day** (7, 14 or 30 days, with a goal line, average, best day and trend), a 7-day bar chart, a **month calendar** (perfect days gold with a star, days with some habits done green, with arrows to look at earlier months) and trophies
- Optional daily reminder notification (WorkManager)
- Light/dark theme and accessibility support (TalkBack descriptions, headings)
- Local-first: habits are stored on the phone (Room). Friends only see your name, level, XP and best streak.

## Tech stack
Kotlin, Jetpack Compose (Material 3), Navigation Compose, MVVM with StateFlow, Room, WorkManager, Retrofit + Gson,
Firebase Authentication (anonymous) and Cloud Firestore.

## Open and run (one project, nothing else to set up)
1. **Unzip** this folder so it becomes `C:\Users\User\AndroidStudioProjects\TallyHo` (rename or delete any older TallyHo folder first).
2. In Android Studio choose **File > Open**, select the `TallyHo` folder and click **Trust Project**. Wait for the Gradle sync to finish
   (the first time takes a few minutes and downloads the Android SDK 35 platform if you don't have it – accept the prompts).
3. Choose an emulator (Device Manager > any Pixel, Android 8.0 or newer) and press the green **Run** button.

**Uninstall any older TallyHo from the emulator first** – the database layout changed during development.

### Optional: friends leaderboard
The app runs fully without Firebase; the Friends tab shows a friendly error until you add `app/google-services.json`.
Follow `docs/FIREBASE_SETUP.md` (about 15 minutes) to switch it on.

### Tests
Right-click `app/src/test` > **Run Tests** (83 JVM tests, no device needed) and `app/src/androidTest` > **Run Tests** (7 tests, needs an emulator). 90 automated tests in total.

### If Gradle sync fails
- Make sure Android Studio uses JDK 17 or newer (Settings > Build > Gradle > Gradle JDK: *jbr-17*, *jbr-21* or similar).
- If it says a Gradle or Android Gradle Plugin version is unsupported, don't click "upgrade"; send the full error message instead.
- Versions are listed in `gradle/libs.versions.toml`.

## Project structure
```
app/src/main/java/com/example/tallyho/
  MainActivity.kt        navigation + theme
  HabitViewModel.kt      combines database flows into UI state, XP/game, weather, social
  SettingsStore.kt       theme, reminder and city preferences
  data/                  Room entities, DAO, repository, StreakCalculator, Gamification, WeatherRepository
  network/               Retrofit APIs (Open-Meteo geocoding + forecast)
  social/                friend codes, leaderboard, Firebase backend
  ui/                    Compose screens, dialogs, theme
  work/                  WorkManager reminder
docs/                    requirements, wireframes, architecture, testing, Firebase setup, user guide, report template
  docs/how-it-works/       explanation of how each part of the code works (one note per build week)
```

## Credits
Weather data by [Open-Meteo.com](https://open-meteo.com/).
