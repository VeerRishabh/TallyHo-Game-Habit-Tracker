package com.example.tallyho.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tallyho.data.Buddies
import com.example.tallyho.data.GameState
import com.example.tallyho.data.Quests
import com.example.tallyho.data.XpCalculator
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** The big purple "player card": your buddy, level, rank and XP bar. Positive messages only, never guilt. */
@Composable
fun HeroCard(game: GameState, doneCount: Int, total: Int) {
    val animatedProgress by animateFloatAsState(game.levelProgress, animationSpec = tween(700), label = "xpProgress")
    val bob = rememberInfiniteTransition(label = "buddyBob")
    val bobOffset by bob.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bobOffset"
    )
    val message = when {
        total == 0 -> "Add a habit to start your adventure!"
        doneCount == total -> "Perfect day! You\u2019re on fire!"
        doneCount == 0 -> "Ready when you are, ${game.title}!"
        else -> "Nice work! ${total - doneCount} to go."
    }

    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF9B4DFF), Color(0xFF5A12E8))))
            .padding(16.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "Level ${game.level}, ${game.title}. ${game.totalXp} experience points. " +
                    "${game.xpToNext} to the next level. $message"
            }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(76.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(game.buddy.emoji, fontSize = 40.sp, modifier = Modifier.offset(y = bobOffset.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Level ${game.level} \u00B7 ${game.title}",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(message, color = Color.White.copy(alpha = 0.92f), style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)),
                    color = Color(0xFFFFD43B),
                    trackColor = Color.White.copy(alpha = 0.25f)
                )
                Text(
                    "${game.totalXp} XP \u00B7 ${game.xpToNext} to next level",
                    color = Color.White.copy(alpha = 0.92f),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

/** Three small daily goals; finishing them adds bonus XP automatically. */
@Composable
fun QuestsCard(doneCount: Int, total: Int) {
    val quests = Quests.today(doneCount, total)
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "Daily quests",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() }
            )
            if (total == 0) {
                Text("Add a habit to unlock today\u2019s quests.", style = MaterialTheme.typography.bodySmall)
            }
            quests.forEach { quest ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "${quest.title}, ${quest.rewardXp} bonus XP, " +
                                if (quest.done) "complete" else "not complete yet"
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (quest.done) "\u2705" else "\u2B50", fontSize = 20.sp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        quest.title,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                        textDecoration = if (quest.done) TextDecoration.LineThrough else null
                    )
                    Text(
                        "+${quest.rewardXp} XP",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun LevelUpDialog(level: Int, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Text(Buddies.forLevel(level).emoji, fontSize = 48.sp) },
        title = { Text("Level $level!") },
        text = { Text("You\u2019ve reached the ${XpCalculator.title(level)} rank. Keep it up!") },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Awesome!") } }
    )
}

private class Piece(val angle: Float, val speed: Float, val size: Float, val color: Color, val spin: Float)

private val ConfettiColors = listOf(
    Color(0xFFFFD43B), Color(0xFFB45CFF), Color(0xFF4DD2FF), Color(0xFFFF6B9A), Color(0xFF6BE675)
)

/** A short burst of confetti. Change [trigger] to a new number to play it again. */
@Composable
fun ConfettiBurst(trigger: Int) {
    val progress = remember { Animatable(1f) }
    val pieces = remember(trigger) {
        val random = Random(trigger)
        List(46) {
            Piece(
                angle = -PI.toFloat() * (0.15f + 0.7f * random.nextFloat()), // fan upwards
                speed = 500f + 700f * random.nextFloat(),
                size = 8f + 10f * random.nextFloat(),
                color = ConfettiColors[random.nextInt(ConfettiColors.size)],
                spin = 360f * random.nextFloat()
            )
        }
    }
    LaunchedEffect(trigger) {
        if (trigger > 0) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(1500, easing = LinearEasing))
        }
    }
    if (progress.value < 1f) {
        Canvas(Modifier.fillMaxSize()) {
            val t = progress.value
            val origin = Offset(this.size.width / 2f, this.size.height * 0.35f)
            pieces.forEach { p ->
                val x = origin.x + cos(p.angle) * p.speed * t
                val y = origin.y + sin(p.angle) * p.speed * t + 900f * t * t // gravity
                rotate(degrees = p.spin + 360f * t, pivot = Offset(x, y)) {
                    drawRect(
                        color = p.color.copy(alpha = (1f - t).coerceIn(0f, 1f)),
                        topLeft = Offset(x - p.size / 2f, y - p.size / 2f),
                        size = Size(p.size, p.size * 0.6f)
                    )
                }
            }
        }
    }
}
