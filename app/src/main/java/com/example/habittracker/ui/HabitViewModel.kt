package com.example.habittracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.habittracker.HabitApplication
import com.example.habittracker.data.Habit
import com.example.habittracker.data.HabitRepository
import com.example.habittracker.data.HabitStats
import com.example.habittracker.data.SettingsRepository
import com.example.habittracker.data.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Návyk připravený pro zobrazení (UI state) – data + spočítané statistiky. */
data class HabitUiState(
    val habit: Habit,
    val doneToday: Boolean,
    val currentStreak: Int,
    val bestStreak: Int,
    val totalDone: Int
)

/**
 * ViewModel (MVVM) – drží stav obrazovek a zpracovává akce uživatele.
 * Obrazovky jen zobrazují [habits] a volají metody; samy data nemění.
 * ViewModel přežije otočení obrazovky, proto se stav při rotaci neztratí.
 */
class HabitViewModel(
    private val repository: HabitRepository,
    private val settings: SettingsRepository
) : ViewModel() {

    val habits: StateFlow<List<HabitUiState>> = repository.habits
        .map { list ->
            val today = today()
            list.map { habit ->
                HabitUiState(
                    habit = habit,
                    doneToday = today in habit.doneDays,
                    currentStreak = HabitStats.currentStreak(habit.doneDays, today),
                    bestStreak = HabitStats.bestStreak(habit.doneDays),
                    totalDone = habit.doneDays.size
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val themeMode: StateFlow<ThemeMode> = settings.themeMode

    init {
        viewModelScope.launch { repository.load() }
    }

    fun today(): Long = LocalDate.now().toEpochDay()

    fun toggleToday(id: Long) = toggleDay(id, today())

    fun toggleDay(id: Long, day: Long) {
        if (day > today()) return // do budoucnosti nelze odškrtávat
        viewModelScope.launch { repository.toggleDay(id, day) }
    }

    /** Uloží návyk: id == null → nový, jinak úprava existujícího. */
    fun saveHabit(id: Long?, name: String, description: String, icon: String, colorIndex: Int) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            if (id == null) repository.addHabit(cleanName, description.trim(), icon, colorIndex)
            else repository.updateHabit(id, cleanName, description.trim(), icon, colorIndex)
        }
    }

    fun deleteHabit(id: Long) {
        viewModelScope.launch { repository.deleteHabit(id) }
    }

    fun setThemeMode(mode: ThemeMode) = settings.setThemeMode(mode)

    companion object {
        /** Továrna, která ViewModelu předá repozitáře z [HabitApplication]. */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as HabitApplication
                HabitViewModel(app.habitRepository, app.settingsRepository)
            }
        }
    }
}
