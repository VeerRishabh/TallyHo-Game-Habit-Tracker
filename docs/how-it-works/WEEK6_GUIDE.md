# Week 6 (30 Nov–4 Dec): Theming, accessibility, and the weather API (internet) with the weather bonus

## Part A: theme and accessibility
1. Add `ui/Theme.kt`.
2. **Replace** `SettingsStore.kt`, `HabitViewModel.kt`, `MainActivity.kt`, and the screens `ui/TodayScreen.kt`,
   `ui/ProgressScreen.kt`, `ui/DetailScreen.kt`, `ui/SettingsScreen.kt`.
3. Run the app: flip the dark theme switch and check every screen in both themes.
4. Turn on **TalkBack** (Settings > Accessibility) and swipe through the Today and Progress screens.

## Part B: internet connection – weather card
1. Make sure the manifest has `<uses-permission android:name="android.permission.INTERNET" />` and `build.gradle.kts`
   has the two Retrofit lines (both are in the week 1 guide; add them now if you set up earlier):
   ```kotlin
   implementation("com.squareup.retrofit2:retrofit:2.11.0")
   implementation("com.squareup.retrofit2:converter-gson:2.11.0")
   ```
2. Add `network/WeatherApi.kt`, `data/WeatherRepository.kt`, `ui/WeatherCard.kt` (the replaced ViewModel, Today and
   Settings screens already contain the weather code).
3. Add the test `WeatherRepositoryTest.kt` to `app/src/test/.../data/` and run it (9 tests).
4. Run the app: Settings > type your city > **Save**. The Today screen shows temperature, conditions and a tip.
5. Commit:
   ```
   git add .
   git commit -m "Week 6: theme, accessibility, weather API (Retrofit) and weather bonus XP"
   ```

## How the networking works
- Free **Open-Meteo** API, no key needed. Two calls: (1) *geocoding* turns "London" into coordinates, (2) *forecast* returns
  the current temperature and a weather code for those coordinates.
- **`WeatherApi.kt` (Retrofit):** two interfaces with `@GET` and `@Query` parameters; the Gson converter turns the JSON into
  Kotlin objects (`@SerializedName` maps `temperature_2m` to a readable property). The hosts differ, so there are two
  Retrofit instances. `suspend` functions run off the main thread via coroutines.
- **`WeatherRepository`:** offline-first logic.
  1. Cached weather for the same city younger than 30 minutes -> use it (no network).
  2. Otherwise geocode + fetch, then cache the result.
  3. City not found -> `CityNotFound`; network failure -> last cached weather marked *stale*, or `Unavailable`.
- **`WeatherCodes`:** maps WMO weather codes to text/emoji, decides if it is *outdoor-friendly* (clear to overcast, 5–30°C)
  and *harsh* (drizzle or worse, freezing, or very hot).
- **`WeatherCard`:** handles every state: no city set, loading, success (with an "Offline – showing the last update" note),
  city not found, error + Retry. It credits Open-Meteo.
- **Testing without internet:** the APIs and the cache are interfaces, so the tests use fakes and a fake clock.
- **Privacy:** the only thing sent is the city name you typed; no habit data.

## How weather connects to the gamification
When you tick a habit while the weather is harsh, `XpCalculator.award(..., harshWeather = true)` adds +5 XP and the check-in is
flagged `weatherBonus`. Five such check-ins unlock the **Storm Warrior** badge. This is why the week 2 database already stores
`weatherBonus`.

## Done when
- Both themes look right, TalkBack reads each screen sensibly, the weather loads for your city, offline you see the cached
  weather (marked offline) or Retry, and all 9 weather tests pass.

## If the weather never loads
Check the city spelling, your internet connection and that the INTERNET permission is in the manifest. The app handles failures
gracefully. If you want a different provider, only `WeatherApi.kt` and `WeatherRepository.kt` need to change.
