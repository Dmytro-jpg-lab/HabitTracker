package com.example.habittracker.data

import java.time.LocalDate

/**
 * Výpočty statistik návyku. Čisté funkce bez Androidu – proto jdou snadno otestovat
 * (viz HabitStatsTest). Dny jsou "epoch day" (LocalDate.toEpochDay()).
 */
object HabitStats {

    /**
     * Aktuální série = počet dní po sobě až do dneška.
     * Pokud dnes ještě splněno není, série se počítá od včerejška (nepřeruší se, dokud den neskončí).
     */
    fun currentStreak(doneDays: Set<Long>, today: Long): Int {
        var day = if (today in doneDays) today else today - 1
        var count = 0
        while (day in doneDays) {
            count++
            day--
        }
        return count
    }

    /** Nejdelší série dní po sobě v celé historii. */
    fun bestStreak(doneDays: Set<Long>): Int {
        var best = 0
        var current = 0
        var previous: Long? = null
        for (day in doneDays.sorted()) {
            current = if (previous != null && day == previous + 1) current + 1 else 1
            if (current > best) best = current
            previous = day
        }
        return best
    }

    /** Pondělí týdne, do kterého patří daný den. */
    fun mondayOf(day: Long): Long = day - (LocalDate.ofEpochDay(day).dayOfWeek.value - 1)

    /**
     * Úspěšnost za posledních [window] dní (nejdřív ode dne vytvoření).
     * Vrací dvojici (splněno, počet dní).
     */
    fun successRate(doneDays: Set<Long>, createdDay: Long, today: Long, window: Int = 30): Pair<Int, Int> {
        val start = maxOf(createdDay, today - (window - 1))
        if (start > today) return 0 to 0
        val days = (today - start + 1).toInt()
        val done = doneDays.count { it in start..today }
        return done to days
    }

    /** Počet splnění v každém z posledních [weeks] týdnů (od nejstaršího po aktuální). */
    fun weeklyCounts(doneDays: Set<Long>, today: Long, weeks: Int = 8): List<Int> {
        val thisMonday = mondayOf(today)
        return (weeks - 1 downTo 0).map { w ->
            val monday = thisMonday - w * 7L
            doneDays.count { it in monday..(monday + 6) }
        }
    }

    /**
     * Úspěšnost podle dne v týdnu (Po..Ne) od vytvoření návyku do dneška, hodnoty 0..1.
     */
    fun weekdayRates(doneDays: Set<Long>, createdDay: Long, today: Long): List<Float> {
        val total = IntArray(7)
        val done = IntArray(7)
        var day = createdDay
        while (day <= today) {
            val index = LocalDate.ofEpochDay(day).dayOfWeek.value - 1
            total[index]++
            if (day in doneDays) done[index]++
            day++
        }
        return (0 until 7).map { if (total[it] == 0) 0f else done[it].toFloat() / total[it] }
    }
}
