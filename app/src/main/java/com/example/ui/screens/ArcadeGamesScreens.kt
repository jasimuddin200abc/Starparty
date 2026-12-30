package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GAME_ROUND_SECONDS
import com.example.ui.components.BundledImage
import com.example.ui.theme.*
import com.example.viewmodel.StarPartyUiState
import com.example.viewmodel.formatShortChip
import kotlinx.coroutines.delay
import kotlin.random.Random

private data class FruitOption(
    val gridIndex: Int,
    val id: String,
    val emoji: String,
    val name: String,
    val multiplier: Int,
    val accent: Color,
    val weight: Int,
)

// 8 bettable fruit tiles surrounding the center LED countdown hub (grid index 4)
// Exact layout & multipliers from the user's FruitParty2 cabinet screenshot
private val fruitOptionsByGridIndex: Map<Int, FruitOption> = listOf(
    FruitOption(0, "lemon", "🍋", "Lemon", 5, Color(0xFFFFEA00), 22),
    FruitOption(1, "raspberry", "🍇", "Berry", 5, Color(0xFFE040FB), 22),
    FruitOption(2, "kiwi", "🥝", "Kiwi", 5, Color(0xFF76FF03), 22),
    FruitOption(3, "cherry", "🍒", "Cherry", 40, Color(0xFFFF1744), 3),
    FruitOption(5, "plum", "🍑", "Plum", 5, Color(0xFFAB47BC), 22),
    FruitOption(6, "melon", "🍉", "Melon", 20, Color(0xFFFF5252), 6),
    FruitOption(7, "banana", "🍌", "Banana", 10, Color(0xFFFFD54F), 11),
    FruitOption(8, "strawberry", "🍓", "Berry", 10, Color(0xFFFF4081), 11),
).associateBy { it.gridIndex }

private val cabinetChipOptions = listOf(
    1_000L to "1000",
    5_000L to "5000",
    10_000L to "10000",
    30_000L to "30000",
    50_000L to "50000",
    100_000L to "100000",
    500_000L to "500K",
    1_000_000L to "1M",
    5_000_000L to "5M",
)

private val outerRingOrder = listOf(0, 1, 2, 5, 8, 7, 6, 3)

private const val CENTER_JACKPOT_INDEX = 4

private fun pickWeightedOuterFruit(): FruitOption {
    val all = fruitOptionsByGridIndex.values.toList()
    val total = all.sumOf { it.weight }
    var roll = Random.nextInt(total)
    all.forEach { opt ->
        roll -= opt.weight
        if (roll < 0) return opt
    }
    return all.first()
}

private fun pickComboFruits(count: Int): List<FruitOption> {
    val pool = fruitOptionsByGridIndex.values.toMutableList()
    val picked = mutableListOf<FruitOption>()
    repeat(count.coerceAtMost(pool.size)) {
        val total = pool.sumOf { it.weight }
        var roll = Random.nextInt(total)
        val winner = pool.firstOrNull { opt ->
            roll -= opt.weight
            roll < 0
        } ?: pool.first()
        picked.add(winner)
        pool.remove(winner)
    }
    return picked
}

