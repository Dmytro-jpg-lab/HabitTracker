package com.example.habittracker.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.unit.dp
import com.example.habittracker.R
import com.example.habittracker.data.HabitStats
import com.example.habittracker.ui.HabitUiState
import com.example.habittracker.ui.HabitViewModel
import com.example.habittracker.ui.components.ActivityRing
import com.example.habittracker.ui.components.AppCard
import com.example.habittracker.ui.components.HabitIconBadge
import com.example.habittracker.ui.theme.FlameOrange
import com.example.habittracker.ui.theme.habitColor
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Czech: Locale = Locale.forLanguageTag("cs")

/**
 * Detail a statistiky návyku: úspěšnost za 30 dní, série, posledních 8 týdnů,
 * úspěšnost podle dnů v týdnu a měsíční kalendář se šipkami (celá historie).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitDetailScreen(
    viewModel: HabitViewModel,
    habitId: Long,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDeleted: () -> Unit
) {
    val habits by viewModel.habits.collectAsState()
    val item = habits.firstOrNull { it.habit.id == habitId }
    // rememberSaveable – dialog a zobrazený měsíc vydrží otočení obrazovky
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var monthOffset by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onEdit, enabled = item != null) {
                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.edit),
                            tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { showDeleteDialog = true }, enabled = item != null) {
                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.delete),
                            tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { padding ->
        if (item == null) {
            Box(Modifier.fillMaxSize().padding(padding))
            return@Scaffold
        }

        val today = viewModel.today()
        val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
        val scrollModifier = Modifier
            .padding(padding)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, bottom = 24.dp)

        val left: @Composable () -> Unit = {
            HabitHeader(item)
            Spacer(Modifier.height(16.dp))
            SuccessCard(item, today)
            Spacer(Modifier.height(12.dp))
            StatsGrid(item, today)
        }
        val right: @Composable () -> Unit = {
            WeeksChartCard(item, today)
            Spacer(Modifier.height(12.dp))
            WeekdayCard(item, today)
            Spacer(Modifier.height(12.dp))
            MonthCalendarCard(
                item = item,
                today = today,
                monthOffset = monthOffset,
                onMonthChange = { monthOffset = it },
                onToggleDay = { day -> viewModel.toggleDay(habitId, day) }
            )
        }

        if (isLandscape) {
            Row(modifier = scrollModifier, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(modifier = Modifier.weight(1f)) { left() }
                Column(modifier = Modifier.weight(1f)) { right() }
            }
        } else {
            Column(modifier = scrollModifier) {
                left()
                Spacer(Modifier.height(12.dp))
                right()
            }
        }
    }

    if (showDeleteDialog && item != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.delete_title)) },
            text = { Text(stringResource(R.string.delete_text, item.habit.name)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onDeleted()
                }) { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}

@Composable
private fun HabitHeader(item: HabitUiState) {
    val color = habitColor(item.habit.colorIndex)
    val created = LocalDate.ofEpochDay(item.habit.createdDay)
        .format(DateTimeFormatter.ofPattern("d. M. yyyy", Czech))
    Row(verticalAlignment = Alignment.CenterVertically) {
        HabitIconBadge(iconKey = item.habit.icon, color = color, size = 64.dp)
        Spacer(Modifier.width(16.dp))
        Column {
            Text(item.habit.name, style = MaterialTheme.typography.headlineLarge)
            if (item.habit.description.isNotBlank()) {
                Text(
                    item.habit.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                stringResource(R.string.created_on, created),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Velký kroužek úspěšnosti za posledních 30 dní. */
@Composable
private fun SuccessCard(item: HabitUiState, today: Long) {
    val color = habitColor(item.habit.colorIndex)
    val (done, days) = HabitStats.successRate(item.habit.doneDays, item.habit.createdDay, today)
    val rate = if (days == 0) 0f else done.toFloat() / days
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            ActivityRing(progress = rate, color = color, strokeWidth = 14.dp, modifier = Modifier.size(110.dp)) {
                Text("${(rate * 100).toInt()} %", style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.width(20.dp))
            Column {
                Text(
                    stringResource(R.string.success_30),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    stringResource(R.string.success_value, done, days),
                    style = MaterialTheme.typography.headlineSmall,
                    color = color
                )
            }
        }
    }
}

