package com.example.tallyho.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.tallyho.data.DayPoint
import com.example.tallyho.data.HabitSeries
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Line chart of habits completed per day (solid line with a soft fill) against the number of habits you had that day
 * (dashed goal line). Drawn with Compose Canvas, so it needs no chart library.
 */
@Composable
fun HabitsLineChart(points: List<DayPoint>, modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val goalColor = MaterialTheme.colorScheme.onSurfaceVariant
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val yMax = maxOf(1, points.maxOfOrNull { maxOf(it.done, it.goal) } ?: 1)
    val chartHeight = 180.dp
    val formatter = remember { DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()) }
    fun label(p: DayPoint): String = LocalDate.ofEpochDay(p.epochDay).format(formatter)

    val average = HabitSeries.averageDone(points)
    val description = "Line chart of habits completed per day over the last ${points.size} days. " +
        "Average ${"%.1f".format(average)} per day, best day ${HabitSeries.bestDay(points)}."

    Column(modifier.fillMaxWidth().semantics { contentDescription = description }) {
        Row {
            Column(
                Modifier.width(32.dp).height(chartHeight),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text("$yMax", style = MaterialTheme.typography.labelSmall)
                Text("0", style = MaterialTheme.typography.labelSmall)
            }
            Spacer(Modifier.width(6.dp))
            Canvas(Modifier.weight(1f).height(chartHeight)) {
                val pad = 8.dp.toPx()
                val left = pad
                val right = size.width - pad
                val top = pad
                val bottom = size.height - pad
                val n = points.size

                fun x(i: Int): Float = if (n <= 1) (left + right) / 2f else left + (right - left) * i / (n - 1)
                fun y(value: Int): Float = bottom - (value.toFloat() / yMax) * (bottom - top)

                // grid lines at 0%, 50% and 100% of the scale
                listOf(0f, 0.5f, 1f).forEach { fraction ->
                    val gy = bottom - fraction * (bottom - top)
                    drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1.dp.toPx())
                }
                if (n == 0) return@Canvas

                // dashed goal line
                val goalPath = Path().apply {
                    moveTo(x(0), y(points[0].goal))
                    for (i in 1 until n) lineTo(x(i), y(points[i].goal))
                }
                drawPath(
                    goalPath,
                    goalColor,
                    style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)))
                )

                // filled area under the completed line
                val area = Path().apply {
                    moveTo(x(0), bottom)
                    lineTo(x(0), y(points[0].done))
                    for (i in 1 until n) lineTo(x(i), y(points[i].done))
                    lineTo(x(n - 1), bottom)
                    close()
                }
                drawPath(
                    area,
                    Brush.verticalGradient(listOf(primary.copy(alpha = 0.35f), primary.copy(alpha = 0f)), startY = top, endY = bottom)
                )

                // the completed line and its dots
                val line = Path().apply {
                    moveTo(x(0), y(points[0].done))
                    for (i in 1 until n) lineTo(x(i), y(points[i].done))
                }
                drawPath(line, primary, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                val dotRadius = (if (n <= 14) 4.dp else 2.5.dp).toPx()
                points.forEachIndexed { i, p -> drawCircle(primary, dotRadius, Offset(x(i), y(p.done))) }
            }
        }

        // date labels under the chart: first, middle and last day
        if (points.isNotEmpty()) {
            val labelled = if (points.size >= 3) listOf(points.first(), points[points.size / 2], points.last())
            else listOf(points.first(), points.last())
            Row(
                Modifier.fillMaxWidth().padding(start = 38.dp, top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                labelled.forEach { Text(label(it), style = MaterialTheme.typography.labelSmall) }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(primary))
            Spacer(Modifier.width(6.dp))
            Text("Habits completed", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.width(16.dp))
            Text("- - -", color = goalColor, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.width(6.dp))
            Text("Your goal (habits you had that day)", style = MaterialTheme.typography.labelMedium)
        }
    }
}
