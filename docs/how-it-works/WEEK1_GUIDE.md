# Week 1 (21–30 Oct): Requirements, wireframes, project setup, Git

## Steps
1. Android Studio > New Project > **Empty Activity** (Compose). Name **TallyHo**, package
   `com.example.tallyho`, Kotlin, Minimum SDK **API 26**.
2. Delete the template's `ui/theme` folder (we add our own theme in week 6).
3. Replace the template `MainActivity.kt` with the one in this batch.
4. Add the Gradle setup below **once** – it covers every later week.
5. Add the permission to `AndroidManifest.xml` (above `<application>`):
   `<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />`
   `<uses-permission android:name="android.permission.INTERNET" />`  (for the weather card, week 6)
6. Copy `.gitignore` and the `docs/` folder into the project root.
7. Run the app: you should see "TallyHo" centred on screen.
8. Draw your own wireframes from `docs/WIREFRAMES.md` and add them to the report.
9. Git:
   ```
   git init
   git add .
   git commit -m "Week 1: project setup, requirements and wireframes"
   ```
   Create an empty GitHub repo, then:
   ```
   git remote add origin <your-repo-url>
   git branch -M main
   git push -u origin main
   ```

## Gradle setup
Room needs the KSP plugin, and its version must match your Kotlin version. Find your Kotlin version
(in `gradle/libs.versions.toml`, or Settings > Build > Kotlin), then choose the KSP release with the same
prefix from https://github.com/google/ksp/releases (e.g. Kotlin 2.0.21 -> `2.0.21-1.0.28`).

Project-level `build.gradle.kts`, inside `plugins { }`:
```kotlin
id("com.google.devtools.ksp") version "YOUR_KSP_VERSION" apply false
```
`app/build.gradle.kts`, inside `plugins { }`:
```kotlin
id("com.google.devtools.ksp")
```
`app/build.gradle.kts`, inside `dependencies { }`:
```kotlin
implementation("androidx.room:room-runtime:2.6.1")
implementation("androidx.room:room-ktx:2.6.1")
ksp("androidx.room:room-compiler:2.6.1")
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
implementation("androidx.navigation:navigation-compose:2.8.5")
implementation("androidx.work:work-runtime-ktx:2.10.0")
implementation("com.squareup.retrofit2:retrofit:2.11.0")
implementation("com.squareup.retrofit2:converter-gson:2.11.0")
androidTestImplementation("androidx.test:core:1.6.1")
// The template normally already has these; add only if missing:
// androidTestImplementation("androidx.compose.ui:ui-test-junit4")
// debugImplementation("androidx.compose.ui:ui-test-manifest")
```
Sync Gradle. If it fails, paste the error to me.

## Done when
- App runs and shows the placeholder.
- `docs/REQUIREMENTS.md` and wireframes are in the repo.
- First commit is pushed.
