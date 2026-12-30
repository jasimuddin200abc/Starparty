package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GAME_ROUND_SECONDS
import com.example.ui.components.BundledImage
import com.example.ui.theme.*
import com.example.viewmodel.StarPartyUiState
import com.example.viewmodel.formatCoins
import com.example.viewmodel.formatShortChip
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private data class FoodWheelItem(
    val id: String,
    val name: String,
    val emoji: String,
    val mult: Double,
    val multLabel: String,
    val isMeat: Boolean,
    val angleDeg: Float,
    val weight: Int,
)

// Exact 8 clockwise food crown stations matching the user's screenshot
private val elephantFoodItems = listOf(
    FoodWheelItem("steak", "Steak", "🥩", 50.0, "x50", true, -90f, 2),
    FoodWheelItem("chicken", "Chicken", "🍗", 24.0, "x24", true, -45f, 4),
    FoodWheelItem("pizza", "Pizza", "🍕", 14.0, "x14", true, 0f, 7),
    FoodWheelItem("skewer", "Skewer", "🍖", 10.0, "x10", true, 45f, 10),
    FoodWheelItem("tomato", "Tomato", "🍅", 9.0, "x9", false, 90f, 11),
    FoodWheelItem("pepper", "Pepper", "🫑", 7.0, "x7", false, 135f, 15),
    FoodWheelItem("lettuce", "Lettuce", "🥬", 5.0, "x5", false, 180f, 22),
    FoodWheelItem("onion", "Onion", "🧅", 3.0, "x3", false, 225f, 29),
)

private const val COMBO_MEAT_ID = "combo_meat"
private const val COMBO_VEG_ID = "combo_veg"
private const val COMBO_MEAT_MULT = 4.3
private const val COMBO_VEG_MULT = 1.27

// Exact user-requested betting chips (1000, 5000, 10000, 30000, 50000, 1L, 5L, 1M/10L, 5M)
private val elephantChipOptions: List<Triple<Long, String, Color>> = listOf(
    Triple(1_000L, "1K", Color(0xFF00ACC1)),
    Triple(5_000L, "5K", Color(0xFF00897B)),
    Triple(10_000L, "10K", Color(0xFFFFB300)),
    Triple(30_000L, "30K", Color(0xFF29B6F6)),
    Triple(50_000L, "50K", Color(0xFFFF7043)),
    Triple(100_000L, "100K", Color(0xFF43A047)),
    Triple(500_000L, "500K", Color(0xFF8E24AA)),
    Triple(1_000_000L, "1M", Color(0xFF3949AB)),
    Triple(5_000_000L, "5M", Color(0xFFF57C00)),
)

private fun pickWeightedFoodIndex(): Int {
    val total = elephantFoodItems.sumOf { it.weight }
    var roll = Random.nextInt(total)
    elephantFoodItems.forEachIndexed { idx, item ->
        roll -= item.weight
        if (roll < 0) return idx
    }
    return elephantFoodItems.lastIndex
}

