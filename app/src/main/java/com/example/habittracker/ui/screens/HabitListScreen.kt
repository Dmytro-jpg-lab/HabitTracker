package com.example.habittracker.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.habittracker.R
import com.example.habittracker.data.HabitStats
import com.example.habittracker.data.ThemeMode
import com.example.habittracker.ui.HabitUiState
import com.example.habittracker.ui.HabitViewModel
import com.example.habittracker.ui.components.ActivityRing
import com.example.habittracker.ui.components.AppCard
import com.example.habittracker.ui.components.CheckCircleButton
import com.example.habittracker.ui.components.HabitIconBadge
import com.example.habittracker.ui.components.WeekSquares
import com.example.habittracker.ui.components.WeekdayLetters
import com.example.habittracker.ui.theme.FlameOrange
import com.example.habittracker.ui.theme.RingGreen
import com.example.habittracker.ui.theme.habitColor
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Hlavní obrazovka „Dnes“: souhrn dne s kroužkem průběhu a dlaždice návyků.
 * LazyVerticalGrid – na výšku 2 sloupce, na šířku 4 sloupce.
 */
@Composable
fun HabitListScreen(
    viewModel: HabitViewModel,
    onAddHabit: () -> Unit,
    onOpenHabit: (Long) -> Unit
) {
    val habits by viewModel.habits.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val today = viewModel.today()
    val monday = HabitStats.mondayOf(today)
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val columns = if (isLandscape) 4 else 2

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Header(
                    themeMode = themeMode,
                    onThemeChange = viewModel::setThemeMode,
                    onAddHabit = onAddHabit
                )
            }
            if (habits.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) { EmptyState(onAddHabit) }
            } else {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    SummaryCard(habits = habits, today = today, monday = monday)
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = stringResource(R.string.section_habits),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 8.dp, start = 4.dp)
                    )
                }
                items(habits, key = { it.habit.id }) { item ->
                    HabitTile(
                        item = item,
                        today = today,
                        monday = monday,
                        onToggle = { viewModel.toggleToday(item.habit.id) },
                        onClick = { onOpenHabit(item.habit.id) }
                    )
                }
            }
        }
    }
}

/** Velký nadpis „Dnes“ s datem, tlačítkem vzhledu a tlačítkem přidání. */
@Composable
private fun Header(
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    onAddHabit: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = formatToday().uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.today_title),
                style = MaterialTheme.typography.displaySmall
            )
        }
        Box {
            RoundIconButton(Icons.Rounded.Settings, stringResource(R.string.settings)) { menuOpen = true }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                ThemeMode.entries.forEach { mode ->
                    val label = when (mode) {
                        ThemeMode.SYSTEM -> R.string.theme_system
                        ThemeMode.LIGHT -> R.string.theme_light
                        ThemeMode.DARK -> R.string.theme_dark
                    }
                    DropdownMenuItem(
                        text = { Text(stringResource(label)) },
                        onClick = {
                            onThemeChange(mode)
                            menuOpen = false
                        },
                        leadingIcon = {
                            if (mode == themeMode) Icon(Icons.Rounded.Check, contentDescription = null)
                        }
                    )
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        RoundIconButton(Icons.Rounded.Add, stringResource(R.string.add_habit), onClick = onAddHabit)
    }
}

@Composable
private fun RoundIconButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = MaterialTheme.colorScheme.primary)
    }
}

/**
 * Souhrn dne: velký kroužek (kolik návyků je dnes splněno)
 * a pod ním malé kroužky pro každý den aktuálního týdne.
 */
@Composable
private fun SummaryCard(habits: List<HabitUiState>, today: Long, monday: Long) {
    val total = habits.size
    val doneToday = habits.count { it.doneToday }
    val progress = if (total == 0) 0f else doneToday.toFloat() / total
    val bestCurrent = habits.maxOfOrNull { it.currentStreak } ?: 0

    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ActivityRing(
                    progress = progress,
                    color = RingGreen,
                    strokeWidth = 14.dp,
                    modifier = Modifier.size(104.dp)
                ) {
                    Text(
                        text = "${(progress * 100).toInt()} %",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                Spacer(Modifier.width(20.dp))
                Column {
                    Text(
                        text = stringResource(R.string.summary_done_label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.summary_done_value, doneToday, total),
                        style = MaterialTheme.typography.headlineMedium,
                        color = RingGreen
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.summary_streak_label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Whatshot,
                            contentDescription = null,
                            tint = FlameOrange,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = stringResource(R.string.days_count, bestCurrent),
                            style = MaterialTheme.typography.titleLarge,
                            color = FlameOrange
                        )
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            // Malé kroužky Po–Ne: jaká část návyků byla v daný den splněna
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                for (i in 0 until 7) {
                    val day = monday + i
                    val dayProgress = if (day > today || total == 0) 0f
                    else habits.count { day in it.habit.doneDays }.toFloat() / total
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = WeekdayLetters[i],
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (day == today) FontWeight.Bold else FontWeight.Medium,
                            color = if (day == today) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        ActivityRing(
                            progress = dayProgress,
                            color = if (day > today) Color.Gray else RingGreen,
                            strokeWidth = 5.dp,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }
    }
}

/** Dlaždice jednoho návyku: ikona, tlačítko splnění, název, série a týden. */
@Composable
private fun HabitTile(
    item: HabitUiState,
    today: Long,
    monday: Long,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    val color = habitColor(item.habit.colorIndex)
    AppCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HabitIconBadge(iconKey = item.habit.icon, color = color, size = 40.dp)
                Spacer(Modifier.weight(1f))
                CheckCircleButton(
                    done = item.doneToday,
                    color = color,
                    contentDescription = stringResource(if (item.doneToday) R.string.mark_undone else R.string.mark_done),
                    onClick = onToggle
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = item.habit.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.Whatshot,
                    contentDescription = null,
                    tint = if (item.currentStreak > 0) FlameOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = stringResource(R.string.days_count, item.currentStreak),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(10.dp))
            WeekSquares(
                doneDays = item.habit.doneDays,
                monday = monday,
                today = today,
                color = color,
                showLetters = true
            )
        }
    }
}

@Composable
private fun EmptyState(onAddHabit: () -> Unit) {
    AppCard(modifier = Modifier.fillMaxWidth(), onClick = onAddHabit) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ActivityRing(progress = 0f, color = RingGreen, modifier = Modifier.size(72.dp)) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = RingGreen)
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.empty_title),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.empty_text),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatToday(): String {
    val formatter = DateTimeFormatter.ofPattern("EEEE d. MMMM", Locale.forLanguageTag("cs"))
    return LocalDate.now().format(formatter)
}
