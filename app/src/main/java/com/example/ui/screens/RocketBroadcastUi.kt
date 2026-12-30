package com.example.ui.screens

import androidx.compose.animation.core.*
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.StarPartySeedData
import com.example.model.GlobalRocketLaunch
import com.example.ui.components.BundledImage
import com.example.ui.theme.*
import com.example.viewmodel.formatShortChip
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Top live-streaming Rocket Broadcast banner displayed across ALL screens & boards whenever
 * any user's board launches a rocket. Tapping it jumps directly to that board and awards a
 * random visitor drop (up to 100K coins, free gift, or free frame).
 */
@Composable
fun GlobalRocketBroadcastBanner(
    launch: GlobalRocketLaunch,
    onTapJoin: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pulse by rememberInfiniteTransition(label = "global_rocket_pulse").animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "pulse",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(50))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xF05B0C2E), Color(0xF08E24AA), Color(0xF0D84315)),
                ),
            )
            .border(1.8.dp, StarGoldBright.copy(alpha = pulse), RoundedCornerShape(50))
            .clickable(onClick = onTapJoin)
            .padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
            .testTag("global_rocket_banner"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        BundledImage(
            resId = R.drawable.img_rocket_crest,
            contentDescription = "Rocket broadcast",
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .border(1.5.dp, StarGoldBright, CircleShape),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "🚀 ${launch.hostName}'s Lv.${launch.rocketLevel} Rocket Launched!",
                color = StarGoldBright,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Tap to visit • Win Free Gift/Coins + ${formatShortChip(launch.xpReward)} XP!",
                color = Color.White,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Surface(
            color = StarGoldBright,
            shape = RoundedCornerShape(50),
        ) {
            Text(
                text = "JOIN",
                color = Color(0xFF3E1C00),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 10.sp),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }
        IconButton(onClick = onDismiss) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Dismiss rocket banner",
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * Full-screen blazing rocket launch & golden explosion burst animation played inside the room
 * whenever a rocket reaches its target and blasts off.
 */
@Composable
fun RocketBurstAnimationOverlay(
    launchedLevel: Int,
    nextLevel: Int,
    modifier: Modifier = Modifier,
) {
    val launchedTier = StarPartySeedData.rocketTiers.firstOrNull { it.level == launchedLevel }
        ?: StarPartySeedData.rocketTiers.first()
    val nextTier = StarPartySeedData.rocketTiers.firstOrNull { it.level == nextLevel }
        ?: StarPartySeedData.rocketTiers.first()

    val timeline = remember(launchedLevel) { Animatable(0f) }
    LaunchedEffect(launchedLevel) {
        timeline.snapTo(0f)
        timeline.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 3600, easing = LinearEasing),
        )
    }

    val p = timeline.value
    val flightPhase = (p / 0.42f).coerceIn(0f, 1f)
    val burstPhase = ((p - 0.40f) / 0.60f).coerceIn(0f, 1f)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        // Dramatic rocket flight + exhaust + fireworks burst on full-screen Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.34f

            if (p < 0.46f) {
                // Phase 1: Blazing rocket shooting upward from bottom to sky
                val rocketY = size.height * 0.92f - (size.height * 0.58f) * FastOutSlowInEasing.transform(flightPhase)
                val wobble = sin(flightPhase * 18f) * 6.dp.toPx() * (1f - flightPhase)
                val rx = cx + wobble

                // Smoke/gold exhaust trail
                drawLine(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xAAFFAB40), Color(0xEEFFEA00)),
                        startY = rocketY + 120.dp.toPx(),
                        endY = rocketY + 12.dp.toPx(),
                    ),
                    start = Offset(rx, (rocketY + 135.dp.toPx()).coerceAtMost(size.height)),
                    end = Offset(rx, rocketY + 16.dp.toPx()),
                    strokeWidth = 18.dp.toPx(),
                )

                // Exhaust flame cone
                val flame = Path().apply {
                    moveTo(rx - 14.dp.toPx(), rocketY + 26.dp.toPx())
                    lineTo(rx, rocketY + 76.dp.toPx() + (sin(flightPhase * 40f) * 10.dp.toPx()))
                    lineTo(rx + 14.dp.toPx(), rocketY + 26.dp.toPx())
                    close()
                }
                drawPath(
                    flame,
                    brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFFFEA00), Color(0xFFFF3D00))),
                )

                // Rocket body
                val body = Path().apply {
                    moveTo(rx, rocketY - 40.dp.toPx())
                    cubicTo(rx + 20.dp.toPx(), rocketY - 12.dp.toPx(), rx + 20.dp.toPx(), rocketY + 18.dp.toPx(), rx + 14.dp.toPx(), rocketY + 28.dp.toPx())
                    lineTo(rx - 14.dp.toPx(), rocketY + 28.dp.toPx())
                    cubicTo(rx - 20.dp.toPx(), rocketY + 18.dp.toPx(), rx - 20.dp.toPx(), rocketY - 12.dp.toPx(), rx, rocketY - 40.dp.toPx())
                    close()
                }
                drawPath(body, brush = Brush.verticalGradient(listOf(Color(0xFFFFF59D), launchedTier.bodyColor, launchedTier.finColor)))
                drawPath(body, color = StarGoldBright, style = Stroke(width = 2.dp.toPx()))
                drawCircle(color = launchedTier.gemColor, radius = 7.dp.toPx(), center = Offset(rx, rocketY))
            }

            if (burstPhase > 0f) {
                // Phase 2: Giant golden burst explosion + shockwaves + 36 confetti/spark particles
                val burstAlpha = (1f - burstPhase * 0.85f).coerceIn(0f, 1f)
                val maxR = size.minDimension * 0.56f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            Color(0xFFFFF59D).copy(alpha = burstAlpha * 0.9f),
                            launchedTier.accent.copy(alpha = burstAlpha * 0.5f),
                            Color.Transparent,
                        ),
                        center = Offset(cx, cy),
                        radius = (maxR * burstPhase).coerceAtLeast(10f),
                    ),
                    radius = (maxR * burstPhase).coerceAtLeast(10f),
                    center = Offset(cx, cy),
                )
                drawCircle(
                    color = StarGoldBright.copy(alpha = burstAlpha),
                    radius = (maxR * 0.82f * burstPhase).coerceAtLeast(8f),
                    center = Offset(cx, cy),
                    style = Stroke(width = (8.dp.toPx() * (1f - burstPhase)).coerceAtLeast(1.5f)),
                )
                drawCircle(
                    color = Color.White.copy(alpha = burstAlpha * 0.7f),
                    radius = (maxR * 0.55f * burstPhase).coerceAtLeast(6f),
                    center = Offset(cx, cy),
                    style = Stroke(width = 3.dp.toPx()),
                )

                val colors = listOf(StarGoldBright, StarMint, Color(0xFFFF4081), Color(0xFF40C4FF), Color(0xFFE040FB), Color.White)
                for (i in 0 until 36) {
                    val angle = (i * 10.0) * PI / 180.0
                    val speedFactor = 0.45f + (i % 4) * 0.2f
                    val dist = maxR * burstPhase * speedFactor
                    val px = cx + (dist * cos(angle)).toFloat()
                    val py = cy + (dist * sin(angle)).toFloat() + (burstPhase * burstPhase * 55.dp.toPx())
                    val dotR = (7.dp.toPx() * (1f - burstPhase * 0.65f)).coerceAtLeast(2f)
                    drawCircle(
                        color = colors[i % colors.size].copy(alpha = burstAlpha),
                        radius = dotR,
                        center = Offset(px, py),
                    )
                }
            }
        }

        // Celebratory title card appears as the rocket explodes
        if (burstPhase > 0.12f) {
            Surface(
                color = Color(0xEE101C48),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .border(2.5.dp, StarGoldBright, RoundedCornerShape(24.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    BundledImage(
                        resId = R.drawable.img_rocket_crest,
                        contentDescription = "Rocket burst",
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .border(2.dp, StarGoldBright, CircleShape),
                    )
                    Text(
                        text = "💥 ROCKET LV.${launchedTier.level} BURST!",
                        color = StarGoldBright,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "⚡ ${formatShortChip(launchedTier.xpReward)} XP Drop — Top 3 Catchers!",
                        color = Color(0xFF00E676),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Next Rocket: Lv.${nextTier.level} (${formatShortChip(nextTier.targetCoins)})",
                        color = StarCyan,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}

/**
 * Interactive floating Rocket XP Drop Card inside the launching room where ONLY 3 players
 * (Top 1, Top 2, Top 3) can claim the Rocket XP + tiered prizes!
 */
@Composable
fun RocketXpDropCard(
    launch: GlobalRocketLaunch,
    currentUserId: String,
    onClaim: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val alreadyClaimed = launch.catchers.any { it.uid == currentUserId }
    val slotsLeft = (3 - launch.catchers.size).coerceAtLeast(0)
    val isFull = slotsLeft == 0
    val tier = StarPartySeedData.rocketTiers.firstOrNull { it.level == launch.rocketLevel }
        ?: StarPartySeedData.rocketTiers.first()

    Surface(
        color = Color(0xF50E173B),
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .border(2.dp, StarGoldBright, RoundedCornerShape(22.dp))
            .testTag("rocket_xp_drop_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("🚀", fontSize = 24.sp)
                    Column {
                        Text(
                            text = "Lv.${launch.rocketLevel} Rocket XP Drop",
                            color = StarGoldBright,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        )
                        Text(
                            text = "⚡ ${formatShortChip(launch.xpReward)} XP • $slotsLeft/3 slots left",
                            color = Color(0xFF00E676),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close XP drop", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }

            // Top 3 slots breakdown
            val slotSpecs = listOf(
                Triple(1, "🥇 TOP 1", "1M Gift + ${tier.topFrame.label} + ${formatShortChip(launch.xpReward)} XP + 500K + Entry"),
                Triple(2, "🥈 TOP 2", "${formatShortChip(launch.xpReward)} XP + 500K Coins"),
                Triple(3, "🥉 TOP 3", "${formatShortChip(launch.xpReward)} XP Only"),
            )
            slotSpecs.forEach { (rank, medal, desc) ->
                val winner = launch.catchers.firstOrNull { it.rank == rank }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (winner != null) Color(0xFF1D3A4F) else Color(0xFF16244D))
                        .border(1.dp, if (rank == 1) StarGoldBright.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(medal, color = StarGoldBright, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold))
                        Text(desc, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text(
                        text = winner?.name ?: "Open",
                        color = if (winner != null) StarMint else StarCyan,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                }
            }

            Button(
                onClick = onClaim,
                enabled = !alreadyClaimed && !isFull,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StarGoldBright,
                    disabledContainerColor = Color(0xFF2B3556),
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("claim_rocket_xp_button"),
            ) {
                Text(
                    text = when {
                        alreadyClaimed -> "✓ XP Reward Claimed"
                        isFull -> "All 3 Slots Claimed"
                        else -> "⚡ Catch ${formatShortChip(launch.xpReward)} XP (${slotsLeft}/3 left)"
                    },
                    color = if (!alreadyClaimed && !isFull) Color(0xFF2D1600) else Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                )
            }
        }
    }
}
