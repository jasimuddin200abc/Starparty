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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.StarPartySeedData
import com.example.model.RocketTier
import com.example.model.RoomRocketState
import com.example.ui.components.BundledImage
import com.example.ui.theme.*
import com.example.viewmodel.formatShortChip

/**
 * Floating Rocket logo button placed on the right side above the 4-dot toolbar button in LiveRoomScreen.
 */
@Composable
fun RoomRocketButton(
    rocket: RoomRocketState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeTier = StarPartySeedData.rocketTiers.firstOrNull { it.level == rocket.activeLevel }
        ?: StarPartySeedData.rocketTiers.first()
    val progress = (rocket.currentCoins.toFloat() / activeTier.targetCoins.toFloat()).coerceIn(0f, 1f)

    val pulseTransition = rememberInfiniteTransition(label = "rocket_pulse")
    val glowAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "glow_alpha",
    )

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag("room_rocket_button"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(56.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 3.dp.toPx()
                val inset = strokeWidth / 2f
                drawCircle(
                    color = Color(0xFF141838),
                    radius = size.minDimension / 2f - strokeWidth,
                )
                drawArc(
                    color = activeTier.accent.copy(alpha = 0.25f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - strokeWidth, size.height - strokeWidth),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(StarGoldBright, activeTier.accent, StarGoldBright)),
                    startAngle = -90f,
                    sweepAngle = 360f * progress.coerceAtLeast(0.06f),
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - strokeWidth, size.height - strokeWidth),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
            }
            BundledImage(
                resId = R.drawable.img_rocket_crest,
                contentDescription = "Open Room Rocket System",
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, StarGoldBright.copy(alpha = glowAlpha), CircleShape),
            )
            Surface(
                color = Color(0xEE180D36),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 4.dp)
                    .border(1.dp, activeTier.accent, RoundedCornerShape(50)),
            ) {
                Text(
                    text = "Lv.${activeTier.level}",
                    color = StarGoldBright,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Surface(
            color = Color(0xCC0D1838),
            shape = RoundedCornerShape(50),
            modifier = Modifier.border(0.8.dp, StarGold.copy(alpha = 0.6f), RoundedCornerShape(50)),
        ) {
            Text(
                text = formatShortChip(activeTier.targetCoins),
                color = Color.White,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
            )
        }
    }
}

