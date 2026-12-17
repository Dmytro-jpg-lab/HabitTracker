package com.example.habittracker

import android.app.Application
import com.example.habittracker.data.HabitRepository
import com.example.habittracker.data.SettingsRepository
import java.io.File

/**
 * Třída aplikace – vytvoří repozitáře jednou pro celou aplikaci
 * (jednoduchá ruční "dependency injection").
 */
class HabitApplication : Application() {

    lateinit var habitRepository: HabitRepository
        private set
    lateinit var settingsRepository: SettingsRepository
        private set

    override fun onCreate() {
        super.onCreate()
        habitRepository = HabitRepository(File(filesDir, "habits.json"))
        settingsRepository = SettingsRepository(this)
    }
}
