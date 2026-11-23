# Firebase setup for the Friends leaderboard (about 15 minutes)

Firebase is Google's free backend. We use **Anonymous Authentication** (no email/password) and **Cloud Firestore**
(a cloud database). The free Spark plan is plenty for coursework.

## 1. Create the project
1. Go to https://console.firebase.google.com and sign in with your Google account.
2. **Add project** > name it `TallyHo` > you can turn Google Analytics off > Create.

## 2. Register the Android app
1. Project overview > the Android icon > Android package name: `com.example.tallyho` > Register app.
2. Download **`google-services.json`** and put it in your project's **`app/`** folder (next to `app/build.gradle.kts`).
3. Skip the SDK steps in the console – the project is already set up for Firebase.

## 3. Turn on the services
1. **Build > Authentication > Get started > Sign-in method > Anonymous > Enable > Save.**
2. **Build > Firestore Database > Create database** > start in **production mode** > choose a region close to you.
3. Firestore > **Rules** tab > paste the contents of `docs/firestore.rules` > **Publish**.

## 4. Gradle (already done)
This project already contains the Firebase dependencies. The Google services plugin switches itself on as soon as
`app/google-services.json` exists, so you don't need to edit any Gradle files. After adding the file, use
**File > Sync Project with Gradle Files** and run the app again.

## 5. Test it with two people
Install the app on two devices/emulators (or you + a friend). On each: Friends tab > enter a name > Join leaderboard.
Add each other's friend code. Tick some habits and tap Refresh: XP and rank should update.

## Troubleshooting
| Symptom | Likely cause |
|---------|--------------|
| Build error about `google-services.json` | File missing or not in `app/` |
| "Couldn't reach the leaderboard" | No internet, Anonymous auth not enabled, or rules not published |
| Add friend always says "No one has that code" | Other person hasn't joined yet, or rules block reads |

## Security and privacy notes (good for your report)
- Only display name, level, XP and best streak are uploaded. Habit names and history never leave the phone.
- The rules let any signed-in user read profiles (needed for friend-code search). A production app would add a
  server-side function for code lookup so profiles can't be listed. This is a deliberate trade-off for the project.
- "Leave leaderboard" in the app deletes your profile and friend list from Firestore.
- Don't commit `google-services.json` to a public repo if you want to keep your project private (add it to `.gitignore`).
