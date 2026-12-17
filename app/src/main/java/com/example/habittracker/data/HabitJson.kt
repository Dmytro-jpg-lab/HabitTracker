package com.example.habittracker.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * Převod seznamu návyků do JSON a zpět.
 * Používá org.json, který je součástí Androidu – není potřeba žádná další knihovna.
 *
 * Ukázka souboru habits.json:
 * [ { "id": 1, "name": "Cvičení", "description": "30 minut", "icon": "fitness",
 *     "colorIndex": 0, "createdDay": 20430, "doneDays": [20435, 20436] } ]
 */
object HabitJson {

    fun toJson(habits: List<Habit>): String {
        val array = JSONArray()
        for (habit in habits) {
            val obj = JSONObject()
            obj.put("id", habit.id)
            obj.put("name", habit.name)
            obj.put("description", habit.description)
            obj.put("icon", habit.icon)
            obj.put("colorIndex", habit.colorIndex)
            obj.put("createdDay", habit.createdDay)
            val days = JSONArray()
            for (day in habit.doneDays.sorted()) days.put(day)
            obj.put("doneDays", days)
            array.put(obj)
        }
        return array.toString(2)
    }

    fun fromJson(text: String): List<Habit> {
        val array = JSONArray(text)
        val result = mutableListOf<Habit>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val daysArray = obj.optJSONArray("doneDays")
            val days = mutableSetOf<Long>()
            if (daysArray != null) {
                for (j in 0 until daysArray.length()) days.add(daysArray.getLong(j))
            }
            result.add(
                Habit(
                    id = obj.getLong("id"),
                    name = obj.getString("name"),
                    description = obj.optString("description", ""),
                    icon = obj.optString("icon", "").ifEmpty { iconFromOldEmoji(obj.optString("emoji", "")) },
                    colorIndex = obj.optInt("colorIndex", 0),
                    createdDay = obj.optLong("createdDay", 0L),
                    doneDays = days
                )
            )
        }
        return result
    }

    /** Převod ze starší verze souboru, kde se místo ikony ukládalo emoji. */
    private fun iconFromOldEmoji(emoji: String): String = when (emoji) {
        "💪" -> "fitness"
        "🏃" -> "run"
        "📚" -> "book"
        "💧" -> "water"
        "🧘" -> "meditate"
        "🛏️" -> "sleep"
        "🥗" -> "food"
        "🎸" -> "music"
        "💻" -> "code"
        "🚭" -> "nosmoke"
        "☀️" -> "sun"
        "💊" -> "health"
        else -> "check"
    }
}