/**
 * Full ornate Rocket System bottom sheet displaying 5 tiered rockets (2M -> 4M -> 6M -> 8M -> 10M),
 * live fuel progress bar that resets to 0 on every launch, and a 3x2 reward showcase grid.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RocketSystemSheet(
    rocket: RoomRocketState,
    onDismiss: () -> Unit,
    onSendGiftClick: () -> Unit,
) {
    val tiers = StarPartySeedData.rocketTiers
    val activeTier = tiers.firstOrNull { it.level == rocket.activeLevel } ?: tiers.first()
    var previewLevel by remember(rocket.activeLevel) { mutableIntStateOf(rocket.activeLevel) }
    val previewTier = tiers.firstOrNull { it.level == previewLevel } ?: activeTier
    var showRules by remember { mutableStateOf(false) }

    val progressFraction = (rocket.currentCoins.toFloat() / activeTier.targetCoins.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = tween(durationMillis = 550),
        label = "rocket_progress",
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0B1C4A),
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0A173B), Color(0xFF102A63), Color(0xFF0B173D))
                    )
                )
                .border(
                    width = 2.dp,
                    brush = Brush.verticalGradient(listOf(StarGoldBright, StarGoldDeep, Color(0xFF1B3A7A))),
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Top Ornate Rocket Header with ?, Title, Launch Counter & Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(onClick = { showRules = true }, modifier = Modifier.testTag("rocket_rules_button")) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1543A8))
                                .border(1.5.dp, StarGoldBright, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.HelpOutline, contentDescription = "Rocket rules", tint = StarGoldBright, modifier = Modifier.size(20.dp))
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        BundledImage(
                            resId = R.drawable.img_rocket_crest,
                            contentDescription = "Rocket emblem",
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .border(2.dp, StarGoldBright, CircleShape),
                        )
                        Column {
                            Text(
                                text = "ROCKET",
                                color = StarGoldBright,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.4.sp,
                                ),
                            )
                            Text(
                                text = "Launched: ${rocket.launchedCount}",
                                color = StarCyan,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = Color(0xFF1543A8),
                            shape = CircleShape,
                            modifier = Modifier
                                .size(34.dp)
                                .border(1.5.dp, StarGoldBright, CircleShape)
                                .clickable { onSendGiftClick() },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.CardGiftcard, contentDescription = "Send gift", tint = StarGoldBright, modifier = Modifier.size(18.dp))
                            }
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("rocket_close_button")) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1543A8))
                                    .border(1.5.dp, StarGoldBright, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close rocket sheet", tint = StarGoldBright, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // 5 Tiered Rockets Row (2M -> 4M -> 6M -> 8M -> 10M)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    tiers.forEachIndexed { idx, tier ->
                        val isActive = tier.level == rocket.activeLevel
                        val isPreviewed = tier.level == previewLevel
                        val isCompletedInCycle = tier.level < rocket.activeLevel
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    when {
                                        isActive -> tier.accent.copy(alpha = 0.22f)
                                        isPreviewed -> Color.White.copy(alpha = 0.1f)
                                        else -> Color.Transparent
                                    }
                                )
                                .border(
                                    width = if (isActive) 1.5.dp else if (isPreviewed) 1.dp else 0.dp,
                                    color = when {
                                        isActive -> StarGoldBright
                                        isPreviewed -> tier.accent
                                        else -> Color.Transparent
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                )
                                .clickable { previewLevel = tier.level }
                                .padding(vertical = 6.dp)
                                .testTag("rocket_tier_${tier.level}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                TieredRocketGraphic(tier = tier, isActive = isActive, size = 48.dp)
                                if (isCompletedInCycle) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(StarMint)
                                            .border(1.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Rounded.Check, contentDescription = "Launched", tint = Color(0xFF0A241E), modifier = Modifier.size(11.dp))
                                    }
                                }
                            }
                            Text(
                                text = "Lv.${tier.level}",
                                color = if (isActive) StarGoldBright else Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 10.sp),
                            )
                            Text(
                                text = formatShortChip(tier.targetCoins),
                                color = if (isActive) Color.White else StageTextSecondary,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            )
                        }
                        if (idx < tiers.lastIndex) {
                            Text(
                                text = "»",
                                color = StarGoldBright.copy(alpha = 0.7f),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                // Animated Fuel / Progress Bar matching reference screenshot
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(20.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                        ) {
                            val r = size.height / 2f
                            drawRoundRect(
                                color = Color(0xFF071230),
                                cornerRadius = CornerRadius(r, r),
                            )
                            drawRoundRect(
                                color = StarGold,
                                style = Stroke(width = 1.5.dp.toPx()),
                                cornerRadius = CornerRadius(r, r),
                            )
                            val fillW = (size.width * animatedProgress).coerceAtLeast(if (animatedProgress > 0f) 10.dp.toPx() else 0f)
                            if (fillW > 0f) {
                                drawRoundRect(
                                    brush = Brush.horizontalGradient(listOf(Color(0xFFFF6D00), StarGoldBright, activeTier.accent)),
                                    size = Size(fillW, size.height),
                                    cornerRadius = CornerRadius(r, r),
                                )
                            }
                        }
                        Text(
                            text = "🚀",
                            fontSize = 16.sp,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .fillMaxWidth(animatedProgress.coerceIn(0.05f, 0.96f))
                                .wrapContentWidth(Alignment.End),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Lv.${(activeTier.level - 1).coerceAtLeast(0)}",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                        Text(
                            text = "${formatShortChip(rocket.currentCoins)} / ${formatShortChip(activeTier.targetCoins)}",
                            color = StarGoldBright,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        )
                        Text(
                            text = "Lv.${activeTier.level}",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }

                // Rewards Container (3x2 grid inside golden border frame)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xAA0C1E4D))
                        .border(1.8.dp, StarGold.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Lv.${previewTier.level} • ${previewTier.title} Rewards",
                            color = StarGoldBright,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        )
                        Surface(
                            color = previewTier.accent.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.border(1.dp, previewTier.accent, RoundedCornerShape(50)),
                        ) {
                            Text(
                                text = "Goal: ${formatShortChip(previewTier.targetCoins)}",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }

                    previewTier.rewards.chunked(3).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rowItems.forEach { reward ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(92.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color(0xFF17367A), Color(0xFF0E2354))
                                            )
                                        )
                                        .border(1.2.dp, reward.accent.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                                        .padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(reward.emoji, fontSize = 28.sp)
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = reward.title,
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                    )
                                    Text(
                                        text = reward.subtitle,
                                        color = StarGoldBright,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }

                // Action Button to open Gift Tray directly
                Button(
                    onClick = onSendGiftClick,
                    colors = ButtonDefaults.buttonColors(containerColor = StarGoldBright),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("rocket_send_gift_button"),
                ) {
                    Icon(Icons.Rounded.RocketLaunch, contentDescription = null, tint = Color(0xFF2B1A00))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Send Gift to Launch Lv.${activeTier.level} (${formatShortChip(activeTier.targetCoins)})",
                        color = Color(0xFF2B1A00),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1,
                    )
                }
            }
        }
    }

    if (showRules) {
        AlertDialog(
            onDismissRequest = { showRules = false },
            containerColor = Color(0xFF101E4A),
            titleContentColor = StarGoldBright,
            textContentColor = Color.White,
            title = { Text("Room Rocket Rules") },
            text = {
                Text(
                    "Send gifts inside any board to fuel the 5 rockets:\n" +
                        "• Lv.1: 2M goal → 4M XP\n" +
                        "• Lv.2: 4M goal → 8M XP\n" +
                        "• Lv.3: 6M goal → 16M XP\n" +
                        "• Lv.4: 8M goal → 32M XP\n" +
                        "• Lv.5: 10M goal → 64M XP\n\n" +
                        "When a rocket launches, a live streaming banner appears across ALL boards! Tap it to visit the room and grab a free drop (up to 100K coins, free gift, or frame).\n\n" +
                        "Top 3 XP Catchers:\n" +
                        "• Top 1: 1M Free Gift + Frame (15D) + XP + 500K Coins + Rocket Entry\n" +
                        "• Top 2: XP + 500K Coins\n" +
                        "• Top 3: XP Only"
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

/**
 * Custom Canvas-drawn tiered multi-booster rocket ship reflecting each rocket's unique palette.
 */
