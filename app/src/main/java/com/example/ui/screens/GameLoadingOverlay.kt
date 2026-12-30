package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.OverlayScreen
import com.example.ui.components.BundledImage
import com.example.ui.theme.StarGoldBright
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Unified animated loading screen shown before entering ANY game, matching the user's
 * misty waterfall / glowing emblem / outlined title / diagonal-striped golden-orange progress bar.
 */
@Composable
fun GameLoadingOverlay(
    gameScreen: OverlayScreen,
    onLoaded: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = remember(gameScreen) { Animatable(0f) }
    val stripeShift by rememberInfiniteTransition(label = "loading_stripe").animateFloat(
        initialValue = 0f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(tween(450, easing = LinearEasing)),
        label = "shift",
    )

    LaunchedEffect(gameScreen) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
        )
        onLoaded()
    }

    val (title, imageRes, topBg, midBg, bottomBg) = when (gameScreen) {
        OverlayScreen.ROULETTE -> GameLoadMeta("Roulette", null, Color(0xFFB5E3EC), Color(0xFFCDE9C9), Color(0xFF285943))
        OverlayScreen.GREEDY_ELEPHANT -> GameLoadMeta("Greedy", R.drawable.img_greedy_elephant_1798618793645, Color(0xFF173D1A), Color(0xFF2D5F2B), Color(0xFF122814))
        OverlayScreen.GREEDY_STAR -> GameLoadMeta("Greedy Star", R.drawable.img_greedy_mascot, Color(0xFF1B144A), Color(0xFF42226D), Color(0xFF140E32))
        OverlayScreen.FRUIT_PARTY -> GameLoadMeta("FruitParty2", R.drawable.img_fruit_party, Color(0xFF2B124D), Color(0xFF5D2A8A), Color(0xFF1A0E33))
        OverlayScreen.DRAGON_TIGER -> GameLoadMeta("Dragon vs Tiger", R.drawable.img_dragon_tiger, Color(0xFF4A0D16), Color(0xFF7D2E0A), Color(0xFF1E0F24))
        OverlayScreen.LUCKY_WHEEL -> GameLoadMeta("Luck77", null, Color(0xFF1A0F4A), Color(0xFF44248F), Color(0xFF120C2E))
        else -> GameLoadMeta("Game", null, Color(0xFF0D213B), Color(0xFF183D5B), Color(0xFF0C1628))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(topBg, midBg, bottomBg))),
        contentAlignment = Alignment.Center,
    ) {
        // Misty waterfall light shafts & floating sparkles background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val shafts = listOf(0.18f, 0.42f, 0.68f, 0.86f)
            shafts.forEach { fx ->
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.04f), Color.Transparent),
                    ),
                    topLeft = Offset(size.width * fx - 26.dp.toPx(), 0f),
                    size = Size(52.dp.toPx(), size.height * 0.72f),
                )
            }
            val sparkles = listOf(
                0.15f to 0.22f, 0.82f to 0.26f, 0.28f to 0.42f,
                0.76f to 0.48f, 0.22f to 0.66f, 0.85f to 0.62f,
            )
            sparkles.forEach { (fx, fy) ->
                val p = Offset(size.width * fx, size.height * fy)
                drawCircle(color = Color.White.copy(alpha = 0.55f), radius = 6.dp.toPx(), center = p)
                drawCircle(color = Color.White.copy(alpha = 0.9f), radius = 2.5.dp.toPx(), center = p)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            if (gameScreen == OverlayScreen.ROULETTE) {
                // Glossy golden Roulette wheel emblem matching loading screenshot
                MiniRouletteEmblem(modifier = Modifier.size(168.dp))
            } else if (gameScreen == OverlayScreen.LUCKY_WHEEL) {
                Luck77EmblemLogo(size = 152.dp)
            } else if (imageRes != null) {
                BundledImage(
                    resId = imageRes,
                    contentDescription = "$title loading emblem",
                    modifier = Modifier
                        .size(152.dp)
                        .clip(CircleShape)
                        .border(4.dp, StarGoldBright, CircleShape),
                )
            }

            // Outlined white-orange bold title matching screenshot
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = title,
                    color = Color(0xFFFF6D00),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.offset(x = 2.dp, y = 2.dp),
                )
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Loading... ${(progress.value * 100).toInt()}%",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            )

            // Diagonal-striped golden-orange progress bar matching Screenshot 1
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF1A2A32))
                    .border(2.2.dp, Color.White, RoundedCornerShape(50))
                    .padding(2.dp),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val fillW = (size.width * progress.value).coerceAtLeast(0f)
                    if (fillW > 2f) {
                        val barPath = Path().apply {
                            addRoundRect(
                                androidx.compose.ui.geometry.RoundRect(
                                    left = 0f,
                                    top = 0f,
                                    right = fillW,
                                    bottom = size.height,
                                    cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                                ),
                            )
                        }
                        clipPath(barPath) {
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    listOf(Color(0xFFFF8F00), Color(0xFFFFCA28), Color(0xFFFF6D00)),
                                ),
                                size = Size(fillW, size.height),
                            )
                            var x = -size.height + (stripeShift % 28f)
                            while (x < fillW + size.height) {
                                val stripe = Path().apply {
                                    moveTo(x, size.height)
                                    lineTo(x + 12f, size.height)
                                    lineTo(x + 12f + size.height * 0.7f, 0f)
                                    lineTo(x + size.height * 0.7f, 0f)
                                    close()
                                }
                                drawPath(stripe, color = Color.White.copy(alpha = 0.28f))
                                x += 28f
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class GameLoadMeta(
    val title: String,
    val imageRes: Int?,
    val topBg: Color,
    val midBg: Color,
    val bottomBg: Color,
)

@Composable
private fun MiniRouletteEmblem(modifier: Modifier = Modifier) {
    val spin by rememberInfiniteTransition(label = "mini_roul").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
        label = "deg",
    )
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension / 2f
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFA000), Color(0xFF9C5400))),
            radius = r,
            center = c,
        )
        drawCircle(color = Color(0xFF1B5E20), radius = r * 0.84f, center = c)
        val pockets = 24
        val sweep = 360f / pockets
        for (i in 0 until pockets) {
            val col = when {
                i == 0 -> Color(0xFF00C853)
                i % 2 == 0 -> Color(0xFF212121)
                else -> Color(0xFFD50000)
            }
            drawArc(
                color = col,
                startAngle = spin + i * sweep,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = Offset(c.x - r * 0.80f, c.y - r * 0.80f),
                size = Size(r * 1.60f, r * 1.60f),
            )
        }
        drawCircle(color = Color(0xFF8D5524), radius = r * 0.50f, center = c)
        for (arm in 0 until 4) {
            val rad = (spin * 0.5f + arm * 90f) * PI / 180.0
            val ex = c.x + (r * 0.42f) * cos(rad).toFloat()
            val ey = c.y + (r * 0.42f) * sin(rad).toFloat()
            drawLine(color = Color(0xFFFFE082), start = c, end = Offset(ex, ey), strokeWidth = 5.dp.toPx())
            drawCircle(color = Color(0xFFFFF59D), radius = 5.dp.toPx(), center = Offset(ex, ey))
        }
        drawCircle(color = Color(0xFFFFD54F), radius = 10.dp.toPx(), center = c)
        // Orbiting white ivory ball
        val ballRad = (-spin * 1.8f) * PI / 180.0
        val bx = c.x + (r * 0.72f) * cos(ballRad).toFloat()
        val by = c.y + (r * 0.72f) * sin(ballRad).toFloat()
        drawCircle(color = Color.White, radius = 9.dp.toPx(), center = Offset(bx, by))
    }
}
