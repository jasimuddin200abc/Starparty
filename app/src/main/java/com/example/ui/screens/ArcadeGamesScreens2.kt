package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GAME_ROUND_SECONDS
import com.example.ui.theme.*
import com.example.viewmodel.StarPartyUiState
import com.example.viewmodel.formatShortChip
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private data class WheelBetOption(
    val id: String,
    val name: String,
    val symbol: String,
    val mult: Int,
    val color: Color,
    val sliceColor: Color,
    val weight: Int,
    val is77Logo: Boolean = false,
)

// Ordered LEFT -> CENTER -> RIGHT so 77 sits squarely in the MIDDLE between Watermelon (x2) and Cherry (x2)!
private val luck77BetOptions = listOf(
    WheelBetOption(
        id = "watermelon",
        name = "Melon",
        symbol = "🍉",
        mult = 2,
        color = Color(0xFFD9304F),
        sliceColor = Color(0xFF8E1431),
        weight = 44,
    ),
    WheelBetOption(
        id = "lucky77",
        name = "77",
        symbol = "77",
        mult = 8,
        color = Color(0xFFFF8F00),
        sliceColor = Color(0xFFB71C1C),
        weight = 12,
        is77Logo = true,
    ),
    WheelBetOption(
        id = "cherry",
        name = "Cherry",
        symbol = "🍒",
        mult = 2,
        color = Color(0xFFC2185B),
        sliceColor = Color(0xFF6E0E3B),
        weight = 44,
    ),
)

// EXACT 3-SLICE wheel (120° each): Slice 0 = 77 (x8), Slice 1 = Watermelon (x2), Slice 2 = Cherry (x2)
private val luck77WheelSlices: List<WheelBetOption> = listOf(
    luck77BetOptions[1], // 77 (x8)
    luck77BetOptions[0], // Watermelon (x2)
    luck77BetOptions[2], // Cherry (x2)
)

private fun pickWeightedLuck77Index(): Int {
    val total = luck77WheelSlices.sumOf { it.weight }
    var roll = Random.nextInt(total)
    luck77WheelSlices.forEachIndexed { idx, s ->
        roll -= s.weight
        if (roll < 0) return idx
    }
    return 1
}

/**
 * Reusable glossy Luck77 logo emblem matching the user's reference card artwork
 * (blue-violet carnival wheel, watermelons, red fruit, and bold fiery red-gold 77 in front).
 */
@Composable
fun Luck77EmblemLogo(
    size: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.radialGradient(listOf(Color(0xFF7B3FE4), Color(0xFF281668), Color(0xFF130B38))),
            )
            .border(2.dp, StarGoldBright, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val r = this.size.minDimension * 0.42f
            drawCircle(
                color = StarGoldBright,
                radius = r,
                center = c,
                style = Stroke(width = 3.dp.toPx()),
            )
            drawCircle(
                color = Color(0xFF4F2EB8),
                radius = r * 0.72f,
                center = c,
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFFFF59D), Color(0xFFFF8F00)), center = c),
                radius = r * 0.30f,
                center = c,
            )
        }
        Text(
            text = "🍉",
            fontSize = (size.value * 0.24f).sp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = (size.value * 0.08f).dp, top = (size.value * 0.06f).dp),
        )
        Text(
            text = "🍎",
            fontSize = (size.value * 0.24f).sp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = (size.value * 0.08f).dp, top = (size.value * 0.06f).dp),
        )
        // Bold Fiery 77 overlapping front-center matching screenshot
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = (size.value * 0.04f).dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "77",
                color = Color(0xFFFFEB3B),
                fontSize = (size.value * 0.46f).sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                letterSpacing = (-2).sp,
                modifier = Modifier.offset(x = 1.5.dp, y = 1.5.dp),
            )
            Text(
                text = "77",
                color = Color(0xFFE53935),
                fontSize = (size.value * 0.46f).sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                letterSpacing = (-2).sp,
            )
        }
    }
}

