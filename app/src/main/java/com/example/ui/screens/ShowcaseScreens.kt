package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.R
import com.example.data.StarPartySeedData
import com.example.model.LeaderboardPeriod
import com.example.model.SvipTier
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.StarPartyUiState
import com.example.viewmodel.formatCoins

@Composable
fun LeaderboardScreen(
    state: StarPartyUiState,
    onSelectPeriod: (LeaderboardPeriod) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }
    val entries = remember(state.leaderboardPeriod) {
        StarPartySeedData.leaderboardFor(state.leaderboardPeriod)
    }
    val top1 = entries.getOrNull(0)
    val top2 = entries.getOrNull(1)
    val top3 = entries.getOrNull(2)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1D1548), Color(0xFF28122E), Color(0xFF140914)))),
    ) {
        BundledImage(
            resId = R.drawable.img_room_stage_bg,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xAA170E3B), Color(0xCC24112B), Color(0xEE120A10))))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("leaderboard_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "Leaderboard Glory",
                    color = StarGoldBright,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 22.sp),
                )
                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(48.dp))
            }
            Text(
                text = "Your star honor",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium,
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Daily / Weekly / Monthly Selector
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0x66120B26))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LeaderboardPeriod.entries.forEach { period ->
                    val selected = state.leaderboardPeriod == period
                    Surface(
                        onClick = { onSelectPeriod(period) },
                        shape = RoundedCornerShape(50),
                        color = if (selected) StarGold else Color.Transparent,
                        modifier = Modifier.testTag("leaderboard_tab_${period.name.lowercase()}"),
                    ) {
                        Text(
                            text = period.label,
                            color = if (selected) Color(0xFF2B1A00) else Color.White,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            // Podium Top 1 / Top 2 / Top 3 matching Screenshot 7
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 14.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                top2?.let {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        PartyAvatarWithFrame(it.initials, it.avatarColor, com.example.model.FrameStyle.PHOENIX_FLAME, size = 56.dp, showWings = true)
                        LevelBadge(it.level)
                        Text(it.name, color = Color.White, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        Text(it.scoreText, color = StarSilver, style = MaterialTheme.typography.titleMedium)
                    }
                }
                top1?.let {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1.3f).offset(y = (-14).dp)) {
                        PartyAvatarWithFrame(it.initials, it.avatarColor, com.example.model.FrameStyle.GOLDEN_CROWN, size = 76.dp, showWings = true, showCrown = true)
                        Surface(color = Color(0xFF4A2500), shape = RoundedCornerShape(50), modifier = Modifier.border(1.dp, StarGoldBright, RoundedCornerShape(50))) {
                            Text("TOP 1", color = StarGoldBright, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            LevelBadge(it.level)
                            SvipBadge(it.svipLabel)
                        }
                        Text(it.name, color = Color.White, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        Text(it.scoreText, color = StarGoldBright, style = MaterialTheme.typography.headlineMedium)
                    }
                }
                top3?.let {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        PartyAvatarWithFrame(it.initials, it.avatarColor, com.example.model.FrameStyle.LION_SOVEREIGN, size = 56.dp, showWings = true)
                        LevelBadge(it.level)
                        Text(it.name, color = Color.White, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        Text(it.scoreText, color = StarBronze, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            // Ranked List #4..#10
            Surface(
                color = Color(0xDD1A0F14),
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(1.dp, StarGold.copy(alpha = 0.45f), RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)),
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(entries.drop(3), key = { it.rank }) { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF281822))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = entry.rank.toString(),
                                color = StarGoldBright,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.width(24.dp),
                                textAlign = TextAlign.Center,
                            )
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(entry.avatarColor),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(entry.initials, color = Color.White, style = MaterialTheme.typography.labelLarge)
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(entry.name, color = Color.White, style = MaterialTheme.typography.titleSmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    LevelBadge(entry.level)
                                    SvipBadge(entry.svipLabel)
                                }
                            }
                            Text(entry.scoreText, color = StarGoldBright, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SvipScreen(
    state: StarPartyUiState,
    onActivateTier: (SvipTier) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }
    var selectedIdx by remember { mutableIntStateOf(3) } // Default spotlight: Dragon Emperor
    val tier = StarPartySeedData.svipTiers[selectedIdx]
    val owned = state.ownedFrames.contains(tier.frame)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1A1038), Color(0xFF331B0E), Color(0xFF120B08)))),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("svip_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.weight(1f))
                Text("Royal Privileges", color = StarGoldBright, style = MaterialTheme.typography.displayLarge.copy(fontSize = 22.sp))
                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(48.dp))
            }
            Text("Enjoy noble status & badges", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(14.dp))

            // Crest Spotlight Canvas
            RoyalCrestCanvas(
                primary = tier.frame.primary,
                secondary = tier.frame.secondary,
                title = tier.title,
                modifier = Modifier.size(190.dp),
            )

            Text(tier.title, color = StarGoldBright, style = MaterialTheme.typography.headlineLarge)
            Text(tier.subtitle, color = StageTextSecondary, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 24.dp))

            Spacer(modifier = Modifier.height(16.dp))

            // Tier Selector Pills (Tiger / Lion / Phoenix / Dragon)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StarPartySeedData.svipTiers.forEachIndexed { idx, t ->
                    val selected = idx == selectedIdx
                    Surface(
                        onClick = { selectedIdx = idx },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) t.frame.primary.copy(alpha = 0.28f) else Color(0x55181228),
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) t.frame.primary else Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(14.dp),
                            )
                            .testTag("svip_tier_${t.tier}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("SVIP${t.tier}", color = t.frame.primary, style = MaterialTheme.typography.labelLarge)
                            Text(t.title.substringBefore(" "), color = Color.White, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Perks Card
            Surface(
                color = Color(0xAA1F1522),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, tier.frame.primary.copy(alpha = 0.5f), RoundedCornerShape(22.dp)),
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Signature Ride: ${tier.rideName}", color = StarGoldBright, style = MaterialTheme.typography.titleSmall)
                    tier.perks.forEach { perk ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = tier.frame.primary, modifier = Modifier.size(18.dp))
                            Text(perk, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { onActivateTier(tier) },
                colors = ButtonDefaults.buttonColors(containerColor = StarGold),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
                    .height(54.dp)
                    .testTag("svip_activate_button"),
            ) {
                Text(
                    text = if (owned) "Equip ${tier.title}" else "Activate • ${formatCoins(tier.unlockCost)} coins",
                    color = Color(0xFF2B1A00),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

@Composable
fun EventsScreen(
    state: StarPartyUiState,
    onAttackDragon: () -> Unit,
    onClaimReward: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }
    val mins = state.dragonSecondsLeft / 60
    val secs = state.dragonSecondsLeft % 60

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF140914)),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Box(modifier = Modifier.fillMaxWidth().height(260.dp)) {
                    BundledImage(
                        resId = R.drawable.img_dragon_event,
                        contentDescription = "Dragon Raid Boss",
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color(0x88140914), Color.Transparent, Color(0xEE140914))))
                    )
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.align(Alignment.TopStart).padding(6.dp).testTag("events_back_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Column(
                        modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("Non-Stop Room Events", color = StarGoldBright, style = MaterialTheme.typography.displayLarge.copy(fontSize = 22.sp))
                        Text("Dragon Raid • %02dm : %02ds".format(mins, secs), color = Color.White, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            item {
                Surface(
                    color = Color(0xFF28121B),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .border(1.dp, StarGold.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${(state.dragonProgress * 100).toInt()}% Defeated", color = StarGoldBright, style = MaterialTheme.typography.titleMedium)
                            Text("${formatCoins(state.dragonDamage)} / 100M", color = StageTextSecondary, style = MaterialTheme.typography.bodySmall)
                        }
                        LinearProgressIndicator(
                            progress = { state.dragonProgress },
                            color = StarGold,
                            trackColor = Color(0xFF47202B),
                            modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(50)),
                        )
                        Button(
                            onClick = onAttackDragon,
                            colors = ButtonDefaults.buttonColors(containerColor = StarCoral),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("attack_dragon_button"),
                        ) {
                            Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Strike Dragon (10K Coins)")
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Event Rewards",
                    color = StarGoldBright,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            items(state.eventRewards, key = { it.rankLabel }) { reward ->
                val canClaim = !reward.claimed && state.dragonProgress >= reward.requiredProgress
                Surface(
                    color = Color(0xFF241422),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .border(1.dp, reward.accent.copy(alpha = 0.55f), RoundedCornerShape(16.dp)),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(reward.accent.copy(alpha = 0.2f))
                                .border(1.5.dp, reward.accent, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(reward.duration, color = reward.accent, style = MaterialTheme.typography.labelSmall)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(reward.rankLabel, color = StarGoldBright, style = MaterialTheme.typography.labelSmall)
                            Text(reward.title, color = Color.White, style = MaterialTheme.typography.titleSmall)
                            Text("Goal: ${(reward.requiredProgress * 100).toInt()}%", color = StageTextSecondary, style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = { onClaimReward(reward.rankLabel) },
                            enabled = canClaim,
                            colors = ButtonDefaults.buttonColors(containerColor = StarMint),
                        ) {
                            Text(if (reward.claimed) "Claimed" else if (canClaim) "Claim" else "Locked")
                        }
                    }
                }
            }
        }
    }
}
