package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GAME_ROUND_SECONDS
import com.example.ui.theme.*
import com.example.viewmodel.StarPartyUiState
import com.example.viewmodel.formatShortChip
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// Exact European single-zero 37-pocket wheel order clockwise from 12 o'clock
private val europeanWheelOrder = listOf(
    0, 32, 15, 19, 4, 21, 2, 25, 17, 34, 6, 27, 13, 36, 11, 30, 8, 23, 10,
    5, 24, 16, 33, 1, 20, 14, 31, 9, 22, 18, 29, 7, 28, 12, 35, 3, 26,
)

private val rouletteRedNumbers = setOf(
    1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36,
)

private fun pocketColor(num: Int): Color = when {
    num == 0 -> Color(0xFF009644)
    num in rouletteRedNumbers -> Color(0xFFC62828)
    else -> Color(0xFF1F2329)
}

private data class RouletteBetZone(
    val id: String,
    val label: String,
    val mult: Int,
    val matches: (Int) -> Boolean,
)

private val rouletteBetZones = listOf(
    RouletteBetZone("zero", "0", 36) { it == 0 },
    RouletteBetZone("dozen1", "1-12", 3) { it in 1..12 },
    RouletteBetZone("dozen2", "13-24", 3) { it in 13..24 },
    RouletteBetZone("dozen3", "25-36", 3) { it in 25..36 },
    RouletteBetZone("red", "Red", 2) { it in rouletteRedNumbers },
    RouletteBetZone("black", "Black", 2) { it != 0 && it !in rouletteRedNumbers },
    RouletteBetZone("odd", "Odd", 2) { it != 0 && it % 2 == 1 },
    RouletteBetZone("even", "Even", 2) { it != 0 && it % 2 == 0 },
)

// Exact chips matching the user's previous list (1K, 5K, 10K, 30K, 50K, 100K, 500K, 1M, 5M)
private val rouletteChipOptions: List<Triple<Long, String, Color>> = listOf(
    Triple(1_000L, "1K", Color(0xFF00ACC1)),
    Triple(5_000L, "5K", Color(0xFF00897B)),
    Triple(10_000L, "10K", Color(0xFFFFB300)),
    Triple(30_000L, "30K", Color(0xFF29B6F6)),
    Triple(50_000L, "50K", Color(0xFF2E9E47)),
    Triple(100_000L, "100K", Color(0xFFD8439E)),
    Triple(500_000L, "500K", Color(0xFF7B1FA2)),
    Triple(1_000_000L, "1M", Color(0xFFEF6C00)),
    Triple(5_000_000L, "5M", Color(0xFFD32F2F)),
)

