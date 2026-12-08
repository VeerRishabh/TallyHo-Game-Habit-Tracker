package com.example.tallyho

import android.app.Application
import android.content.res.Configuration
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tallyho.data.AppDatabase
import com.example.tallyho.data.Habit
import com.example.tallyho.data.HabitRepository
import com.example.tallyho.data.SharedPrefsWeatherCache
import com.example.tallyho.data.Weather
import com.example.tallyho.data.WeatherRepository
import com.example.tallyho.data.WeatherResult
import com.example.tallyho.network.WeatherService
import com.example.tallyho.social.AddFriendResult
import com.example.tallyho.social.FirebaseBackend
import com.example.tallyho.social.Profile
import com.example.tallyho.social.RankedProfile
import com.example.tallyho.social.SocialRepository
import com.example.tallyho.social.SocialStore
import com.example.tallyho.data.GameState
import com.example.tallyho.data.Gamification
import com.example.tallyho.data.StreakCalculator
import com.example.tallyho.data.XpCalculator
import com.example.tallyho.work.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/** A habit plus what the UI needs to display it. */
data class HabitUi(
    val habit: Habit,
    val doneToday: Boolean,
    val currentStreak: Int,
    val longestStreak: Int,
    val totalDone: Int,
    val doneDays: Set<Long>,
    /** Share of the last 30 days this habit was done (0f..1f) */
    val completion30: Float = 0f
)

data class UiState(
    val today: Long = LocalDate.now().toEpochDay(),
    val habits: List<HabitUi> = emptyList(),
    /** epochDay -> fraction of habits completed that day (0f..1f), for the last 35 days */
    val dayRates: Map<Long, Float> = emptyMap()
)

/** Everything the weather card can show. */
sealed interface WeatherState {
    object NoCity : WeatherState
    object Loading : WeatherState
    data class Success(val weather: Weather, val stale: Boolean) : WeatherState
    object CityNotFound : WeatherState
    object Error : WeatherState
}

/** What the Friends screen shows. */
data class SocialState(
    val joined: Boolean = false,
    val me: Profile? = null,
    val board: List<RankedProfile> = emptyList(),
    val loading: Boolean = false,
    val message: String? = null
)

private val MILESTONES = setOf(7, 30, 100)