/** Mřížka 2×2 s hlavními čísly. */
@Composable
private fun StatsGrid(item: HabitUiState, today: Long) {
    val monday = HabitStats.mondayOf(today)
    val thisWeek = item.habit.doneDays.count { it in monday..today }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(Icons.Rounded.Whatshot, FlameOrange, stringResource(R.string.stat_current),
                stringResource(R.string.days_count, item.currentStreak), Modifier.weight(1f))
            StatTile(Icons.Rounded.EmojiEvents, Color(0xFFFFD60A), stringResource(R.string.stat_best),
                stringResource(R.string.days_count, item.bestStreak), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(Icons.Rounded.CheckCircle, Color(0xFF30D158), stringResource(R.string.stat_total),
                item.totalDone.toString(), Modifier.weight(1f))
            StatTile(Icons.Rounded.DateRange, Color(0xFF0A84FF), stringResource(R.string.stat_week),
                "$thisWeek / 7", Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatTile(icon: ImageVector, color: Color, label: String, value: String, modifier: Modifier) {
    AppCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(12.dp))
}

/** Sloupcový graf: počet splnění v každém z posledních 8 týdnů. */
@Composable
private fun WeeksChartCard(item: HabitUiState, today: Long) {
    val color = habitColor(item.habit.colorIndex)
    val counts = HabitStats.weeklyCounts(item.habit.doneDays, today, weeks = 8)
    val thisMonday = HabitStats.mondayOf(today)
    val labelFormat = DateTimeFormatter.ofPattern("d.M.", Czech)
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            SectionTitle(stringResource(R.string.chart_weeks))
            Row(
                modifier = Modifier.fillMaxWidth().height(140.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                counts.forEachIndexed { index, count ->
                    val isCurrent = index == counts.lastIndex
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            count.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((90 * count / 7f).dp.coerceAtLeast(4.dp))
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isCurrent) color else color.copy(alpha = 0.45f))
                        )
                        Spacer(Modifier.height(6.dp))
                        val monday = thisMonday - (counts.lastIndex - index) * 7L
                        Text(
                            LocalDate.ofEpochDay(monday).format(labelFormat),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/** Úspěšnost podle dne v týdnu (Po–Ne) jako vodorovné pruhy. */
@Composable
private fun WeekdayCard(item: HabitUiState, today: Long) {
    val color = habitColor(item.habit.colorIndex)
    val rates = HabitStats.weekdayRates(item.habit.doneDays, item.habit.createdDay, today)
    val names = listOf("Po", "Út", "St", "Čt", "Pá", "So", "Ne")
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            SectionTitle(stringResource(R.string.chart_weekdays))
            rates.forEachIndexed { index, rate ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(names[index], style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(28.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(rate.coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(color)
                        )
                    }
                    Text(
                        "${(rate * 100).toInt()} %",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(48.dp)
                    )
                }
            }
        }
    }
}

/**
 * Měsíční kalendář. Šipkami lze listovat celou historií (zpět až k měsíci vytvoření).
 * Klepnutím na den se splnění přepne; budoucí dny klepnout nelze.
 */
@Composable
private fun MonthCalendarCard(
    item: HabitUiState,
    today: Long,
    monthOffset: Int,
    onMonthChange: (Int) -> Unit,
    onToggleDay: (Long) -> Unit
) {
    val color = habitColor(item.habit.colorIndex)
    val currentMonth = YearMonth.from(LocalDate.ofEpochDay(today))
    val createdMonth = YearMonth.from(LocalDate.ofEpochDay(item.habit.createdDay))
    val month = currentMonth.minusMonths(monthOffset.toLong())
    val canGoBack = month.isAfter(createdMonth)
    val canGoForward = monthOffset > 0

    val firstDay = month.atDay(1)
    val leadingBlanks = firstDay.dayOfWeek.value - 1
    val daysInMonth = month.lengthOfMonth()
    val title = month.atDay(1).format(DateTimeFormatter.ofPattern("LLLL yyyy", Czech))
        .replaceFirstChar { it.uppercase() }

    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                IconButton(onClick = { onMonthChange(monthOffset + 1) }, enabled = canGoBack) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = stringResource(R.string.prev_month))
                }
                IconButton(onClick = { onMonthChange(monthOffset - 1) }, enabled = canGoForward) {
                    Icon(Icons.Rounded.ChevronRight, contentDescription = stringResource(R.string.next_month))
                }
            }
            Text(
                stringResource(R.string.calendar_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("Po", "Út", "St", "Čt", "Pá", "So", "Ne").forEach {
                    Text(
                        it,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            val cells = leadingBlanks + daysInMonth
            val rows = (cells + 6) / 7
            for (row in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (col in 0 until 7) {
                        val index = row * 7 + col
                        val dayOfMonth = index - leadingBlanks + 1
                        Box(
                            modifier = Modifier.weight(1f).aspectRatio(1f).padding(3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (dayOfMonth in 1..daysInMonth) {
                                val day = month.atDay(dayOfMonth).toEpochDay()
                                CalendarDay(
                                    number = dayOfMonth,
                                    isDone = day in item.habit.doneDays,
                                    isToday = day == today,
                                    isFuture = day > today,
                                    isBeforeStart = day < item.habit.createdDay,
                                    color = color,
                                    onClick = { onToggleDay(day) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDay(
    number: Int,
    isDone: Boolean,
    isToday: Boolean,
    isFuture: Boolean,
    isBeforeStart: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    var modifier = Modifier.fillMaxSize().clip(CircleShape)
    if (isDone) modifier = modifier.background(color)
    if (isToday) modifier = modifier.border(2.dp, if (isDone) Color.White else color, CircleShape)
    if (!isFuture) modifier = modifier.clickable(onClick = onClick)
    val textColor = when {
        isDone -> Color.White
        isFuture || isBeforeStart -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        else -> MaterialTheme.colorScheme.onSurface
    }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            number.toString(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isToday || isDone) FontWeight.SemiBold else FontWeight.Normal,
            color = textColor
        )
    }
}