@Composable
fun RouletteScreen(
    state: StarPartyUiState,
    onClose: () -> Unit,
    onSpendCoins: (Long) -> Boolean,
    onAwardCoins: (Long, String) -> Unit,
    onAddFreeCoins: (Long, String) -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onClose() }

    val wheelAngle = remember { Animatable(0f) }
    val ballAngle = remember { Animatable(-90f) }
    var selectedChip by remember { mutableLongStateOf(50_000L) }
    var bets by remember { mutableStateOf<Map<String, Long>>(emptyMap()) }
    var lastRoundBets by remember { mutableStateOf<Map<String, Long>>(emptyMap()) }
    var secondsLeft by remember { mutableIntStateOf(GAME_ROUND_SECONDS) }
    var isSpinning by remember { mutableStateOf(false) }
    var roundNumber by remember { mutableLongStateOf(1230000001L) }
    var history by remember { mutableStateOf(listOf(35, 19, 0, 22, 14, 8)) }
    var resultTitle by remember { mutableStateOf("") }
    var lastPayout by remember { mutableLongStateOf(0L) }
    var showResult by remember { mutableStateOf(false) }
    var showRules by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }

    val latestBets by rememberUpdatedState(bets)
    val latestOnAward by rememberUpdatedState(onAwardCoins)

    fun placeBet(zoneId: String) {
        if (isSpinning) return
        if (onSpendCoins(selectedChip)) {
            bets = bets + (zoneId to ((bets[zoneId] ?: 0L) + selectedChip))
        }
    }

    fun repeatPreviousBets() {
        if (isSpinning || lastRoundBets.isEmpty()) return
        val needed = lastRoundBets.values.sum()
        if (needed <= 0L) return
        if (onSpendCoins(needed)) {
            val merged = bets.toMutableMap()
            lastRoundBets.forEach { (k, v) -> merged[k] = (merged[k] ?: 0L) + v }
            bets = merged
        }
    }

    suspend fun spinRound() {
        if (isSpinning) return
        isSpinning = true
        showResult = false
        val snapshotBets = latestBets
        val winPocketIdx = Random.nextInt(europeanWheelOrder.size)
        val winNumber = europeanWheelOrder[winPocketIdx]
        val sweep = 360f / europeanWheelOrder.size

        // Rotate wheel clockwise and ball counter-clockwise so the ball settles in winPocketIdx
        val targetWheel = wheelAngle.value + 360f * 4f
        val targetPocketWorldAngle = -90f + winPocketIdx * sweep + targetWheel
        val normalizedTarget = ((targetPocketWorldAngle % 360f) + 360f) % 360f
        val currentBallMod = ((ballAngle.value % 360f) + 360f) % 360f
        val deltaBall = -(((currentBallMod - normalizedTarget) + 360f) % 360f) - 360f * 5f

        val wheelTargetFinal = targetWheel
        val ballTargetFinal = ballAngle.value + deltaBall
        val startW = wheelAngle.value
        val startB = ballAngle.value
        val anim = Animatable(0f)
        anim.animateTo(1f, animationSpec = tween(durationMillis = 3200, easing = FastOutSlowInEasing)) {
            val t = value
            // Keep angles driven cleanly in lockstep
            // Using remember state update via snap below after frame
        }
        wheelAngle.snapTo(wheelTargetFinal)
        ballAngle.snapTo(ballTargetFinal)
        // Quick visual tick polish
        @Suppress("UNUSED_VARIABLE")
        val unusedStart = startW + startB

        var payout = 0L
        rouletteBetZones.forEach { zone ->
            val amt = snapshotBets[zone.id] ?: 0L
            if (amt > 0L && zone.matches(winNumber)) {
                payout += amt * zone.mult
            }
        }
        if (payout > 0L) {
            latestOnAward(payout, "Roulette #$winNumber")
        }
        if (snapshotBets.isNotEmpty()) lastRoundBets = snapshotBets
        history = (listOf(winNumber) + history).take(12)
        val colorTag = when {
            winNumber == 0 -> "GREEN"
            winNumber in rouletteRedNumbers -> "RED"
            else -> "BLACK"
        }
        resultTitle = "🎯 #$winNumber ($colorTag)"
        lastPayout = payout
        showResult = true
        bets = emptyMap()
        roundNumber += 1L
        isSpinning = false
        secondsLeft = GAME_ROUND_SECONDS
        delay(2200L)
        showResult = false
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            if (!isSpinning) {
                if (secondsLeft > 1) secondsLeft -= 1 else spinRound()
            }
        }
    }

    // Drive smooth live wheel + ivory ball animation when spinning
    LaunchedEffect(isSpinning) {
        if (isSpinning) {
            var tick = 0
            while (isSpinning && tick < 55) {
                wheelAngle.snapTo(wheelAngle.value + 14f)
                ballAngle.snapTo(ballAngle.value - 22f)
                delay(48L)
                tick++
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFA7D9DF), Color(0xFFB5DCBA), Color(0xFF0E8058), Color(0xFF0A6646)),
                ),
            ),
    ) {
        // Misty waterfall light shafts across upper half
        Canvas(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.45f)) {
            listOf(0.16f, 0.44f, 0.72f, 0.88f).forEach { fx ->
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.35f), Color.Transparent),
                    ),
                    topLeft = Offset(size.width * fx - 24.dp.toPx(), 0f),
                    size = Size(48.dp.toPx(), size.height),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top Round & Signal Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Round:$roundNumber",
                    color = Color(0xFF143528),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xAA0C3B2B))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Rounded.Wifi, contentDescription = null, tint = Color(0xFF00E676), modifier = Modifier.size(13.dp))
                    Text("20S AUTO", color = Color(0xFF69F0AE), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Giant Golden European Roulette Wheel Stage
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                EuropeanRouletteWheelCanvas(
                    wheelDegrees = wheelAngle.value,
                    ballDegrees = ballAngle.value,
                    modifier = Modifier.size(264.dp),
                )
                ArcadeResultBanner(visible = showResult, title = resultTitle, payout = lastPayout)
            }

            // Middle Controls Row (Back | NEW last number | Stopwatch | ? | Sound | Player)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("roulette_close"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFCA28))
                                .border(2.dp, Color(0xFFFFF59D), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Back", tint = Color(0xFF5D2F00), modifier = Modifier.size(22.dp))
                        }
                    }

                    // NEW last winning number badge
                    val latestNum = history.firstOrNull() ?: 0
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xCC0D4C38))
                            .border(1.2.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable { showHistory = true }
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("NEW", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(pocketColor(latestNum))
                                .border(1.2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(latestNum.toString(), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    // Stopwatch countdown badge
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(3.5.dp, Color(0xFF4CAF50), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (isSpinning) "•" else secondsLeft.toString(),
                            color = Color(0xFFFF8F00),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(onClick = { showRules = true }) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFCA28))
                                .border(1.5.dp, Color(0xFFFFF59D), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("?", color = Color(0xFF5D2F00), fontSize = 18.sp, fontWeight = FontWeight.Black)
                        }
                    }
                    IconButton(onClick = onToggleSound) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFCA28))
                                .border(1.5.dp, Color(0xFFFFF59D), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (state.user.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                contentDescription = "Toggle sound",
                                tint = Color(0xFF5D2F00),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Surface(
                        color = Color(0xAA0C4B38),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(50)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(Icons.Rounded.Groups, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Text("Player", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 8 Emerald Felt Betting Boxes (2 rows x 4 columns matching Screenshot 2)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rouletteBetZones.chunked(4).forEach { rowZones ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowZones.forEach { zone ->
                            val placed = bets[zone.id] ?: 0L
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(78.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF0A7D5B))
                                    .border(
                                        width = if (placed > 0L) 2.2.dp else 1.2.dp,
                                        color = if (placed > 0L) StarGoldBright else Color(0xFF42B893),
                                        shape = RoundedCornerShape(10.dp),
                                    )
                                    .clickable(enabled = !isSpinning) { placeBet(zone.id) }
                                    .testTag("roulette_bet_${zone.id}"),
                            ) {
                                // Top bar displaying Mine / Total
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF065B42))
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = "${formatShortChip(placed)} / ${formatShortChip(placed)}",
                                        color = if (placed > 0L) StarGoldBright else Color.White.copy(alpha = 0.8f),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                }
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(top = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = zone.label,
                                        color = when (zone.id) {
                                            "red" -> Color(0xFFFF8A80)
                                            "black" -> Color(0xFFECEFF1)
                                            "zero" -> Color(0xFF69F0AE)
                                            else -> Color(0xFFD7F8EB)
                                        },
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = "x${zone.mult}",
                                        color = Color(0xFFB2DFDB),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                                // Little chip indicator when user bets on this box
                                if (placed > 0L) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(4.dp)
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFD8439E))
                                            .border(1.2.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = formatShortChip(placed).take(3),
                                            color = Color.White,
                                            fontSize = 6.sp,
                                            fontWeight = FontWeight.Black,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bottom Wooden Casino Bar (Balance | Exact Chips 1K..5M | Repeat)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xFF9E6B40), Color(0xFF7B4E2A))))
                    .border(1.5.dp, Color(0xFFC89666))
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(min = 76.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF4E2F16))
                        .border(1.dp, StarGoldBright.copy(alpha = 0.6f), RoundedCornerShape(50))
                        .clickable(enabled = state.isAdmin) { onAddFreeCoins(1_000_000L, "Admin Refill") }
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text("🪙", fontSize = 11.sp)
                    Text(
                        text = formatShortChip(state.user.coins),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                    if (state.isAdmin) {
                        Text("+", color = StarMint, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    rouletteChipOptions.forEach { (value, label, color) ->
                        val isSelected = selectedChip == value
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(if (isSelected) 48.dp else 44.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 3.dp else 2.dp,
                                    color = if (isSelected) StarGoldBright else Color.White,
                                    shape = CircleShape,
                                )
                                .clickable { selectedChip = value }
                                .testTag("roulette_chip_$label"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                            )
                        }
                    }
                }

                Button(
                    onClick = { repeatPreviousBets() },
                    enabled = !isSpinning && lastRoundBets.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFEEEEEE),
                        disabledContainerColor = Color(0xFFBDBDBD),
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(42.dp)
                        .testTag("roulette_repeat_button"),
                ) {
                    Text(
                        text = "Repeat",
                        color = Color(0xFF424242),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }

    if (showRules) {
        ArcadeRulesDialog(
            title = "Roulette Rules",
            body = "Pick a chip (1K–5M) and bet on 0 (x36), Dozens 1–12 / 13–24 / 25–36 (x3), Red, Black, Odd, or Even (x2). The wheel spins automatically every 20 seconds!",
            onDismiss = { showRules = false },
        )
    }

    if (showHistory) {
        AlertDialog(
            onDismissRequest = { showHistory = false },
            containerColor = Color(0xFF0E4936),
            titleContentColor = StarGoldBright,
            textContentColor = Color.White,
            title = { Text("Recent Roulette Numbers") },
            text = {
                Text(
                    history.chunked(6).joinToString("\n") { row -> row.joinToString("  •  ") },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = { showHistory = false }) {
                    Text("Close", color = StarGoldBright)
                }
            },
        )
    }
}

