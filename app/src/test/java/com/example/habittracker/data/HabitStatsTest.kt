package com.example.habittracker.data

import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit testy výpočtu sérií (spustit: pravým tlačítkem na soubor → Run). */
class HabitStatsTest {

    private val today = 1000L

    @Test
    fun currentStreak_countsDaysUntilToday() {
        val done = setOf(today, today - 1, today - 2, today - 5)
        assertEquals(3, HabitStats.currentStreak(done, today))
    }

    @Test
    fun currentStreak_notDoneTodayYet_countsFromYesterday() {
        val done = setOf(today - 1, today - 2)
        assertEquals(2, HabitStats.currentStreak(done, today))
    }

    @Test
    fun currentStreak_brokenStreak_isZero() {
        val done = setOf(today - 2, today - 3)
        assertEquals(0, HabitStats.currentStreak(done, today))
    }

    @Test
    fun bestStreak_findsLongestSequence() {
        val done = setOf(1L, 2L, 3L, 10L, 11L, 12L, 13L, 20L)
        assertEquals(4, HabitStats.bestStreak(done))
    }

    @Test
    fun bestStreak_empty_isZero() {
        assertEquals(0, HabitStats.bestStreak(emptySet()))
    }

    @Test
    fun successRate_countsOnlyDaysSinceCreation() {
        // návyk vytvořen před 4 dny → okno má 5 dní, splněny 3
        val done = setOf(today, today - 2, today - 4)
        assertEquals(3 to 5, HabitStats.successRate(done, createdDay = today - 4, today = today))
    }

    @Test
    fun weeklyCounts_lastWeekIsCurrentWeek() {
        val monday = HabitStats.mondayOf(today)
        val done = setOf(monday, monday + 1, monday - 7)
        val counts = HabitStats.weeklyCounts(done, today = monday + 2, weeks = 2)
        assertEquals(listOf(1, 2), counts)
    }
}
