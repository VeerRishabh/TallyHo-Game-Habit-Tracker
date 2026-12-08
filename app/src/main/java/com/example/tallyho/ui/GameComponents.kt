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
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tallyho.R
import com.example.tallyho.data.Buddies
import com.example.tallyho.data.GameState
import com.example.tallyho.data.Quests
import com.example.tallyho.data.XpCalculator
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/** One medal image per rank (Seedling ... Legend). The ring colour changes and more gems appear as you rank up. */
object RankImages {
    private val ids = listOf(
        R.drawable.rank_1, R.drawable.rank_2, R.drawable.rank_3, R.drawable.rank_4,
        R.drawable.rank_5, R.drawable.rank_6, R.drawable.rank_7, R.drawable.rank_8
    )

    fun idFor(level: Int): Int = ids[XpCalculator.rankIndex(level)]
}

/** The big rank medal in the middle of the Home screen, with your buddy floating inside it. */
@Composable
fun RankMedal(game: GameState, modifier: Modifier = Modifier) {
    val bob = rememberInfiniteTransition(label = "buddyBob")
    val bobOffset by bob.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bobOffset"
    )
    Box(
        modifier
            .size(280.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "Rank ${game.title}, level ${game.level}. Your buddy is a ${game.buddy.name}."
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(RankImages.idFor(game.level)),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )
        Text(game.buddy.emoji, fontSize = 100.sp, modifier = Modifier.offset(y = (bobOffset - 12f).dp))
    }
}

/** Animated progress bar to the next level, with the percentage. */
@Composable
fun XpBar(game: GameState, modifier: Modifier = Modifier) {
    val animated by animateFloatAsState(game.levelProgress, animationSpec = tween(700), label = "xpProgress")
    val percent = (game.levelProgress * 100).roundToInt()
    Column(
        modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "$percent percent of the way to level ${game.level + 1}. ${game.xpToNext} XP to go."
            }
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Level ${game.level}", style = MaterialTheme.typography.labelLarge)
            Text("Level ${game.level + 1}", style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { animated },
            modifier = Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(8.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "$percent% \u00B7 ${game.totalXp} XP \u00B7 ${game.xpToNext} to go",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
fun StatTile(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = valueColor)
            Text(label, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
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
            val origin = Offset(this.size.width / 2f, this.size.height * 0.4f)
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