@OptIn(FlowPreview::class)
class HabitViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = HabitRepository(AppDatabase.get(app).habitDao())

    val settings = SettingsStore(
        app,
        defaultDark = (app.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
    )

    // ---- Weather (network) ----
    private val weatherRepo = WeatherRepository(
        WeatherService.geocodingApi, WeatherService.forecastApi, SharedPrefsWeatherCache(app)
    )
    private val _weather = MutableStateFlow<WeatherState>(WeatherState.Loading)
    val weather: StateFlow<WeatherState> = _weather

    init { loadWeather() }

    fun loadWeather(force: Boolean = false) {
        if (settings.familyMode.value || !settings.weatherEnabled.value) { // no internet use
            _weather.value = WeatherState.NoCity
            return
        }
        val city = settings.city.value.trim()
        if (city.isEmpty()) {
            _weather.value = WeatherState.NoCity
            return
        }
        _weather.value = WeatherState.Loading
        viewModelScope.launch {
            _weather.value = when (val result = weatherRepo.weatherFor(city, force)) {
                is WeatherResult.Success -> WeatherState.Success(result.weather, result.stale)
                WeatherResult.CityNotFound -> WeatherState.CityNotFound
                WeatherResult.Unavailable -> WeatherState.Error
            }
        }
    }

    /** Harsh weather (rain, snow, storms, freezing or very hot) earns bonus XP when you check in anyway. */
    private fun isHarshWeather(): Boolean = (_weather.value as? WeatherState.Success)?.weather?.harsh == true

    fun setCity(city: String) {
        settings.setCity(city.trim())
        loadWeather(force = true)
    }

    // BUG FIX (week 7): "today" used to be read only when the data changed, so an app left open past midnight
    // kept showing yesterday. This flow re-checks the date every 30 seconds and only emits when it changes.
    private val todayFlow = flow {
        while (true) {
            emit(LocalDate.now().toEpochDay())
            delay(30_000)
        }
    }.distinctUntilChanged()

    // Combine the two database flows into one UI state. Re-runs whenever either table changes.
    val uiState: StateFlow<UiState> = combine(repo.habits, repo.completions, todayFlow) { habits, completions, today ->
        val daysByHabit = completions
            .groupBy({ it.habitId }, { it.epochDay })
            .mapValues { it.value.toSet() }

        val items = habits.map { h ->
            val days = daysByHabit[h.id] ?: emptySet()
            HabitUi(
                habit = h,
                doneToday = today in days,
                currentStreak = StreakCalculator.currentStreak(days, today),
                longestStreak = StreakCalculator.longestStreak(days),
                totalDone = days.size,
                doneDays = days,
                completion30 = StreakCalculator.completionRate(days, h.createdEpochDay, today)
            )
        }

        // Fraction of habits completed on each of the last 35 days (only counting habits that existed then)
        val rates = (0L..34L).associate { offset ->
            val day = today - offset
            val active = habits.count { it.createdEpochDay <= day }
            val done = items.count { day in it.doneDays && it.habit.createdEpochDay <= day }
            day to if (active == 0) 0f else (done.toFloat() / active).coerceIn(0f, 1f)
        }
        UiState(today, items, rates)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState())

    // Gamification: XP, level and badges, recomputed whenever check-ins or streaks change
    val game: StateFlow<GameState> = combine(repo.completions, uiState) { completions, ui ->
        Gamification.compute(
            completions,
            ui.habits.map { it.habit },
            ui.habits.maxOfOrNull { it.longestStreak } ?: 0
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GameState())

    // Level-up celebration: shown once each time the level goes up (the last level is remembered on the phone)
    private val _levelUp = MutableStateFlow<Int?>(null)

    // Counts celebrations (check-ins, level-ups, milestones); the screen plays confetti whenever it changes
    private val _confetti = MutableStateFlow(0)
    val confetti: StateFlow<Int> = _confetti
    val levelUp: StateFlow<Int?> = _levelUp

    init {
        viewModelScope.launch {
            game.collect { g ->
                if (g.badges.isEmpty()) return@collect // placeholder state before the real data has loaded
                val last = settings.lastLevel.value
                if (last in 1 until g.level) {
                    _levelUp.value = g.level
                    _confetti.value += 1
                }
                settings.setLastLevel(g.level)
            }
        }
    }

    fun dismissLevelUp() { _levelUp.value = null }

    // ---- Friends leaderboard (Firebase, optional) ----
    private val socialStore = SocialStore(app)
    // lazy: Firebase is only touched after the user opens the Friends tab and joins
    private val socialRepo by lazy { SocialRepository(FirebaseBackend()) }
    private val _social = MutableStateFlow(SocialState(joined = socialStore.joined, me = socialStore.profile()))
    val social: StateFlow<SocialState> = _social

    init {
        // While joined, publish new XP/level/streak 2 seconds after the last change
        viewModelScope.launch {
            game.debounce(2_000).collect { g ->
                val me = _social.value.me
                if (socialStore.joined && me != null && !settings.familyMode.value) {
                    runCatching { socialRepo.pushStats(me, g.totalXp, g.level, g.bestStreak) }
                        .onSuccess { _social.value = _social.value.copy(me = it) }
                }
            }
        }
    }

    /** Runs a server call; on any failure shows a friendly message instead of crashing. */
    private suspend fun <T> socialCall(block: suspend () -> T): T? = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        _social.value = _social.value.copy(
            loading = false,
            message = "Couldn't reach the leaderboard. Check your internet connection and Firebase setup."
        )
        null
    }

    fun joinLeaderboard(displayName: String) {
        val name = displayName.trim()
        if (name.length < 2) {
            _social.value = _social.value.copy(message = "Pick a name with at least 2 characters.")
            return
        }
        _social.value = _social.value.copy(loading = true, message = null)
        viewModelScope.launch {
            val g = game.value
            val me = socialCall { socialRepo.join(name, socialStore.friendCode, g.totalXp, g.level, g.bestStreak) }
                ?: return@launch
            socialStore.save(me)
            _social.value = SocialState(joined = true, me = me)
            refreshLeaderboard()
        }
    }

    fun refreshLeaderboard() {
        val me = _social.value.me ?: return
        _social.value = _social.value.copy(loading = true)
        viewModelScope.launch {
            val g = game.value
            val current = me.copy(xp = g.totalXp, level = g.level, bestStreak = g.bestStreak)
            val board = socialCall { socialRepo.leaderboard(current) } ?: return@launch
            _social.value = _social.value.copy(me = current, board = board, loading = false)
        }
    }

    fun addFriend(code: String) {
        val me = _social.value.me ?: return
        _social.value = _social.value.copy(loading = true, message = null)
        viewModelScope.launch {
            val result = socialCall { socialRepo.addFriendByCode(me, code) } ?: return@launch
            val text = when (result) {
                is AddFriendResult.Added -> "Added ${result.friend.displayName}!"
                AddFriendResult.InvalidCode -> "Friend codes have 6 letters or digits."
                AddFriendResult.Self -> "That's your own code."
                AddFriendResult.NotFound -> "No one has that code."
                AddFriendResult.AlreadyFriends -> "You're already friends."
                AddFriendResult.LimitReached -> "You can have up to ${SocialRepository.MAX_FRIENDS} friends."
            }
            _social.value = _social.value.copy(message = text)
            refreshLeaderboard()
        }
    }

    fun removeFriend(friendUid: String) {
        val me = _social.value.me ?: return
        viewModelScope.launch {
            socialCall { socialRepo.removeFriend(me, friendUid) } ?: return@launch
            refreshLeaderboard()
        }
    }

    fun leaveLeaderboard() {
        val me = _social.value.me ?: return
        viewModelScope.launch {
            socialCall { socialRepo.leave(me) } ?: return@launch
            socialStore.clear()
            _social.value = SocialState(message = "You left the leaderboard and your server data was deleted.")
        }
    }

    private val _milestone = MutableStateFlow<String?>(null)
    val milestone: StateFlow<String?> = _milestone

    fun addHabit(name: String, colorArgb: Int) {
        viewModelScope.launch { repo.addHabit(name, colorArgb) }
    }

    fun updateHabit(habit: Habit, name: String, colorArgb: Int) {
        viewModelScope.launch { repo.updateHabit(habit, name, colorArgb) }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch { repo.deleteHabit(habit) }
    }

    fun setDone(item: HabitUi, done: Boolean) {
        viewModelScope.launch {
            val newStreak = item.currentStreak + 1
            val harsh = done && isHarshWeather()
            val xp = if (done) XpCalculator.award(newStreak, harsh) else 0
            repo.setCompleted(item.habit.id, uiState.value.today, done, xp, harsh)
            if (done && !item.doneToday) {
                _confetti.value += 1
                if (newStreak in MILESTONES) {
                    _milestone.value = "$newStreak-day streak on ${item.habit.name}! \uD83C\uDF89"
                }
            }
        }
    }

    fun clearMilestone() { _milestone.value = null }

    fun setDark(value: Boolean) = settings.setDark(value)

    fun setWeatherEnabled(on: Boolean) {
        settings.setWeatherEnabled(on)
        loadWeather(force = true)
    }

    fun setFamilyMode(on: Boolean) {
        settings.setFamilyMode(on)
        loadWeather(force = true)
    }

    fun setReminder(enabled: Boolean, hour: Int) {
        settings.setReminder(enabled, hour)
        ReminderScheduler.apply(getApplication(), enabled, hour)
    }
}