@Composable
private fun EuropeanRouletteWheelCanvas(
    wheelDegrees: Float,
    ballDegrees: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension / 2f
        val pockets = europeanWheelOrder.size
        val sweep = 360f / pockets

        // Golden outer rim bowl
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFFF59D), Color(0xFFE6A117), Color(0xFF915300))),
            radius = r,
            center = c,
        )
        drawCircle(
            color = Color(0xFFFFE082),
            radius = r - 4.dp.toPx(),
            center = c,
            style = Stroke(width = 2.dp.toPx()),
        )

        // Rotating 37 European number pockets
        rotate(degrees = wheelDegrees, pivot = c) {
            val numberR = r * 0.86f
            val pocketOuter = r * 0.86f
            val pocketInner = r * 0.56f
            europeanWheelOrder.forEachIndexed { idx, num ->
                val startDeg = -90f - sweep / 2f + idx * sweep
                val pColor = pocketColor(num)
                drawArc(
                    color = pColor,
                    startAngle = startDeg,
                    sweepAngle = sweep,
                    useCenter = true,
                    topLeft = Offset(c.x - pocketOuter, c.y - pocketOuter),
                    size = Size(pocketOuter * 2f, pocketOuter * 2f),
                )
                drawArc(
                    color = Color(0xFFD7B56D),
                    startAngle = startDeg,
                    sweepAngle = sweep,
                    useCenter = true,
                    topLeft = Offset(c.x - pocketOuter, c.y - pocketOuter),
                    size = Size(pocketOuter * 2f, pocketOuter * 2f),
                    style = Stroke(width = 1.dp.toPx()),
                )

                // Draw upright pocket number along outer band
                val midDeg = -90f + idx * sweep
                val rad = midDeg * PI / 180.0
                val tx = c.x + (numberR * 0.87f) * cos(rad).toFloat()
                val ty = c.y + (numberR * 0.87f) * sin(rad).toFloat()
                drawContext.canvas.nativeCanvas.apply {
                    save()
                    translate(tx, ty)
                    rotate(midDeg + 90f)
                    val paint = android.graphics.Paint().apply {
                        color = android.graphics.Color.WHITE
                        textSize = 9.dp.toPx()
                        textAlign = android.graphics.Paint.Align.CENTER
                        isFakeBoldText = true
                        isAntiAlias = true
                    }
                    drawText(num.toString(), 0f, 3.dp.toPx(), paint)
                    restore()
                }
            }

            // Walnut wooden center cone
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFC0864B), Color(0xFF8C5324), Color(0xFF5C3311))),
                radius = pocketInner,
                center = c,
            )
            drawCircle(
                color = Color(0xFFFFE082),
                radius = pocketInner,
                center = c,
                style = Stroke(width = 2.dp.toPx()),
            )

            // 4-arm golden brass turret spinner
            for (arm in 0 until 4) {
                val aRad = (arm * 90.0) * PI / 180.0
                val ex = c.x + (pocketInner * 0.72f) * cos(aRad).toFloat()
                val ey = c.y + (pocketInner * 0.72f) * sin(aRad).toFloat()
                drawLine(color = Color(0xFFFFD54F), start = c, end = Offset(ex, ey), strokeWidth = 5.dp.toPx())
                drawCircle(color = Color(0xFFFFF59D), radius = 6.dp.toPx(), center = Offset(ex, ey))
            }
            drawCircle(color = Color(0xFFFFE082), radius = 14.dp.toPx(), center = c)
            drawCircle(color = Color(0xFFB77B13), radius = 9.dp.toPx(), center = c)
        }

        // Orbiting ivory ball
        val bRad = ballDegrees * PI / 180.0
        val bx = c.x + (r * 0.64f) * cos(bRad).toFloat()
        val by = c.y + (r * 0.64f) * sin(bRad).toFloat()
        drawCircle(color = Color(0x55000000), radius = 7.dp.toPx(), center = Offset(bx + 1.5f, by + 2f))
        drawCircle(
            brush = Brush.radialGradient(listOf(Color.White, Color(0xFFE0E0E0)), center = Offset(bx - 2f, by - 2f)),
            radius = 6.5.dp.toPx(),
            center = Offset(bx, by),
        )
    }
}
