package com.example.habittracker.data

/**
 * Jeden sledovaný návyk.
 *
 * Dny se ukládají jako "epoch day" (počet dní od 1. 1. 1970, viz LocalDate.toEpochDay()),
 * díky tomu se s nimi snadno počítá a dobře se ukládají do JSON.
 */
data class Habit(
    val id: Long,
    val name: String,
    val description: String = "",
    /** Klíč ikony z HabitIcons (např. "fitness", "book"). */
    val icon: String = "check",
    val colorIndex: Int = 0,
    /** Den, kdy byl návyk vytvořen. */
    val createdDay: Long,
    /** Dny, ve kterých byl návyk splněn. */
    val doneDays: Set<Long> = emptySet()
)
