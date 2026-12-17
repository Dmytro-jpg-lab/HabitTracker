package com.example.habittracker.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habittracker.ui.theme.CardShape
import com.example.habittracker.ui.theme.HabitIcons

/** Karta ve stylu iOS – zaoblená, bez stínu, barva podle motivu. */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Surface(
        modifier = modifier.clip(CardShape).then(clickModifier),
        shape = CardShape,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        content()
    }
}

/**
 * Kruhový ukazatel průběhu (jako kroužky aktivity v Apple Fitness).
 * [progress] je 0..1, změna je animovaná.
 */
@Composable
fun ActivityRing(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 12.dp,
    content: @Composable () -> Unit = {}
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700),
        label = "ring"
    )
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2
            val arcSize = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke)
            val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
            drawArc(
                color = color.copy(alpha = 0.22f),
                startAngle = 0f, sweepAngle = 360f, useCenter = false,
                topLeft = topLeft, size = arcSize,
                style = Stroke(width = stroke)
            )
            if (animated > 0f) {
                drawArc(
                    color = color,
                    startAngle = -90f, sweepAngle = 360f * animated, useCenter = false,
                    topLeft = topLeft, size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        content()
    }
}

/** Ikona návyku v barevném kruhu. */
@Composable
fun HabitIconBadge(iconKey: String, color: Color, size: Dp = 40.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = HabitIcons.get(iconKey),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(size * 0.55f)
        )
    }
}

/** Kulaté tlačítko splnění: prázdný kroužek ↔ vyplněný s fajfkou. */
@Composable
fun CheckCircleButton(
    done: Boolean,
    color: Color,
    contentDescription: String,
    onClick: () -> Unit,
    size: Dp = 34.dp
) {
    val background by animateColorAsState(
        targetValue = if (done) color else Color.Transparent,
        label = "check"
    )
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(background)
            .border(2.dp, if (done) color else color.copy(alpha = 0.5f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (done) {
            Icon(
                Icons.Rounded.Check,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(size * 0.6f)
            )
        }
    }
}

/** Zkratky dní v týdnu (Po–Ne). */
val WeekdayLetters = listOf("Po", "Út", "St", "Čt", "Pá", "So", "Ne")

/**
 * Sedm čtverečků aktuálního týdne (Po–Ne) se zkratkou dne pod každým.
 * Vyplněný = splněno, dnešek má rámeček a tučný popisek, budoucí dny jsou jen naznačené.
 */
@Composable
fun WeekSquares(
    doneDays: Set<Long>,
    monday: Long,
    today: Long,
    color: Color,
    modifier: Modifier = Modifier,
    showLetters: Boolean = true
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
            for (i in 0 until 7) {
                val day = monday + i
                val shape = RoundedCornerShape(5.dp)
                val fill = when {
                    day > today -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f)
                    day in doneDays -> color
                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                }
                var cell = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .clip(shape)
                    .background(fill)
                if (day == today) cell = cell.border(1.5.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f), shape)
                Box(cell)
            }
        }
        if (showLetters) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 3.dp)
            ) {
                WeekdayLetters.forEachIndexed { i, label ->
                    val isToday = monday + i == today
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.sp),
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                        color = if (isToday) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
