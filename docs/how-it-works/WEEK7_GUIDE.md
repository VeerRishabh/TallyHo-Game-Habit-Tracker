# Week 7 (7–11 Dec): Testing and bug fixes (Part A) + friends leaderboard (Part B)

This week has two parts. **Do Part A first – testing is the priority.** Part B (Firebase) is a stretch goal: if you are
short of time, skip it and the rest of the app is unaffected (see "Cut line" below).

---
## Part A: unit, UI and device testing, plus bug fixes  (`partA_testing_and_fixes/`)
1. **Replace** `HabitViewModel.kt` and `ui/HabitFormDialog.kt` (they contain the two bug fixes).
2. Add `StreakCalculatorEdgeCaseTest.kt` (-> `app/src/test/.../data/`) and `HabitFormDialogTest.kt`
   (-> `app/src/androidTest/.../ui/`).
3. Add `docs/TESTING.md` and work through the manual test table on a real phone and an emulator (try API 26 and a small screen).
4. Run every automated test (right-click `app/src/test` and `app/src/androidTest` > Run Tests).
5. Commit:
   ```
   git add .
   git commit -m "Week 7A: extra tests, midnight and name-length bug fixes"
   ```
**Fixes:** (1) `todayFlow` re-checks the date every 30 s so the app resets at midnight; (2) habit names are capped at 40 characters
and trimmed on save.

---
## Part B: friends leaderboard with Firebase  (`partB_friends_leaderboard/`)  — multiplayer
Apply **after** Part A (its ViewModel builds on Part A's).

1. Follow `docs/FIREBASE_SETUP.md` (create the Firebase project, add `google-services.json`, enable Anonymous Auth and
   Firestore, publish `docs/firestore.rules`, add the Gradle lines).
2. Add the `social/` folder (5 files), `ui/FriendsScreen.kt`, and **replace** `HabitViewModel.kt` and `MainActivity.kt`.
3. Add `SocialTest.kt` to `app/src/test/.../social/` and run it (15 tests).
4. Run on two devices: Friends tab > join > exchange friend codes > tick habits > Refresh.
5. Commit:
   ```
   git add .
   git commit -m "Week 7B: friends leaderboard (Firebase anonymous auth + Firestore)"
   ```

### How it works
- **Anonymous sign-in:** Firebase gives each install a user id with no email/password. The id, name and friend code are
  remembered on the phone (`SocialStore`).
- **Data in Firestore:** `users/{uid}` = display name, friend code, XP, level, best streak; `users/{uid}/friends/{friendUid}` =
  your private friend list. Habit names and history are never uploaded.
- **Friend codes:** 6 characters from a set without look-alikes (no 0/O or 1/I). `SocialRepository` checks the code is
  unique when you join.
- **Adding a friend:** normalise the typed code, reject invalid / own / unknown / duplicate codes, enforce a 10-friend limit
  (Firestore "in" queries take at most 10 ids), then store the friend's uid.
- **Leaderboard:** load each friend's profile, add yours, and rank by XP (ties: best streak, then name; equal scores share a rank).
- **Auto-sync:** the ViewModel watches `game` and, 2 seconds after the last change, pushes your latest XP/level/streak.
- **Testable design:** `SocialBackend` is an interface; `FirebaseBackend` implements it, and the tests use a fake backend.
- **Fails gracefully:** every server call is wrapped so no internet or missing setup shows a message instead of crashing.
  Firebase is only touched when you join.
- **Privacy:** "Leave leaderboard" deletes your profile and friend list from the server.

### Cut line (if you run out of time)
Skip Part B entirely: don't add Firebase, `social/`, `FriendsScreen.kt` or the Part B ViewModel/MainActivity. The app still has
the weather card, XP, levels, badges and everything else. Mention the friends feature as future work in your report.

## Done when
- All automated tests pass, the manual table is filled in (Part A), and (if you did Part B) two devices can see each other on the leaderboard.