@Composable
fun LuckyWheelScreen(
    state: StarPartyUiState,
    onClose: () -> Unit,
    onSpendCoins: (Long) -> Boolean,
    onAwardCoins: (Long, String) -> Unit,
    onAddFreeCoins: (Long, String) -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onClose() }
    val rotation = remember { Animatable(0f) }
    var selectedChip by remember { mutableLongStateOf(10_000L) }
    var bets by remember { mutableStateOf<Map<String, Long>>(emptyMap()) }
    var secondsLeft by remember { mutableIntStateOf(GAME_ROUND_SECONDS) }
    var isSpinning by remember { mutableStateOf(false) }
    var resultTitle by remember { mutableStateOf("") }
    var lastPayout by remember { mutableLongStateOf(0L) }
    var showResult by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf(listOf("🍉", "77", "🍒", "🍉", "🍒", "🍉")) }
    var showRules by remember { mutableStateOf(false) }

    suspend fun spinWheel() {
        if (isSpinning) return
        isSpinning = true
        showResult = false
        val winningIndex = pickWeightedLuck77Index()
        val sliceAngle = 360f / luck77WheelSlices.size // 120 deg per slice (exact 3 slices!)
        val desiredAngle = ((360f - (winningIndex * sliceAngle)) % 360f + 360f) % 360f
        val currentMod = ((rotation.value % 360f) + 360f) % 360f
        val delta = ((desiredAngle - currentMod) + 360f) % 360f
        val target = rotation.value + 360f * 5 + delta
        rotation.animateTo(target, animationSpec = tween(durationMillis = 2800, easing = FastOutSlowInEasing))

        val winner = luck77WheelSlices[winningIndex]
        val payout = (bets[winner.id] ?: 0L) * winner.mult
        if (payout > 0L) onAwardCoins(payout, "Luck77 ${winner.name}")
        resultTitle = if (winner.is77Logo) "77 Luck77 (x8)" else "${winner.symbol} ${winner.name} (x${winner.mult})"
        lastPayout = payout
        showResult = true
        history = (listOf(winner.symbol) + history).take(7)
        bets = emptyMap()
        isSpinning = false
        secondsLeft = GAME_ROUND_SECONDS
        delay(2200L)
        showResult = false
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            if (!isSpinning) {
                if (secondsLeft > 1) secondsLeft -= 1 else spinWheel()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF150E3A), Color(0xFF281962), Color(0xFF12122B)))),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ArcadeTopBar(
                title = "Luck77",
                accent = StarGoldBright,
                soundEnabled = state.user.soundEnabled,
                onToggleSound = onToggleSound,
                onShowRules = { showRules = true },
                onClose = onClose,
                closeTag = "lucky_wheel_close",
            )

            ArcadeCountdownBadge(secondsLeft = secondsLeft, isResolving = isSpinning, accent = StarGoldBright)

            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    // EXACT 3-SLICE Spinning Wheel (120° each: 77, Watermelon, Cherry)
                    Luck77ThreeSliceWheel(
                        rotationDegrees = rotation.value,
                        wheelSize = 248.dp,
                    )

                    // 3 Betting Buttons: Watermelon (x2) | 77 (x8 CENTER!) | Cherry (x2)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        luck77BetOptions.forEach { option ->
                            val placed = bets[option.id] ?: 0L
                            val isCenter77 = option.is77Logo
                            Column(
                                modifier = Modifier
                                    .weight(if (isCenter77) 1.18f else 1f)
                                    .height(if (isCenter77) 114.dp else 94.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        if (isCenter77) {
                                            Brush.verticalGradient(listOf(Color(0xFFFFB300), Color(0xFFD50000)))
                                        } else {
                                            Brush.verticalGradient(listOf(option.color, option.sliceColor))
                                        },
                                    )
                                    .border(
                                        width = if (placed > 0L || isCenter77) 2.5.dp else 1.5.dp,
                                        color = if (placed > 0L || isCenter77) StarGoldBright else Color.White.copy(alpha = 0.7f),
                                        shape = RoundedCornerShape(18.dp),
                                    )
                                    .clickable(enabled = !isSpinning) {
                                        if (onSpendCoins(selectedChip)) {
                                            bets = bets + (option.id to (placed + selectedChip))
                                        }
                                    }
                                    .padding(horizontal = 6.dp, vertical = 8.dp)
                                    .testTag("wheel_bet_${option.id}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                if (isCenter77) {
                                    Lucky77LogoBadge(size = 50.dp, fontSize = 22.sp)
                                } else {
                                    Text(option.symbol, fontSize = 30.sp)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "x${option.mult}",
                                    color = StarGoldBright,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                )
                                if (placed > 0L) {
                                    Text(
                                        text = formatShortChip(placed),
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
                ArcadeResultBanner(visible = showResult, title = resultTitle, payout = lastPayout)
            }

            ArcadeChipRow(selectedChip = selectedChip, onSelectChip = { selectedChip = it }, testPrefix = "wheel")
            ArcadeBalanceBar(state.user.coins, state.user.todayAcquisition, onAddFreeCoins, isAdmin = state.isAdmin)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xDD17223B))
                    .border(1.dp, StarGoldBright.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("History", color = StarGoldBright, style = MaterialTheme.typography.labelLarge)
                history.forEach { item ->
                    if (item == "77") {
                        Lucky77LogoBadge(size = 26.dp, fontSize = 11.sp)
                    } else {
                        Text(item, fontSize = 20.sp)
                    }
                }
            }
        }
    }

    if (showRules) {
        ArcadeRulesDialog(
            title = "Luck77 Rules",
            body = "The wheel has 3 equal slices: 77 (x8), Watermelon (x2), and Cherry (x2). Bet on Watermelon, Cherry, or the center Luck77 button. Spins automatically every 20 seconds!",
            onDismiss = { showRules = false },
        )
    }
}

@Composable
private fun Lucky77LogoBadge(size: Dp, fontSize: androidx.compose.ui.unit.TextUnit) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(listOf(Color(0xFFFFE066), Color(0xFFFF6D00), Color(0xFF8E0000))),
            )
            .border(2.dp, Color(0xFFFFF59D), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "77",
            color = Color(0xFFFFFDF0),
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            letterSpacing = (-1).sp,
        )
    }
}

