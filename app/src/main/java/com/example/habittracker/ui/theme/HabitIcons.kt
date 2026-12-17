package com.example.habittracker.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SmokeFree
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector

/** Ikony, které si uživatel může vybrat. Do JSON se ukládá jen klíč (např. "fitness"). */
object HabitIcons {
    val all: List<Pair<String, ImageVector>> = listOf(
        "check" to Icons.Rounded.CheckCircle,
        "fitness" to Icons.Rounded.FitnessCenter,
        "run" to Icons.AutoMirrored.Rounded.DirectionsRun,
        "book" to Icons.AutoMirrored.Rounded.MenuBook,
        "water" to Icons.Rounded.LocalDrink,
        "meditate" to Icons.Rounded.SelfImprovement,
        "sleep" to Icons.Rounded.Hotel,
        "food" to Icons.Rounded.Restaurant,
        "music" to Icons.Rounded.MusicNote,
        "code" to Icons.Rounded.Code,
        "language" to Icons.Rounded.Translate,
        "nosmoke" to Icons.Rounded.SmokeFree,
        "sun" to Icons.Rounded.WbSunny,
        "health" to Icons.Rounded.Healing,
        "pets" to Icons.Rounded.Pets,
        "heart" to Icons.Rounded.Favorite
    )

    fun get(key: String): ImageVector = all.firstOrNull { it.first == key }?.second ?: Icons.Rounded.CheckCircle
}