@Composable
fun FruitPartyScreen(
    state: StarPartyUiState,
    onClose: () -> Unit,
    onSpendCoins: (Long) -> Boolean,
    onAwardCoins: (Long, String) -> Unit,
    onAddFreeCoins: (Long, String) -> Unit,
    onContributeJackpot: (Long) -> Unit,
    onAdminFundJackpot: () -> Unit,
    onAwardJackpot: (Boolean) -> Long,
    onAdvanceBonusRound: () -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onClose() }
    var selectedChip by remember { mutableLongStateOf(10_000L) }
    var bets by remember { mutableStateOf<Map<String, Long>>(emptyMap()) }
    var secondsLeft by remember { mutableIntStateOf(GAME_ROUND_SECONDS) }
    var isSpinning by remember { mutableStateOf(false) }
    var highlightGridIndex by remember { mutableIntStateOf(outerRingOrder.first()) }
    var winningGridIndices by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var jackpotFlashing by remember { mutableStateOf(false) }
    var lastResultTitle by remember { mutableStateOf("") }
    var lastPayout by remember { mutableLongStateOf(0L) }
    var showResult by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf(listOf("🍌", "🍇", "🍑", "🥝", "🍋", "🍇", "🍉")) }
    var roundNumber by remember { mutableIntStateOf(1808) }
    var showRules by remember { mutableStateOf(false) }

    val activeBonusMult = state.fruitActiveBonusMult
    val roundsUntilBonus = state.fruitRoundsUntilBonus
    val jackpotPool = state.fruitJackpotPool
    val currentBonusMult by rememberUpdatedState(state.fruitActiveBonusMult)
    val currentAwardJackpot by rememberUpdatedState(onAwardJackpot)
    val currentAwardCoins by rememberUpdatedState(onAwardCoins)
    val currentAdvanceBonus by rememberUpdatedState(onAdvanceBonusRound)

    suspend fun runSpin() {
        if (isSpinning) return
        isSpinning = true
        showResult = false
        winningGridIndices = emptySet()
        jackpotFlashing = false

        val roundBonusMult = currentBonusMult
        val totalBetPlaced = bets.values.sum()
        val rollType = Random.nextInt(100)
        val isJackpotHit = rollType < 6
        val comboChance = if (roundBonusMult > 1) 42 else 22
        val isComboHit = !isJackpotHit && rollType < (6 + comboChance)

        val targetFruit = pickWeightedOuterFruit()
        val targetRingPos = outerRingOrder.indexOf(targetFruit.gridIndex).coerceAtLeast(0)
        val startRingPos = outerRingOrder.indexOf(highlightGridIndex).coerceAtLeast(0)
        val steps = outerRingOrder.size * 2 + ((targetRingPos - startRingPos + outerRingOrder.size) % outerRingOrder.size)
        var ringPos = startRingPos
        for (step in 1..steps) {
            ringPos = (ringPos + 1) % outerRingOrder.size
            highlightGridIndex = outerRingOrder[ringPos]
            delay(
                when {
                    steps - step < 3 -> 210L
                    steps - step < 6 -> 125L
                    else -> 65L
                }
            )
        }

        when {
            isJackpotHit -> {
                highlightGridIndex = CENTER_JACKPOT_INDEX
                jackpotFlashing = true
                winningGridIndices = setOf(CENTER_JACKPOT_INDEX)
                val awarded = currentAwardJackpot(totalBetPlaced > 0L)
                lastResultTitle = if (totalBetPlaced > 0L) "👑 JACKPOT HIT!" else "👑 JACKPOT (No bet)"
                lastPayout = awarded
                history = (listOf("🏆") + history).take(7)
            }
            isComboHit -> {
                val comboCount = if (Random.nextBoolean()) 3 else 4
                val comboWinners = pickComboFruits(comboCount)
                winningGridIndices = comboWinners.map { it.gridIndex }.toSet()
                val payout = comboWinners.sumOf { opt ->
                    (bets[opt.id] ?: 0L) * opt.multiplier * roundBonusMult
                }
                if (payout > 0L) {
                    val label = if (roundBonusMult > 1) "Combo ×$comboCount (${roundBonusMult}X)" else "Combo ×$comboCount"
                    currentAwardCoins(payout, "FruitParty2 $label")
                }
                val bonusSuffix = if (roundBonusMult > 1) " • ${roundBonusMult}X" else ""
                val emojis = comboWinners.joinToString("") { it.emoji }
                lastResultTitle = "⚡ COMBO ×$comboCount $emojis$bonusSuffix"
                lastPayout = payout
                history = (listOf(comboWinners.first().emoji) + history).take(7)
            }
            else -> {
                winningGridIndices = setOf(targetFruit.gridIndex)
                val betAmt = bets[targetFruit.id] ?: 0L
                val payout = betAmt * targetFruit.multiplier * roundBonusMult
                if (payout > 0L) {
                    val label = if (roundBonusMult > 1) "${targetFruit.name} ${roundBonusMult}X" else targetFruit.name
                    currentAwardCoins(payout, "FruitParty2 $label")
                }
                val effMult = targetFruit.multiplier * roundBonusMult
                val bonusTag = if (roundBonusMult > 1) " (${roundBonusMult}X BONUS)" else ""
                lastResultTitle = "${targetFruit.emoji} ${targetFruit.name} (${effMult}x)$bonusTag"
                lastPayout = payout
                history = (listOf(targetFruit.emoji) + history).take(7)
            }
        }

        showResult = true
        bets = emptyMap()
        roundNumber += 1
        currentAdvanceBonus()
        isSpinning = false
        secondsLeft = GAME_ROUND_SECONDS
        delay(2400L)
        showResult = false
        jackpotFlashing = false
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            if (!isSpinning) {
                if (secondsLeft > 1) secondsLeft -= 1 else runSpin()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF281242), Color(0xFF42216B), Color(0xFF251245)))),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top Purple Arcade Header (Power/Sound | JACKPOT Marquee | Lightbulb/Trophy)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(onClick = onClose, modifier = Modifier.testTag("fruit_party_close")) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF2A5B8F))
                                .border(1.5.dp, Color(0xFF81D4FA), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "Close", tint = Color(0xFFE1F5FE), modifier = Modifier.size(20.dp))
                        }
                    }
                    IconButton(onClick = onToggleSound) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF2A5B8F))
                                .border(1.5.dp, Color(0xFF81D4FA), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (state.user.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                contentDescription = "Sound",
                                tint = Color(0xFFE1F5FE),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                // Center Glossy Golden JACKPOT Banner + Live Counter + 3 Mini Bonus Reels
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "round:$roundNumber",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "JACKPOT",
                        color = StarGoldBright,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp,
                    )
                    // Dark crimson digital pool box matching screenshot
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF3E0B3D))
                            .border(2.5.dp, StarGoldBright, RoundedCornerShape(8.dp))
                            .then(
                                if (state.isAdmin && !isSpinning) Modifier.clickable { onAdminFundJackpot() }
                                else Modifier
                            )
                            .padding(horizontal = 16.dp, vertical = 3.dp)
                            .testTag("fruit_center_jackpot"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "%,d".format(jackpotPool),
                            color = Color(0xFFFFEA00),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    // 3 Mini Reels (x2 | +1 | x3) matching screenshot
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFFE0E0E0), Color(0xFF9E9E9E))))
                            .border(2.dp, StarGoldBright, RoundedCornerShape(8.dp))
                            .padding(horizontal = 4.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MiniSlotReelBadge("x2", active = activeBonusMult == 2, color = Color(0xFF7B1FA2))
                        MiniSlotReelBadge("+1", active = roundsUntilBonus <= 1, color = Color(0xFF1565C0))
                        MiniSlotReelBadge("x3", active = activeBonusMult == 3, color = Color(0xFFC62828))
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = { showRules = true }) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF2A5B8F))
                                .border(1.5.dp, Color(0xFF81D4FA), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = "Rules", tint = Color(0xFFFFF59D), modifier = Modifier.size(20.dp))
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🏆", fontSize = 20.sp)
                        Surface(color = Color(0xFFB71C1C), shape = RoundedCornerShape(4.dp)) {
                            Text(
                                text = if (activeBonusMult > 1) "${activeBonusMult}X" else "${roundsUntilBonus}R",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Main Purple Arcade Slot Machine Cabinet Frame
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF7E68C4), Color(0xFF5A45A3), Color(0xFF473387))))
                    .border(2.5.dp, Color(0xFFB39DDB), RoundedCornerShape(22.dp))
                    .padding(horizontal = 10.dp, vertical = 10.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Inner dark indigo recessed grid housing
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF241A4E))
                            .border(2.dp, Color(0xFF9575CD), RoundedCornerShape(16.dp))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            for (row in 0 until 3) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    for (col in 0 until 3) {
                                        val index = row * 3 + col
                                        if (index == CENTER_JACKPOT_INDEX) {
                                            // Center Digital LED Countdown Square matching Screenshot 1!
                                            val isLit = jackpotFlashing || highlightGridIndex == CENTER_JACKPOT_INDEX
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(
                                                        Brush.radialGradient(
                                                            if (isLit) listOf(Color(0xFFFFCA28), Color(0xFFD50000))
                                                            else listOf(Color(0xFF7A0C2E), Color(0xFF3A0618)),
                                                        ),
                                                    )
                                                    .border(
                                                        width = 3.dp,
                                                        color = if (isLit) StarGoldBright else Color(0xFFFF4081),
                                                        shape = RoundedCornerShape(14.dp),
                                                    )
                                                    .then(
                                                        if (state.isAdmin && !isSpinning) Modifier.clickable { onAdminFundJackpot() }
                                                        else Modifier
                                                    ),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(
                                                        text = if (isSpinning) "--" else "%02d".format(secondsLeft),
                                                        color = Color(0xFFFFEA00),
                                                        fontSize = 36.sp,
                                                        fontWeight = FontWeight.Black,
                                                        fontFamily = FontFamily.Monospace,
                                                    )
                                                    if (state.isAdmin) {
                                                        Text(
                                                            text = "+50K",
                                                            color = StarMint,
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                        )
                                                    }
                                                }
                                            }
                                        } else {
                                            val item = fruitOptionsByGridIndex.getValue(index)
                                            val isLit = if (winningGridIndices.isNotEmpty() && !isSpinning) {
                                                winningGridIndices.contains(index)
                                            } else {
                                                highlightGridIndex == index
                                            }
                                            val placed = bets[item.id] ?: 0L
                                            val displayMult = item.multiplier * activeBonusMult
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(
                                                        if (isLit) {
                                                            Brush.verticalGradient(listOf(Color(0xFF29B6F6), Color(0xFF1A237E)))
                                                        } else {
                                                            Brush.verticalGradient(listOf(Color(0xFF2A3264), Color(0xFF1C1640)))
                                                        },
                                                    )
                                                    .border(
                                                        width = if (isLit) 3.dp else 1.5.dp,
                                                        color = if (isLit) Color(0xFF81D4FA) else Color(0xFF5C6BC0).copy(alpha = 0.65f),
                                                        shape = RoundedCornerShape(14.dp),
                                                    )
                                                    .clickable(enabled = !isSpinning) {
                                                        if (onSpendCoins(selectedChip)) {
                                                            bets = bets + (item.id to (placed + selectedChip))
                                                            onContributeJackpot(selectedChip)
                                                        }
                                                    }
                                                    .testTag("fruit_cell_${item.id}"),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center,
                                                ) {
                                                    Text(item.emoji, fontSize = 32.sp)
                                                    Text(
                                                        text = "$displayMult times",
                                                        color = if (isLit || activeBonusMult > 1) Color(0xFFFFF59D) else Color(0xFFE0E0F5),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                    )
                                                }
                                                if (placed > 0L) {
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.CenterEnd)
                                                            .padding(end = 4.dp)
                                                            .clip(CircleShape)
                                                            .background(Color(0xFF00ACC1))
                                                            .border(1.dp, Color.White, CircleShape)
                                                            .padding(horizontal = 5.dp, vertical = 2.dp),
                                                    ) {
                                                        Text(
                                                            text = formatShortChip(placed),
                                                            color = Color.White,
                                                            fontSize = 8.sp,
                                                            fontWeight = FontWeight.Black,
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        ArcadeResultBanner(visible = showResult, title = lastResultTitle, payout = lastPayout)
                    }

                    // Result Strip directly inside cabinet matching Screenshot 1
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF392B72))
                            .border(1.dp, Color(0xFF7986CB), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("result", color = Color(0xFFD1C4E9), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        history.forEachIndexed { idx, emoji ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(emoji, fontSize = 18.sp)
                                if (idx == 0) {
                                    Text(
                                        text = "NEW",
                                        color = Color(0xFFFFEA00),
                                        fontSize = 6.sp,
                                        fontWeight = FontWeight.Black,
                                    )
                                }
                            }
                        }
                    }

                    // Scrollable 3D Arcade Chip Buttons (1K..5M) matching Screenshot 1
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        cabinetChipOptions.forEach { (value, label) ->
                            val isSelected = selectedChip == value
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (isSelected) Color(0xFFD84315) else Color(0xFF3949AB),
                                    )
                                    .border(
                                        width = if (isSelected) 2.2.dp else 1.5.dp,
                                        color = if (isSelected) StarGoldBright else Color(0xFFB39DDB),
                                        shape = RoundedCornerShape(50),
                                    )
                                    .clickable { selectedChip = value }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                                    .testTag("fruit_chip_$label"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "🪙 $label",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Bottom Lavender Console Bar (mine | Today Win | Auto) matching Screenshot 1
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF6B59A8))
                        .border(1.2.dp, Color(0xFFD1C4E9), RoundedCornerShape(50))
                        .clickable(enabled = state.isAdmin) { onAddFreeCoins(1_000_000L, "Admin Refill") }
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("mine", color = Color(0xFFE1BEE7), fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "🪙 ${formatShortChip(state.user.coins)}${if (state.isAdmin) " +" else ""}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF6B59A8))
                        .border(1.2.dp, Color(0xFFD1C4E9), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Today Win", color = Color(0xFFE1BEE7), fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "🪙 ${formatShortChip(state.user.todayAcquisition)}",
                            color = StarGoldBright,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .height(44.dp)
                        .widthIn(min = 82.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF8C7AC8))
                        .border(1.5.dp, Color(0xFFE1BEE7), RoundedCornerShape(50)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Auto", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }

    if (showRules) {
        ArcadeRulesDialog(
            title = "FruitParty2 Rules",
            body = "1. Select a chip (1K–5M) and tap any of the 8 fruits around the arcade cabinet.\n" +
                "2. Center LED timer counts down 20 seconds and spins automatically!\n" +
                "3. Live JACKPOT pool grows by 10% of every bet. When Jackpot hits, players with an active bet win the pool!\n" +
                "4. Mini reels activate 2X / 3X bonus rounds and surprise 3–4 fruit Combo hits.",
            onDismiss = { showRules = false },
        )
    }
}

@Composable
private fun MiniSlotReelBadge(label: String, active: Boolean, color: Color) {
    Box(
        modifier = Modifier
            .size(width = 40.dp, height = 28.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (active) color else Color(0xFFF5F5F5))
            .border(1.5.dp, if (active) StarGoldBright else color, RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (active) StarGoldBright else color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
        )
    }
}

private data class CardFace(val rank: Int, val label: String, val suit: String, val isRed: Boolean)

private fun drawRandomCard(): CardFace {
    val rank = Random.nextInt(1, 14)
    val label = when (rank) {
        1 -> "A"
        11 -> "J"
        12 -> "Q"
        13 -> "K"
        else -> rank.toString()
    }
    val suits = listOf("♠" to false, "♥" to true, "♦" to true, "♣" to false)
    val (suit, isRed) = suits.random()
    return CardFace(rank, label, suit, isRed)
}

@Composable
fun DragonTigerScreen(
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
    var dragonBet by remember { mutableLongStateOf(0L) }
    var tieBet by remember { mutableLongStateOf(0L) }
    var tigerBet by remember { mutableLongStateOf(0L) }
    var secondsLeft by remember { mutableIntStateOf(GAME_ROUND_SECONDS) }
    var isDealing by remember { mutableStateOf(false) }
    var dragonCard by remember { mutableStateOf<CardFace?>(null) }
    var tigerCard by remember { mutableStateOf<CardFace?>(null) }
    var resultTitle by remember { mutableStateOf("") }
    var lastPayout by remember { mutableLongStateOf(0L) }
    var showResult by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf(listOf("D", "T", "D", "D", "TIE", "T")) }
    var showRules by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val (dragonLogo, tigerLogo) = remember(context) {
        val full = BitmapFactory.decodeResource(context.resources, R.drawable.img_dragon_tiger)
        if (full == null) {
            null to null
        } else {
            val w = full.width
            val h = full.height
            val cropTop = (h * 0.11f).toInt().coerceIn(0, h - 1)
            val cropH = (h * 0.78f).toInt().coerceIn(1, h - cropTop)

            val dLeft = (w * 0.06f).toInt().coerceIn(0, w - 1)
            val dWidth = (w * 0.43f).toInt().coerceIn(1, w - dLeft)
            val dragonBmp = Bitmap.createBitmap(full, dLeft, cropTop, dWidth, cropH).asImageBitmap()

            val tLeft = (w * 0.52f).toInt().coerceIn(0, w - 1)
            val tWidth = (w * 0.42f).toInt().coerceIn(1, w - tLeft)
            val tigerBmp = Bitmap.createBitmap(full, tLeft, cropTop, tWidth, cropH).asImageBitmap()

            dragonBmp to tigerBmp
        }
    }

    suspend fun dealRound() {
        if (isDealing) return
        isDealing = true
        showResult = false
        dragonCard = null
        tigerCard = null
        delay(350L)
        val d = drawRandomCard()
        dragonCard = d
        delay(450L)
        val t = drawRandomCard()
        tigerCard = t

        val winner = when {
            d.rank > t.rank -> "D"
            t.rank > d.rank -> "T"
            else -> "TIE"
        }
        val payout = when (winner) {
            "D" -> dragonBet * 3
            "T" -> tigerBet * 3
            else -> tieBet * 45
        }
        val winnerLabel = when (winner) {
            "D" -> "🐉 Dragon Wins!"
            "T" -> "🐯 Tiger Wins!"
            else -> "⚡ Tie Wins (x45)!"
        }
        if (payout > 0L) onAwardCoins(payout, "Dragon vs Tiger")
        resultTitle = winnerLabel
        lastPayout = payout
        showResult = true
        history = (listOf(winner) + history).take(8)
        dragonBet = 0L
        tieBet = 0L
        tigerBet = 0L
        isDealing = false
        secondsLeft = GAME_ROUND_SECONDS
        delay(2200L)
        showResult = false
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            if (!isDealing) {
                if (secondsLeft > 1) secondsLeft -= 1 else dealRound()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF280B12), Color(0xFF1A102E), Color(0xFF2B1C08)))),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ArcadeTopBar(
                title = "Dragon vs Tiger",
                accent = StarCoral,
                soundEnabled = state.user.soundEnabled,
                onToggleSound = onToggleSound,
                onShowRules = { showRules = true },
                onClose = onClose,
                closeTag = "dragon_tiger_close",
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BundledImage(
                    resId = R.drawable.img_dragon_tiger,
                    contentDescription = "Dragon vs Tiger emblem",
                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).border(1.5.dp, StarCoral, RoundedCornerShape(10.dp)),
                )
                ArcadeCountdownBadge(secondsLeft = secondsLeft, isResolving = isDealing, accent = StarGoldBright)
            }

            // Card Duel Stage
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DuelPlayingCard(
                            title = "DRAGON",
                            icon = "🐉",
                            card = dragonCard,
                            emblemBitmap = dragonLogo,
                            accent = Color(0xFFFF5252),
                        )
                        Text(
                            text = "VS",
                            color = StarGoldBright,
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                        )
                        DuelPlayingCard(
                            title = "TIGER",
                            icon = "🐯",
                            card = tigerCard,
                            emblemBitmap = tigerLogo,
                            accent = Color(0xFFFFB300),
                        )
                    }

                    // 3 Betting Zones
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DuelBetZone(
                            label = "DRAGON",
                            mult = "x3",
                            amount = dragonBet,
                            color = Color(0xFFC62828),
                            enabled = !isDealing,
                            onClick = { if (onSpendCoins(selectedChip)) dragonBet += selectedChip },
                            modifier = Modifier.weight(1f).testTag("dt_bet_dragon"),
                        )
                        DuelBetZone(
                            label = "TIE",
                            mult = "x45",
                            amount = tieBet,
                            color = Color(0xFF00897B),
                            enabled = !isDealing,
                            onClick = { if (onSpendCoins(selectedChip)) tieBet += selectedChip },
                            modifier = Modifier.weight(0.9f).testTag("dt_bet_tie"),
                        )
                        DuelBetZone(
                            label = "TIGER",
                            mult = "x3",
                            amount = tigerBet,
                            color = Color(0xFFE65100),
                            enabled = !isDealing,
                            onClick = { if (onSpendCoins(selectedChip)) tigerBet += selectedChip },
                            modifier = Modifier.weight(1f).testTag("dt_bet_tiger"),
                        )
                    }
                }
                ArcadeResultBanner(visible = showResult, title = resultTitle, payout = lastPayout)
            }

            ArcadeChipRow(selectedChip = selectedChip, onSelectChip = { selectedChip = it }, testPrefix = "dt")
            ArcadeBalanceBar(state.user.coins, state.user.todayAcquisition, onAddFreeCoins, isAdmin = state.isAdmin)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xDD17223B))
                    .border(1.dp, StarCoral.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("History", color = StarGoldBright, style = MaterialTheme.typography.labelLarge)
                history.forEach { tag ->
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(
                                when (tag) {
                                    "D" -> Color(0xFFC62828)
                                    "T" -> Color(0xFFE65100)
                                    else -> Color(0xFF00897B)
                                }
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(if (tag == "TIE") "=" else tag, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showRules) {
        ArcadeRulesDialog(
            title = "Dragon vs Tiger Rules",
            body = "Bet on Dragon (x3), Tie (x45), or Tiger (x3) within the 20-second round. Higher card (A=1 up to K=13) wins!",
            onDismiss = { showRules = false },
        )
    }
}

@Composable
private fun DuelPlayingCard(
    title: String,
    icon: String,
    card: CardFace?,
    emblemBitmap: ImageBitmap?,
    accent: Color,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("$icon $title", color = accent, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold))
        Box(
            modifier = Modifier
                .width(110.dp)
                .height(152.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (card != null) Color(0xFFFFFDF7) else Color(0xFF1F163D))
                .border(2.5.dp, accent, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (card != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = card.label,
                        color = if (card.isRed) Color(0xFFD32F2F) else Color(0xFF1B1F30),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = card.suit,
                        color = if (card.isRed) Color(0xFFD32F2F) else Color(0xFF1B1F30),
                        fontSize = 32.sp,
                    )
                }
            } else if (emblemBitmap != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(5.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.5.dp, StarGoldBright.copy(alpha = 0.8f), RoundedCornerShape(12.dp)),
                ) {
                    Image(
                        bitmap = emblemBitmap,
                        contentDescription = "$title logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Transparent, Color(0xBB100B20)),
                                ),
                            ),
                    )
                    Text(
                        text = title,
                        color = StarGoldBright,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 6.dp),
                    )
                }
            } else {
                Text(icon, fontSize = 46.sp)
            }
        }
    }
}

@Composable
private fun DuelBetZone(
    label: String,
    mult: String,
    amount: Long,
    color: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.85f))
            .border(1.5.dp, StarGoldBright.copy(alpha = 0.85f), RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(label, color = Color.White, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold))
        Text(mult, color = StarGoldBright, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))
        if (amount > 0L) {
            Text(formatShortChip(amount), color = Color.White, style = MaterialTheme.typography.labelSmall)
        }
    }
}

