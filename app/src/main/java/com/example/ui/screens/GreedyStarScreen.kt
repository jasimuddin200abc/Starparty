package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.StarPartySeedData
import com.example.model.GreedyTreasure
import com.example.ui.components.BundledImage
import com.example.ui.components.TreasureIconArt
import com.example.ui.theme.*
import com.example.viewmodel.StarPartyUiState
import com.example.viewmodel.formatCoins
import com.example.viewmodel.formatShortChip
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GreedyStarScreen(
    state: StarPartyUiState,
    onClose: () -> Unit,
    onSelectChip: (Long) -> Unit,
    onPlaceBet: (String) -> Unit,
    onSpinNow: () -> Unit,
    onAddFreeCoins: (Long, String) -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onClose() }

    val game = state.greedyGame
    val treasures = StarPartySeedData.greedyTreasures
    var showRules by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A122E), Color(0xFF10244E), Color(0xFF3E2914))
                )
            ),
    ) {
        // Subtle starry desert night backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stars = listOf(
                0.1f to 0.08f, 0.28f to 0.05f, 0.52f to 0.11f, 0.78f to 0.07f,
                0.88f to 0.19f, 0.14f to 0.28f, 0.92f to 0.36f, 0.08f to 0.52f,
            )
            stars.forEach { (xf, yf) ->
                drawCircle(
                    color = StarGoldBright.copy(alpha = 0.5f),
                    radius = 2.dp.toPx(),
                    center = Offset(xf * size.width, yf * size.height),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Ornate Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(onClick = onToggleSound, modifier = Modifier.testTag("greedy_sound_button")) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF124D4A))
                                .border(1.5.dp, StarGold, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (state.user.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                contentDescription = "Sound",
                                tint = StarGoldBright,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Surface(
                        color = Color(0x99122449),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                            .border(0.8.dp, StarGold.copy(alpha = 0.5f), RoundedCornerShape(50)),
                    ) {
                        Text(
                            text = "Virtual Coins",
                            color = StarGoldBright,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }

                Row {
                    IconButton(onClick = { showRules = true }, modifier = Modifier.testTag("greedy_rules_button")) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF124D4A))
                                .border(1.5.dp, StarGold, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.HelpOutline, contentDescription = "Rules", tint = StarGoldBright, modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("greedy_close_button")) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF124D4A))
                                .border(1.5.dp, StarGold, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close Greedy Star", tint = StarGoldBright, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Title Crest
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF0A494C), Color(0xFF13716F), Color(0xFF0A494C))))
                    .border(2.dp, Brush.horizontalGradient(listOf(StarGoldDeep, StarGoldBright, StarGoldDeep)), RoundedCornerShape(50))
                    .padding(horizontal = 28.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "Greedy Star",
                    color = StarGoldBright,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 24.sp),
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Wheel Arena (8 Treasures arranged around Central Mascot)
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                val diameter = minOf(maxWidth, maxHeight) * 0.94f
                val orbitRadius = diameter * 0.37f
                val nodeSize = (diameter * 0.25f).coerceIn(72.dp, 92.dp)

                // Golden Wheel Spokes behind nodes
                Canvas(modifier = Modifier.size(diameter)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = orbitRadius.toPx()
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(StarCyan.copy(alpha = 0.28f), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = r * 1.15f,
                        ),
                        radius = r * 1.15f,
                        center = Offset(cx, cy),
                    )
                    drawCircle(
                        brush = Brush.sweepGradient(listOf(StarGoldDeep, StarGoldBright, StarGold, StarGoldDeep)),
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = 5.dp.toPx()),
                    )
                    for (i in 0 until 8) {
                        val rad = ((i * 45.0) - 90.0) * PI / 180.0
                        val ex = cx + cos(rad).toFloat() * r
                        val ey = cy + sin(rad).toFloat() * r
                        drawLine(
                            color = StarGold.copy(alpha = 0.72f),
                            start = Offset(cx, cy),
                            end = Offset(ex, ey),
                            strokeWidth = 3.dp.toPx(),
                        )
                    }
                }

                // 8 Interactive Treasure Nodes
                treasures.forEachIndexed { index, treasure ->
                    val angleRad = ((index * 45.0) - 90.0) * PI / 180.0
                    val xOff = orbitRadius * cos(angleRad).toFloat()
                    val yOff = orbitRadius * sin(angleRad).toFloat()
                    val betAmount = game.betsByTreasureId[treasure.id] ?: 0L
                    val isHighlighted = game.highlightIndex == index

                    TreasureWheelNode(
                        treasure = treasure,
                        betAmount = betAmount,
                        isHighlighted = isHighlighted,
                        isSpinning = game.isSpinning,
                        size = nodeSize,
                        onClick = { onPlaceBet(treasure.id) },
                        modifier = Modifier.offset(x = xOff, y = yOff),
                    )
                }

                // Center Mascot & Countdown Timer (auto-spins when countdown hits 0)
                Column(
                    modifier = Modifier
                        .size(diameter * 0.42f)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(Color(0xFF165272), Color(0xFF0C1E42)))
                        )
                        .border(3.dp, StarGoldBright, CircleShape)
                        .testTag("greedy_spin_center"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    BundledImage(
                        resId = R.drawable.img_greedy_mascot,
                        contentDescription = "Greedy Star mascot",
                        modifier = Modifier
                            .size(diameter * 0.24f)
                            .clip(CircleShape),
                    )
                    Text(
                        text = if (game.isSpinning) "SPIN!" else "${game.secondsLeft}S",
                        color = StarGoldBright,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    )
                    if (!game.isSpinning) {
                        Text(
                            text = "Auto Spin",
                            color = StarCyan,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }

                // Win Celebration Toast inside wheel
                this@Column.AnimatedVisibility(
                    visible = game.showWinBanner,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    val winItem = treasures.firstOrNull { it.id == game.lastWinningId }
                    Surface(
                        color = Color(0xEE1A1033),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.border(2.dp, StarGoldBright, RoundedCornerShape(20.dp)),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = winItem?.name ?: "Round Over",
                                color = StarGoldBright,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = if (game.lastWinAmount > 0L) "+${formatCoins(game.lastWinAmount)} Coins!" else "Try next round!",
                                color = if (game.lastWinAmount > 0L) StarCyan else Color.White,
                                style = MaterialTheme.typography.headlineMedium,
                            )
                        }
                    }
                }
            }

            // Instruction Pill
            Surface(
                color = Color(0xCC0D4648),
                shape = RoundedCornerShape(50),
                modifier = Modifier.border(1.dp, StarGold.copy(alpha = 0.7f), RoundedCornerShape(50)),
            ) {
                Text(
                    text = "Select chip → Tap treasure to place",
                    color = StarGoldBright,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Chip Selector Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val chipColors = listOf(StarMint, StarSapphire, Color(0xFFE040FB), Color(0xFF3D5AFE), StarGold)
                StarPartySeedData.greedyChips.forEachIndexed { idx, amount ->
                    val selected = game.selectedChip == amount
                    val color = chipColors[idx]
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(if (selected) 56.dp else 48.dp)
                            .clip(CircleShape)
                            .background(if (selected) color else Color(0xFF1A223D))
                            .border(
                                width = if (selected) 3.dp else 2.dp,
                                color = if (selected) Color.White else color,
                                shape = CircleShape,
                            )
                            .clickable { onSelectChip(amount) }
                            .testTag("greedy_chip_${formatShortChip(amount)}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = formatShortChip(amount),
                            color = if (selected && color == StarGold) Color(0xFF2B1900) else Color.White,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Balance & Today's Acquisition Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    color = Color(0xDD0B393E),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, StarGold.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = if (state.isAdmin) 8.dp else 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text("Remaining coins", color = StageTextSecondary, style = MaterialTheme.typography.labelSmall)
                            Text(
                                text = formatCoins(state.user.coins),
                                color = StarGoldBright,
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        if (state.isAdmin) {
                            IconButton(
                                onClick = { onAddFreeCoins(50_000L, "Admin Refill") },
                                modifier = Modifier.testTag("greedy_refill_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddCircle,
                                    contentDescription = "Admin add coins",
                                    tint = StarGold,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                    }
                }

                Surface(
                    color = Color(0xDD0B393E),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(0.85f)
                        .border(1.dp, StarGold.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("Today's Acquisition", color = StageTextSecondary, style = MaterialTheme.typography.labelSmall)
                        Text(
                            text = formatCoins(state.user.todayAcquisition),
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // History Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xDD17223B))
                    .border(1.dp, StarGold.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("History", color = StarGoldBright, style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    game.historyIds.take(6).forEachIndexed { idx, id ->
                        val t = treasures.firstOrNull { it.id == id } ?: return@forEachIndexed
                        Box {
                            TreasureIconArt(iconKey = t.iconKey, accent = t.accent, size = 34.dp)
                            if (idx == 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(StarCoral)
                                        .padding(horizontal = 3.dp),
                                ) {
                                    Text("NEW", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRules) {
        AlertDialog(
            onDismissRequest = { showRules = false },
            containerColor = Color(0xFF171033),
            titleContentColor = StarGoldBright,
            textContentColor = Color.White,
            title = { Text("Greedy Star Rules") },
            text = {
                Text(
                    "1. Select a virtual coin chip (10K–5M).\n" +
                        "2. Tap any of the 8 treasures to place your virtual chips.\n" +
                        "3. When the 20-second countdown ends, the golden light spins automatically and lands on one winning treasure.\n" +
                        "4. Matching chips multiply by x2 up to x45!\n\n" +
                        "Note: All coins are free in-app virtual currency for entertainment only."
                )
            },
            confirmButton = {
                TextButton(onClick = { showRules = false }) {
                    Text("Got it", color = StarMint)
                }
            },
        )
    }
}

@Composable
private fun TreasureWheelNode(
    treasure: GreedyTreasure,
    betAmount: Long,
    isHighlighted: Boolean,
    isSpinning: Boolean,
    size: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(
                        if (isHighlighted) StarGoldBright.copy(alpha = 0.55f) else treasure.accent.copy(alpha = 0.25f),
                        treasure.bgTint,
                    )
                )
            )
            .border(
                width = if (isHighlighted) 3.dp else 1.5.dp,
                color = if (isHighlighted) StarGoldBright else StarGold.copy(alpha = 0.6f),
                shape = CircleShape,
            )
            .clickable(enabled = !isSpinning, onClick = onClick)
            .testTag("greedy_node_${treasure.id}"),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            TreasureIconArt(iconKey = treasure.iconKey, accent = treasure.accent, size = size * 0.48f)
            Text(
                text = "x${treasure.multiplier}",
                color = StarGoldBright,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            )
        }
        if (betAmount > 0L) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xDD6A1B9A))
                    .border(1.dp, StarGoldBright, RoundedCornerShape(50))
                    .padding(horizontal = 5.dp, vertical = 1.dp),
            ) {
                Text(
                    text = formatShortChip(betAmount),
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