@Composable
private fun TieredRocketGraphic(
    tier: RocketTier,
    isActive: Boolean,
    size: Dp,
) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f

        if (isActive) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(tier.accent.copy(alpha = 0.72f), Color.Transparent),
                    center = Offset(cx, h * 0.45f),
                    radius = w * 0.55f,
                ),
                radius = w * 0.55f,
                center = Offset(cx, h * 0.45f),
            )
        }

        // Flame plumes
        val flame = Path().apply {
            moveTo(cx - w * 0.14f, h * 0.74f)
            lineTo(cx, h * 0.96f)
            lineTo(cx + w * 0.14f, h * 0.74f)
            close()
        }
        drawPath(flame, brush = Brush.verticalGradient(listOf(Color(0xFFFFEA00), Color(0xFFFF6D00), Color(0xFFD50000))))

        // Side boosters
        val leftBooster = Path().apply {
            moveTo(cx - w * 0.30f, h * 0.40f)
            lineTo(cx - w * 0.18f, h * 0.56f)
            lineTo(cx - w * 0.18f, h * 0.78f)
            lineTo(cx - w * 0.38f, h * 0.78f)
            close()
        }
        val rightBooster = Path().apply {
            moveTo(cx + w * 0.30f, h * 0.40f)
            lineTo(cx + w * 0.38f, h * 0.78f)
            lineTo(cx + w * 0.18f, h * 0.78f)
            lineTo(cx + w * 0.18f, h * 0.56f)
            close()
        }
        drawPath(leftBooster, color = tier.finColor)
        drawPath(rightBooster, color = tier.finColor)

        // Main fuselage
        val body = Path().apply {
            moveTo(cx, h * 0.08f)
            cubicTo(cx + w * 0.24f, h * 0.28f, cx + w * 0.24f, h * 0.62f, cx + w * 0.16f, h * 0.76f)
            lineTo(cx - w * 0.16f, h * 0.76f)
            cubicTo(cx - w * 0.24f, h * 0.62f, cx - w * 0.24f, h * 0.28f, cx, h * 0.08f)
            close()
        }
        drawPath(
            path = body,
            brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.9f), tier.bodyColor, tier.finColor)),
        )
        drawPath(path = body, color = StarGoldBright.copy(alpha = 0.7f), style = Stroke(width = 1.2.dp.toPx()))

        // Center gem core
        drawCircle(color = tier.gemColor, radius = w * 0.11f, center = Offset(cx, h * 0.46f))
        drawCircle(color = Color.White.copy(alpha = 0.7f), radius = w * 0.04f, center = Offset(cx - w * 0.03f, h * 0.43f))
    }
}

/**
 * Celebratory launch banner shown over the live room when a rocket hits its target and resets to 0.
 */
@Composable
fun RocketLaunchOverlay(
    launchedLevel: Int,
    nextLevel: Int,
    modifier: Modifier = Modifier,
) {
    val launchedTier = StarPartySeedData.rocketTiers.firstOrNull { it.level == launchedLevel }
        ?: StarPartySeedData.rocketTiers.first()
    val nextTier = StarPartySeedData.rocketTiers.firstOrNull { it.level == nextLevel }
        ?: StarPartySeedData.rocketTiers.first()

    Surface(
        color = Color(0xEE101C48),
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
            .padding(horizontal = 24.dp)
            .border(2.5.dp, StarGoldBright, RoundedCornerShape(24.dp)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BundledImage(
                resId = R.drawable.img_rocket_crest,
                contentDescription = "Rocket launched",
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .border(2.dp, StarGoldBright, CircleShape),
            )
            Text(
                text = "🚀 ROCKET LV.${launchedTier.level} LAUNCHED!",
                color = StarGoldBright,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                textAlign = TextAlign.Center,
            )
            Text(
                text = "${formatShortChip(launchedTier.targetCoins)} reached! Counter reset to 0.",
                color = Color.White,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Next: Lv.${nextTier.level} (${formatShortChip(nextTier.targetCoins)})",
                color = StarCyan,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}
