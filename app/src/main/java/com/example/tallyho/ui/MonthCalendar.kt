package com.example.tallyho.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tallyho.data.DayStatus
import com.example.tallyho.data.HabitCalendar
import com.example.tallyho.data.HabitDays
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val PerfectGold = Color(0xFFFFC107)
private val PerfectText = Color(0xFF3B2F00)
private val PartialGreen = Color(0xFF2E7D32)

/**
 * A month calendar: gold days (with a star) are perfect days where every habit was done, green days are days where
 * some habits were done, grey days have no check-ins. Use the arrows to look at earlier months.
 */
@Composable
fun MonthCalendar(habits: List<HabitDays>, today: Long, modifier: Modifier = Modifier) {
    var monthOffset by remember { mutableIntStateOf(0) } // 0 = this month, -1 = last month ...
    val month = YearMonth.from(LocalDate.ofEpochDay(today)).plusMonths(monthOffset.toLong())
    val cells = HabitCalendar.monthCells(month.year, month.monthValue)
    val summary = HabitCalendar.summarize(habits, cells, today)
    val title = month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))

    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { monthOffset-- }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
            }
            Text(
                title,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium
            )
            IconButton(onClick = { monthOffset++ }, enabled = monthOffset < 0) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
            }
        }

        // weekday names, Monday first
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            DayOfWeek.values().forEach { day ->
                Text(
                    day.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
        Spacer(Modifier.height(4.dp))

        cells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                week.forEach { day ->
                    if (day == null) {
                        Spacer(Modifier.weight(1f).aspectRatio(1f))
                    } else {
                        DayCell(
                            day = day,
                            status = HabitCalendar.dayStatus(habits, day),
                            doneCount = habits.count { day in it.doneDays },
                            activeCount = habits.count { it.createdEpochDay <= day },
                            isToday = day == today,
                            isFuture = day > today,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            "This month: ${summary.perfectDays} perfect ${if (summary.perfectDays == 1) "day" else "days"}" +
                " \u00B7 ${summary.partialDays} other active ${if (summary.partialDays == 1) "day" else "days"}",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(8.dp))
        LegendRow(PerfectGold, "\u2605 Gold = perfect day: every habit done")
        LegendRow(PartialGreen, "Green = some habits done")
        LegendRow(MaterialTheme.colorScheme.surfaceVariant, "Grey = no habits ticked")
    }
}

@Composable
private fun DayCell(
    day: Long,
    status: DayStatus,
    doneCount: Int,
    activeCount: Int,
    isToday: Boolean,
    isFuture: Boolean,
    modifier: Modifier
) {
    val date = LocalDate.ofEpochDay(day)
    val shape = RoundedCornerShape(10.dp)
    val (background, textColor) = when {
        isFuture -> Color.Transparent to MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        status == DayStatus.PERFECT -> PerfectGold to PerfectText
        status == DayStatus.PARTIAL -> PartialGreen to Color.White
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    val dateText = "${date.dayOfMonth} ${date.month.getDisplayName(TextStyle.FULL, Locale.getDefault())}"
    val description = when {
        isFuture -> "$dateText: in the future"
        status == DayStatus.PERFECT -> "$dateText: perfect day, all $activeCount habits done"
        status == DayStatus.PARTIAL -> "$dateText: $doneCount of $activeCount habits done"
        else -> "$dateText: no habits ticked"
    }

    Box(
        modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(background)
            .then(if (isToday) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, shape) else Modifier)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "${date.dayOfMonth}",
                color = textColor,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (status == DayStatus.NONE || isFuture) FontWeight.Normal else FontWeight.Bold
            )
            // a star as well as the colour, so perfect days are not shown by colour alone
            if (!isFuture && status == DayStatus.PERFECT) Text("\u2605", color = textColor, fontSize = 10.sp)
        }
    }
}

@Composable
private fun LegendRow(color: Color, label: String) {
    Row(Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(16.dp).clip(RoundedCornerShape(4.dp)).background(color))
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}