@Composable
fun GreedyElephantScreen(
    state: StarPartyUiState,
    onClose: () -> Unit,
    onSpendCoins: (Long) -> Boolean,
    onAwardCoins: (Long, String) -> Unit,
    onAddFreeCoins: (Long, String) -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onClose() }

    var selectedChip by remember { mutableLongStateOf(10_000L) }
    var bets by remember { mutableStateOf<Map<String, Long>>(emptyMap()) }
    var lastRoundBets by remember { mutableStateOf<Map<String, Long>>(emptyMap()) }
    var secondsLeft by remember { mutableIntStateOf(GAME_ROUND_SECONDS) }
    var isSpinning by remember { mutableStateOf(false) }
    var activeHighlightIndex by remember { mutableIntStateOf(0) }
    var roundNumber by remember { mutableLongStateOf(202612300001L) }
    var history by remember { mutableStateOf(listOf("🍕", "🍅", "🫑", "🍖", "🧅")) }
    var resultTitle by remember { mutableStateOf("") }
    var lastPayout by remember { mutableLongStateOf(0L) }
    var showResult by remember { mutableStateOf(false) }
    var showRules by remember { mutableStateOf(false) }
    var showRecords by remember { mutableStateOf(false) }

    val latestBets by rememberUpdatedState(bets)
    val latestOnAward by rememberUpdatedState(onAwardCoins)

    val mineTotal = bets.values.sum()

    fun placeBet(id: String) {
        if (isSpinning) return
        if (onSpendCoins(selectedChip)) {
            bets = bets + (id to ((bets[id] ?: 0L) + selectedChip))
        }
    }

    fun repeatPreviousBets() {
        if (isSpinning || lastRoundBets.isEmpty()) return
        val needed = lastRoundBets.values.sum()
        if (needed <= 0L) return
        if (onSpendCoins(needed)) {
            val merged = bets.toMutableMap()
            lastRoundBets.forEach { (k, v) ->
                merged[k] = (merged[k] ?: 0L) + v
            }
            bets = merged
        }
    }

    suspend fun spinRound() {
        if (isSpinning) return
        isSpinning = true
        showResult = false
        val snapshotBets = latestBets
        val winIdx = pickWeightedFoodIndex()
        val totalSteps = elephantFoodItems.size * 3 + ((winIdx - activeHighlightIndex + elephantFoodItems.size) % elephantFoodItems.size)
        for (step in 1..totalSteps) {
            activeHighlightIndex = (activeHighlightIndex + 1) % elephantFoodItems.size
            val delayMs = when {
                totalSteps - step < 3 -> 240L
                totalSteps - step < 6 -> 150L
                else -> 75L
            }
            delay(delayMs)
        }

        val winner = elephantFoodItems[winIdx]
        var payout = 0L
        snapshotBets[winner.id]?.let { amt ->
            payout += (amt * winner.mult).toLong()
        }
        if (winner.isMeat) {
            snapshotBets[COMBO_MEAT_ID]?.let { amt ->
                payout += (amt * COMBO_MEAT_MULT).toLong()
            }
        } else {
            snapshotBets[COMBO_VEG_ID]?.let { amt ->
                payout += (amt * COMBO_VEG_MULT).toLong()
            }
        }

        if (payout > 0L) {
            latestOnAward(payout, "Greedy Elephant ${winner.name}")
        }
        if (snapshotBets.isNotEmpty()) {
            lastRoundBets = snapshotBets
        }
        history = (listOf(winner.emoji) + history).take(12)
        resultTitle = "${winner.emoji} ${winner.name} (${winner.multLabel})"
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF10240E), Color(0xFF1C3B17), Color(0xFF2F4F21), Color(0xFF47692C)),
                ),
            ),
    ) {
        // Jungle silhouette hills & palm fronds background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val hillPath = Path().apply {
                moveTo(0f, size.height * 0.72f)
                quadraticTo(size.width * 0.3f, size.height * 0.65f, size.width * 0.55f, size.height * 0.74f)
                quadraticTo(size.width * 0.8f, size.height * 0.80f, size.width, size.height * 0.70f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(hillPath, color = Color(0xFF3E5E24).copy(alpha = 0.65f))

            // Subtle dark jungle canopy arcs along top corners
            drawCircle(color = Color(0xFF0B190A).copy(alpha = 0.65f), radius = size.width * 0.35f, center = Offset(0f, size.height * 0.08f))
            drawCircle(color = Color(0xFF0B190A).copy(alpha = 0.65f), radius = size.width * 0.35f, center = Offset(size.width, size.height * 0.08f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top Bar matching screenshot
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("greedy_elephant_close"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF5D2014))
                            .border(1.8.dp, StarGoldBright, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Close", tint = StarGoldBright, modifier = Modifier.size(24.dp))
                    }
                }

                // Recent History Strip
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF551E12))
                        .border(1.5.dp, StarGoldBright.copy(alpha = 0.85f), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    history.take(5).forEach { emoji ->
                        Text(emoji, fontSize = 15.sp)
                    }
                }

                // Win today pill
                Row(
                    modifier = Modifier
                        .height(32.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF551E12))
                        .border(1.5.dp, StarGoldBright, RoundedCornerShape(50))
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("Win today", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    Text("🪙", fontSize = 11.sp)
                    Text(formatShortChip(state.user.todayAcquisition), color = StarGoldBright, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }

                IconButton(onClick = { showRecords = true }) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFB300))
                            .border(1.5.dp, Color(0xFFFFF59D), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = "Records", tint = Color(0xFF4E1B0A), modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Secondary Sub-Row (Players / Round ID on left, Help / Sound on right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFD49218))
                            .border(1.2.dp, Color(0xFFFFF59D), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Groups, contentDescription = "Players", tint = Color(0xFF4E1B0A), modifier = Modifier.size(18.dp))
                    }
                    Text(
                        text = roundNumber.toString(),
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Rounded.Wifi, contentDescription = null, tint = Color(0xFF00E676), modifier = Modifier.size(14.dp))
                        Text("AUTO", color = StarGoldBright, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { showRules = true }) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFD49218))
                                .border(1.2.dp, Color(0xFFFFF59D), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("?", color = Color(0xFF4E1B0A), fontSize = 16.sp, fontWeight = FontWeight.Black)
                        }
                    }
                    IconButton(onClick = onToggleSound) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF8B2E16))
                                .border(1.2.dp, StarGoldBright, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (state.user.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                contentDescription = "Toggle sound",
                                tint = StarGoldBright,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                    }
                }
            }

            // Ferris Wheel Stage with 8 Crown Food Plates + Center Greedy Elephant Hub
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                val stageMin = minOf(maxWidth, maxHeight)
                val radiusDp = (stageMin * 0.36f).coerceIn(104.dp, 148.dp)
                val hubSize = (stageMin * 0.36f).coerceIn(108.dp, 138.dp)
                val plateW = (stageMin * 0.255f).coerceIn(82.dp, 102.dp)

                // Red Ferris Wheel Structure & 8 Radial Spokes
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f - 6.dp.toPx()
                    val rPx = radiusDp.toPx()

                    // Outer dark gold-red ring
                    drawCircle(
                        color = Color(0xFF9C1B15),
                        radius = rPx,
                        center = Offset(cx, cy),
                        style = Stroke(width = 14.dp.toPx()),
                    )
                    drawCircle(
                        color = Color(0xFFE53935),
                        radius = rPx,
                        center = Offset(cx, cy),
                        style = Stroke(width = 8.dp.toPx()),
                    )
                    // 8 radial spokes connecting hub to food plates
                    elephantFoodItems.forEach { item ->
                        val rad = item.angleDeg * PI / 180.0
                        val ex = cx + rPx * cos(rad).toFloat()
                        val ey = cy + rPx * sin(rad).toFloat()
                        drawLine(
                            color = Color(0xFF8E1B16),
                            start = Offset(cx, cy),
                            end = Offset(ex, ey),
                            strokeWidth = 11.dp.toPx(),
                        )
                        drawLine(
                            color = Color(0xFFD32F2F),
                            start = Offset(cx, cy),
                            end = Offset(ex, ey),
                            strokeWidth = 5.dp.toPx(),
                        )
                        // Small bulb midway on spoke
                        val mx = cx + (rPx * 0.66f) * cos(rad).toFloat()
                        val my = cy + (rPx * 0.66f) * sin(rad).toFloat()
                        drawCircle(color = Color(0xFFFF8A65), radius = 3.5.dp.toPx(), center = Offset(mx, my))
                    }
                    // Ferris stand base legs
                    drawLine(color = Color(0xFF8E1B16), start = Offset(cx - 26.dp.toPx(), cy + 20.dp.toPx()), end = Offset(cx - 58.dp.toPx(), size.height), strokeWidth = 18.dp.toPx())
                    drawLine(color = Color(0xFF8E1B16), start = Offset(cx + 26.dp.toPx(), cy + 20.dp.toPx()), end = Offset(cx + 58.dp.toPx(), size.height), strokeWidth = 18.dp.toPx())
                }

                // Center Glowing Yellow Marquee Circle + Cute Baby Elephant + Greedy + Countdown
                Box(
                    modifier = Modifier
                        .offset(y = (-6).dp)
                        .size(hubSize),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension / 2f
                        drawCircle(color = Color(0xFFFF8F00), radius = r, center = c)
                        drawCircle(
                            brush = Brush.radialGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFCA28), Color(0xFFFF8F00))),
                            radius = r - 7.dp.toPx(),
                            center = c,
                        )
                        // 16 marquee light bulbs around the edge
                        for (i in 0 until 16) {
                            val deg = i * 22.5
                            val rad = deg * PI / 180.0
                            val bx = c.x + (r - 4.dp.toPx()) * cos(rad).toFloat()
                            val by = c.y + (r - 4.dp.toPx()) * sin(rad).toFloat()
                            drawCircle(
                                color = if (i % 2 == 0) Color(0xFFFFFFFF) else Color(0xFFFFE57F),
                                radius = 3.2.dp.toPx(),
                                center = Offset(bx, by),
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        BundledImage(
                            resId = R.drawable.img_greedy_elephant_1798618793645,
                            contentDescription = "Greedy Elephant mascot",
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .border(2.dp, Color.White, CircleShape),
                        )
                        Text(
                            text = "Greedy",
                            color = Color(0xFF7B1FA2),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp,
                        )
                        Text(
                            text = if (isSpinning) "SPIN" else "${secondsLeft}s",
                            color = Color(0xFF0091EA),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                        )
                    }
                }

                // 8 Food Crown Plates arranged radially around the Ferris wheel
                elephantFoodItems.forEachIndexed { idx, item ->
                    val rad = item.angleDeg * PI / 180.0
                    val ox = with(androidx.compose.ui.platform.LocalDensity.current) { (radiusDp.toPx() * cos(rad)).roundToInt() }
                    val oy = with(androidx.compose.ui.platform.LocalDensity.current) { (radiusDp.toPx() * sin(rad) - 6.dp.toPx()).roundToInt() }
                    val isHighlighted = activeHighlightIndex == idx
                    val placed = bets[item.id] ?: 0L

                    FoodCrownPlate(
                        emoji = item.emoji,
                        multLabel = item.multLabel,
                        totalAmount = placed,
                        isHighlighted = isHighlighted,
                        isSelected = placed > 0L,
                        widthDp = plateW,
                        onClick = { placeBet(item.id) },
                        modifier = Modifier
                            .offset { IntOffset(ox, oy) }
                            .testTag("elephant_bet_${item.id}"),
                    )
                }

                // Bottom-Left & Bottom-Right Combo Crown Plates matching screenshot (Meat x4.3 & Veggie x1.27)
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    FoodCrownPlate(
                        emoji = "🍖",
                        multLabel = "x4.3",
                        totalAmount = bets[COMBO_MEAT_ID] ?: 0L,
                        isHighlighted = false,
                        isSelected = (bets[COMBO_MEAT_ID] ?: 0L) > 0L,
                        widthDp = 96.dp,
                        onClick = { placeBet(COMBO_MEAT_ID) },
                        modifier = Modifier.testTag("elephant_bet_meat"),
                    )
                    FoodCrownPlate(
                        emoji = "🥗",
                        multLabel = "x1.27",
                        totalAmount = bets[COMBO_VEG_ID] ?: 0L,
                        isHighlighted = false,
                        isSelected = (bets[COMBO_VEG_ID] ?: 0L) > 0L,
                        widthDp = 96.dp,
                        onClick = { placeBet(COMBO_VEG_ID) },
                        modifier = Modifier.testTag("elephant_bet_veg"),
                    )
                }

                ArcadeResultBanner(visible = showResult, title = resultTitle, payout = lastPayout)
            }

            // Stats row (Total / Mine) + Helper guidance line
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Total: ${formatShortChip(mineTotal)}",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Mine: ${formatShortChip(mineTotal)}",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = "Choose investment amount > Food",
                color = StarGoldBright.copy(alpha = 0.9f),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 3.dp),
            )

            // Bottom Red Control Bar (Balance | Scrollable Chips 1K..5M | Repeat)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                    .background(Color(0xFFB33822))
                    .border(1.5.dp, Color(0xFFE07A5F), RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // Balance box
                Column(
                    modifier = Modifier
                        .widthIn(min = 76.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF7A2213))
                        .border(1.dp, StarGoldBright.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                        .clickable(enabled = state.isAdmin) { onAddFreeCoins(1_000_000L, "Admin Refill") }
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Balance:", color = Color(0xFF80D8FF), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("🪙", fontSize = 10.sp)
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
                }

                // Scrollable Poker Chips (1K, 5K, 10K, 30K, 50K, 100K, 500K, 1M, 5M)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    elephantChipOptions.forEach { (value, label, color) ->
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
                                .testTag("elephant_chip_$label"),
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

                // Repeat button matching screenshot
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
                        .testTag("elephant_repeat_button"),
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
            title = "Greedy Elephant Rules",
            body = "Choose a chip (1K, 5K, 10K, 30K, 50K, 100K, 500K, 1M, or 5M) and tap any food crown plate or combo plate (Meat x4.3 / Veggie x1.27). Every 20 seconds the Ferris wheel spins automatically!",
            onDismiss = { showRules = false },
        )
    }

    if (showRecords) {
        AlertDialog(
            onDismissRequest = { showRecords = false },
            containerColor = Color(0xFF2D120C),
            titleContentColor = StarGoldBright,
            textContentColor = Color.White,
            title = { Text("Recent Winning Foods") },
            text = {
                Text(
                    history.chunked(6).joinToString("\n") { row -> row.joinToString("   ") },
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = { showRecords = false }) {
                    Text("Close", color = StarGoldBright)
                }
            },
        )
    }
}

