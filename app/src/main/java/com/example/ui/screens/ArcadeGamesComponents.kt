package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StarPartySeedData
import com.example.ui.theme.*
import com.example.viewmodel.formatCoins
import com.example.viewmodel.formatShortChip

@Composable
internal fun ArcadeTopBar(
    title: String,
    accent: Color,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onShowRules: () -> Unit,
    onClose: () -> Unit,
    closeTag: String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                IconButton(onClick = onToggleSound) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF143542))
                            .border(1.5.dp, accent, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = "Sound",
                            tint = StarGoldBright,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Surface(
                    color = Color(0x99122449),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(0.8.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(50)),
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
                IconButton(onClick = onShowRules) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF143542))
                            .border(1.5.dp, accent, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HelpOutline,
                            contentDescription = "Game rules",
                            tint = StarGoldBright,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                IconButton(onClick = onClose, modifier = Modifier.testTag(closeTag)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF143542))
                            .border(1.5.dp, accent, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close game",
                            tint = StarGoldBright,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF0A3242), accent.copy(alpha = 0.35f), Color(0xFF0A3242))
                    )
                )
                .border(2.dp, Brush.horizontalGradient(listOf(accent.copy(alpha = 0.6f), StarGoldBright, accent.copy(alpha = 0.6f))), RoundedCornerShape(50))
                .padding(horizontal = 26.dp, vertical = 7.dp),
        ) {
            Text(
                text = title,
                color = StarGoldBright,
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 22.sp),
                maxLines = 1,
            )
        }
    }
}

@Composable
internal fun ArcadeCountdownBadge(
    secondsLeft: Int,
    isResolving: Boolean,
    accent: Color = StarGoldBright,
) {
    Surface(
        color = if (isResolving) StarCoral.copy(alpha = 0.9f) else Color(0xCC0D283D),
        shape = RoundedCornerShape(50),
        modifier = Modifier.border(1.5.dp, accent, RoundedCornerShape(50)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = if (isResolving) Icons.Rounded.AutoAwesome else Icons.Rounded.Timer,
                contentDescription = null,
                tint = if (isResolving) Color.White else accent,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = if (isResolving) "DRAWING..." else "${secondsLeft}S",
                color = Color.White,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            )
        }
    }
}

@Composable
internal fun ArcadeChipRow(
    selectedChip: Long,
    onSelectChip: (Long) -> Unit,
    testPrefix: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val chipColors = listOf(StarMint, StarSapphire, Color(0xFFE040FB), Color(0xFF3D5AFE), StarGold)
        StarPartySeedData.greedyChips.forEachIndexed { idx, amount ->
            val selected = selectedChip == amount
            val color = chipColors[idx]
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(if (selected) 54.dp else 48.dp)
                    .clip(CircleShape)
                    .background(if (selected) color else Color(0xFF1A223D))
                    .border(
                        width = if (selected) 3.dp else 2.dp,
                        color = if (selected) Color.White else color,
                        shape = CircleShape,
                    )
                    .clickable { onSelectChip(amount) }
                    .testTag("${testPrefix}_chip_${formatShortChip(amount)}"),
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
}

@Composable
internal fun ArcadeBalanceBar(
    coins: Long,
    todayAcquisition: Long,
    onAddFreeCoins: (Long, String) -> Unit,
    isAdmin: Boolean = false,
) {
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
                modifier = Modifier.padding(horizontal = 12.dp, vertical = if (isAdmin) 6.dp else 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Remaining coins", color = StageTextSecondary, style = MaterialTheme.typography.labelSmall)
                    Text(
                        text = formatCoins(coins),
                        color = StarGoldBright,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                if (isAdmin) {
                    IconButton(onClick = { onAddFreeCoins(50_000L, "Admin Refill") }) {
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
                .weight(0.82f)
                .border(1.dp, StarGold.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Today's Win", color = StageTextSecondary, style = MaterialTheme.typography.labelSmall)
                Text(
                    text = formatCoins(todayAcquisition),
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
internal fun ArcadeResultBanner(
    visible: Boolean,
    title: String,
    payout: Long,
) {
    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
        Surface(
            color = Color(0xEE180F33),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.border(2.dp, if (payout > 0L) StarGoldBright else StarMint, RoundedCornerShape(18.dp)),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = title,
                    color = StarGoldBright,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = if (payout > 0L) "+${formatCoins(payout)} Coins!" else "Try next round!",
                    color = if (payout > 0L) StarCyan else Color.White,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                )
            }
        }
    }
}

@Composable
internal fun ArcadeRulesDialog(
    title: String,
    body: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF171033),
        titleContentColor = StarGoldBright,
        textContentColor = Color.White,
        title = { Text(title) },
        text = { Text("$body\n\nNote: All coins are free in-app virtual currency for entertainment only.") },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Got it", color = StarMint)
            }
        },
    )
}
