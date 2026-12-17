package com.example.habittracker.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate

/**
 * Repozitář = jediné místo, které pracuje s daty (vrstva Model v MVVM).
 *
 * Návyky drží v paměti ve StateFlow a po každé změně je uloží do souboru habits.json
 * ve vnitřním úložišti aplikace. Čtení a zápis souboru běží v korutině na Dispatchers.IO,
 * aby neblokovaly UI vlákno. Mutex zajišťuje, že se dvě změny nepřepíšou navzájem.
 */
class HabitRepository(private val file: File) {

    private val mutex = Mutex()
    private var loaded = false

    private val _habits = MutableStateFlow<List<Habit>>(emptyList())
    val habits: StateFlow<List<Habit>> = _habits.asStateFlow()

    /** Načte návyky ze souboru (jen poprvé). Při prvním spuštění vytvoří ukázková data. */
    suspend fun load() {
        mutex.withLock {
            if (loaded) return
            val list = withContext(Dispatchers.IO) {
                if (file.exists()) {
                    try {
                        HabitJson.fromJson(file.readText())
                    } catch (e: Exception) {
                        Log.e(TAG, "Soubor ${file.name} nelze přečíst", e)
                        emptyList()
                    }
                } else {
                    val sample = sampleHabits()
                    file.writeText(HabitJson.toJson(sample))
                    sample
                }
            }
            _habits.value = list
            loaded = true
        }
    }

    suspend fun addHabit(name: String, description: String, icon: String, colorIndex: Int) {
        change { list ->
            val newId = (list.maxOfOrNull { it.id } ?: 0L) + 1
            list + Habit(
                id = newId,
                name = name,
                description = description,
                icon = icon,
                colorIndex = colorIndex,
                createdDay = LocalDate.now().toEpochDay()
            )
        }
    }

    suspend fun updateHabit(id: Long, name: String, description: String, icon: String, colorIndex: Int) {
        change { list ->
            list.map {
                if (it.id == id) it.copy(name = name, description = description, icon = icon, colorIndex = colorIndex)
                else it
            }
        }
    }

    suspend fun deleteHabit(id: Long) {
        change { list -> list.filter { it.id != id } }
    }

    /** Přepne splnění návyku v daném dni (splněno ↔ nesplněno). */
    suspend fun toggleDay(id: Long, day: Long) {
        change { list ->
            list.map {
                if (it.id != id) it
                else if (day in it.doneDays) it.copy(doneDays = it.doneDays - day)
                else it.copy(doneDays = it.doneDays + day)
            }
        }
    }

    /** Provede změnu seznamu a hned ho uloží do JSON. */
    private suspend fun change(transform: (List<Habit>) -> List<Habit>) {
        mutex.withLock {
            val newList = transform(_habits.value)
            _habits.value = newList
            withContext(Dispatchers.IO) {
                try {
                    file.writeText(HabitJson.toJson(newList))
                } catch (e: Exception) {
                    Log.e(TAG, "Soubor ${file.name} nelze uložit", e)
                }
            }
        }
    }

    /** Ukázková data pro první spuštění, aby aplikace nebyla prázdná. */
    private fun sampleHabits(): List<Habit> {
        val today = LocalDate.now().toEpochDay()
        return listOf(
            Habit(
                id = 1, name = "Cvičení", description = "Aspoň 30 minut pohybu",
                icon = "fitness", colorIndex = 0, createdDay = today - 40,
                doneDays = (1L..35L).filter { it % 4 != 0L }.map { today - it }.toSet()
            ),
            Habit(
                id = 2, name = "Číst knihu", description = "Alespoň 10 stran denně",
                icon = "book", colorIndex = 1, createdDay = today - 30,
                doneDays = (1L..12L).map { today - it }.toSet() + (16L..25L).map { today - it }.toSet()
            ),
            Habit(
                id = 3, name = "Pít vodu", description = "2 litry vody",
                icon = "water", colorIndex = 2, createdDay = today - 20,
                doneDays = (0L..20L).filter { it % 3 != 1L }.map { today - it }.toSet()
            ),
            Habit(
                id = 4, name = "Meditace", description = "10 minut klidu",
                icon = "meditate", colorIndex = 4, createdDay = today - 60,
                doneDays = (1L..60L).filter { it % 2 == 0L || it % 5 == 0L }.map { today - it }.toSet()
            )
        )
    }

    companion object {
        private const val TAG = "HabitRepository"
    }
}