@Composable
private fun FoodCrownPlate(
    emoji: String,
    multLabel: String,
    totalAmount: Long,
    isHighlighted: Boolean,
    isSelected: Boolean,
    widthDp: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(widthDp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Golden Crown Cap + Food Plate
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 10.dp, bottomEnd = 10.dp))
                .background(
                    if (isHighlighted) {
                        Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFF6F00)))
                    } else {
                        Brush.verticalGradient(listOf(Color(0xFF8C1D18), Color(0xFF4B0E0D)))
                    },
                )
                .border(
                    width = if (isHighlighted || isSelected) 2.5.dp else 1.8.dp,
                    color = if (isHighlighted) Color.White else StarGoldBright,
                    shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 10.dp, bottomEnd = 10.dp),
                )
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(emoji, fontSize = 22.sp)
                Text(
                    text = multLabel,
                    color = if (isHighlighted) Color(0xFF3E1200) else Color(0xFFFFD54F),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                )
            }
        }
        // Coral TOTAL strip matching screenshot
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                .background(
                    if (totalAmount > 0L) Color(0xFFFF7043) else Color(0xFFAD5D3B),
                )
                .border(1.dp, StarGoldBright.copy(alpha = 0.85f), RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                .padding(vertical = 1.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "TOTAL:${formatShortChip(totalAmount)}",
                color = Color.White,
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Clip,
            )
        }
    }
}