@Composable
private fun Luck77ThreeSliceWheel(
    rotationDegrees: Float,
    wheelSize: Dp,
) {
    val discSize = wheelSize - 16.dp
    val sliceSweep = 120f // EXACT 3 equal slices (360 / 3 = 120°)

    Box(modifier = Modifier.size(wheelSize), contentAlignment = Alignment.TopCenter) {
        BoxWithConstraints(
            modifier = Modifier
                .padding(top = 14.dp)
                .size(discSize)
                .clip(CircleShape)
                .graphicsLayer { rotationZ = rotationDegrees },
            contentAlignment = Alignment.Center,
        ) {
            val radiusPx = constraints.maxWidth / 2f
            val symbolRadiusPx = radiusPx * 0.56f

            Canvas(modifier = Modifier.fillMaxSize()) {
                val outerPad = 9.dp.toPx()
                val pieSize = Size(size.width - outerPad * 2, size.height - outerPad * 2)
                val pieTopLeft = Offset(outerPad, outerPad)
                val center = Offset(size.width / 2f, size.height / 2f)
                val outerR = size.minDimension / 2f

                // Outer golden carnival rim
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(Color(0xFFFFE082), Color(0xFFFF8F00), Color(0xFFFFF8E1), Color(0xFFD84315), Color(0xFFFFE082)),
                    ),
                    radius = outerR,
                    center = center,
                )

                // Exact 3 slices (Slice 0 center = -90° = 12 o'clock)
                luck77WheelSlices.forEachIndexed { idx, slice ->
                    val startAngle = -90f - (sliceSweep / 2f) + (idx * sliceSweep)
                    drawArc(
                        brush = Brush.radialGradient(
                            colors = when {
                                slice.is77Logo -> listOf(Color(0xFFFFF176), Color(0xFFFF8F00), Color(0xFFB71C1C))
                                slice.id == "watermelon" -> listOf(Color(0xFF43A047), Color(0xFFD32F2F), Color(0xFF6A0018))
                                else -> listOf(Color(0xFFEC407A), Color(0xFFAD1457), Color(0xFF4A0A35))
                            },
                            center = center,
                            radius = outerR - outerPad,
                        ),
                        startAngle = startAngle,
                        sweepAngle = sliceSweep,
                        useCenter = true,
                        topLeft = pieTopLeft,
                        size = pieSize,
                    )
                    drawArc(
                        color = Color(0xFFFFE57F),
                        startAngle = startAngle,
                        sweepAngle = sliceSweep,
                        useCenter = true,
                        topLeft = pieTopLeft,
                        size = pieSize,
                        style = Stroke(width = 3.dp.toPx()),
                    )
                }

                // Glowing rim lights
                for (i in 0 until 18) {
                    val deg = -90f + i * 20f
                    val rad = deg * PI / 180.0
                    val bx = center.x + (outerR - 4.5.dp.toPx()) * cos(rad).toFloat()
                    val by = center.y + (outerR - 4.5.dp.toPx()) * sin(rad).toFloat()
                    drawCircle(
                        color = if (i % 2 == 0) Color(0xFFFFFFFF) else Color(0xFFFFCA28),
                        radius = 2.8.dp.toPx(),
                        center = Offset(bx, by),
                    )
                }

                // Golden center hub button
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFB300), Color(0xFFB76E00))),
                    radius = 24.dp.toPx(),
                    center = center,
                )
            }

            // Crisp big symbol centered inside each of the 3 slices
            luck77WheelSlices.forEachIndexed { idx, slice ->
                val centerDeg = -90f + idx * sliceSweep
                val rad = centerDeg * PI / 180.0
                val ox = (symbolRadiusPx * cos(rad)).roundToInt()
                val oy = (symbolRadiusPx * sin(rad)).roundToInt()
                Box(
                    modifier = Modifier
                        .offset { IntOffset(ox, oy) }
                        .graphicsLayer { rotationZ = idx * sliceSweep },
                    contentAlignment = Alignment.Center,
                ) {
                    if (slice.is77Logo) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Lucky77LogoBadge(size = 54.dp, fontSize = 23.sp)
                            Text("x8", color = Color(0xFFFFF59D), fontSize = 12.sp, fontWeight = FontWeight.Black)
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = slice.symbol, fontSize = 42.sp)
                            Text("x2", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }

            Text(
                text = "★",
                color = Color(0xFF4A1800),
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
            )
        }

        // Top Pointer Jewel
        Canvas(modifier = Modifier.size(32.dp)) {
            val path = Path().apply {
                moveTo(size.width / 2f, size.height)
                lineTo(2f, 0f)
                lineTo(size.width - 2f, 0f)
                close()
            }
            drawPath(path, color = StarGoldBright)
            drawPath(path, color = Color(0xFF8D1C1C), style = Stroke(width = 2.dp.toPx()))
        }
    }
}
