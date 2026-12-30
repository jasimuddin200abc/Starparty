package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.MedalCatalog
import com.example.model.HonorMedal
import com.example.model.MedalCategory
import com.example.model.MedalRank
import com.example.viewmodel.StarPartyUiState
import com.example.viewmodel.formatCoins
import kotlin.math.cos
import kotlin.math.sin

private val MedalPurpleDeep = Color(0xFF19083A)
private val MedalPurpleMid = Color(0xFF33116D)
private val MedalPurpleGlow = Color(0xFF5D21B0)
private val MedalCardBg = Color(0xFF280F56)
private val MedalCardBgSelected = Color(0xFF361574)
private val MedalGoldLight = Color(0xFFFFEE9C)
private val MedalGold = Color(0xFFFFC947)
private val MedalGoldDeep = Color(0xFFCE8414)
private val MedalCream = Color(0xFFFFF4DC)

@Composable
fun MedalOfHonorScreen(
    state: StarPartyUiState,
    onClose: () -> Unit,
    onToggleEquip: (String) -> Unit,
    onUnlockTier: (HonorMedal) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onClose() }

    var selectedCategory by remember { mutableStateOf(MedalCategory.LEVEL) }
    var inspectedMedal by remember { mutableStateOf<HonorMedal?>(null) }

    val unlockedMedals = remember(state.user, state.giftSendCounts) {
        MedalCatalog.allMedals.filter {
            MedalCatalog.isUnlocked(it, state.user, state.giftSendCounts)
        }
    }
    val rankCounts = remember(unlockedMedals) {
        MedalRank.entries.associateWith { r -> unlockedMedals.count { it.rank == r } }
    }
    val equippedMedals = remember(state.equippedMedalIds) {
        state.equippedMedalIds.mapNotNull { MedalCatalog.byId(it) }.take(MedalCatalog.MAX_EQUIPPED_SLOTS)
    }
    val categoryMedals = remember(selectedCategory) {
        MedalCatalog.byCategory(selectedCategory)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF421583), MedalPurpleMid, MedalPurpleDeep, Color(0xFF12052B))
                )
            )
            .testTag("medal_of_honor_screen"),
    ) {
        // Subtle Starry Ambient Canvas
        StarryRoyalBackdrop(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            // Top Royal Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .padding(horizontal = 6.dp),
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .testTag("medal_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBackIos,
                        contentDescription = "Back",
                        tint = MedalCream,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Text(
                    text = "Medal of Honor",
                    color = MedalCream,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Serif,
                    modifier = Modifier.align(Alignment.Center),
                )
                Surface(
                    color = Color(0xFF2B0E5B).copy(alpha = 0.85f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 6.dp)
                        .border(1.dp, MedalGold.copy(alpha = 0.7f), RoundedCornerShape(50)),
                ) {
                    Text(
                        text = "${unlockedMedals.size}/${MedalCatalog.allMedals.size}",
                        color = MedalGoldLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Ornate "My medal" Frame with Rank Counts + 2x5 Showcase Slots
                item {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            color = Color(0xFF2B0D63).copy(alpha = 0.94f),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 18.dp)
                                .border(
                                    width = 2.dp,
                                    brush = Brush.verticalGradient(
                                        listOf(MedalGoldLight, MedalGold, MedalGoldDeep, MedalGold)
                                    ),
                                    shape = RoundedCornerShape(18.dp),
                                ),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 12.dp, top = 24.dp, bottom = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                // Rank Counter Row: S xN  A xN  B xN  C xN  More >
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        MedalRank.entries.forEach { rank ->
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                            ) {
                                                RankEmblemBadge(rank = rank, size = 22.dp)
                                                Text(
                                                    text = "×${rankCounts[rank] ?: 0}",
                                                    color = MedalCream,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            }
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                // Jump to first category that has unlocked medals or Level
                                                selectedCategory = MedalCategory.LEVEL
                                            }
                                            .padding(horizontal = 4.dp, vertical = 2.dp),
                                    ) {
                                        Text(
                                            text = "More",
                                            color = MedalGoldLight,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.ChevronRight,
                                            contentDescription = null,
                                            tint = MedalGoldLight,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }

                                // 2x5 Showcase Grid of 10 Equippable Slots
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    for (row in 0 until 2) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceEvenly,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            for (col in 0 until 5) {
                                                val idx = row * 5 + col
                                                val medal = equippedMedals.getOrNull(idx)
                                                Box(
                                                    modifier = Modifier
                                                        .size(58.dp)
                                                        .clip(CircleShape)
                                                        .clickable(enabled = medal != null) {
                                                            if (medal != null) inspectedMedal = medal
                                                        }
                                                        .testTag("medal_slot_$idx"),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    if (medal != null) {
                                                        HonorMedalCrest(
                                                            medal = medal,
                                                            size = 56.dp,
                                                            locked = false,
                                                        )
                                                    } else {
                                                        EmptyMedalLocket(size = 50.dp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Ornate Top Ribbon "My medal"
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .height(36.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color.Transparent,
                                            MedalGold,
                                            Color(0xFF4A188C),
                                            Color(0xFF6B23C4),
                                            Color(0xFF4A188C),
                                            MedalGold,
                                            Color.Transparent,
                                        )
                                    ),
                                    shape = RoundedCornerShape(50),
                                )
                                .border(
                                    width = 1.6.dp,
                                    brush = Brush.horizontalGradient(listOf(MedalGoldDeep, MedalGoldLight, MedalGoldDeep)),
                                    shape = RoundedCornerShape(50),
                                )
                                .padding(horizontal = 36.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "My medal",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Serif,
                            )
                        }

                        // Corner Purple Gem Accents on Frame
                        Canvas(modifier = Modifier.matchParentSize().padding(top = 18.dp)) {
                            val gemRadius = 4.5.dp.toPx()
                            listOf(
                                Offset(10f, 10f),
                                Offset(size.width - 10f, 10f),
                                Offset(10f, size.height - 10f),
                                Offset(size.width - 10f, size.height - 10f),
                            ).forEach { center ->
                                drawCircle(MedalGoldLight, gemRadius + 2f, center)
                                drawCircle(Color(0xFFD500F9), gemRadius, center)
                            }
                        }
                    }
                }

                // Ornate Scrollable Category Tab Bar
                item {
                    Surface(
                        color = Color(0xFF280D58),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.5.dp,
                                brush = Brush.horizontalGradient(listOf(MedalGold, Color(0xFF7B4EC4), MedalGold)),
                                shape = RoundedCornerShape(50),
                            ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MedalCategory.entries.forEach { cat ->
                                val active = selectedCategory == cat
                                Surface(
                                    onClick = { selectedCategory = cat },
                                    color = Color.Transparent,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (active) {
                                                Brush.verticalGradient(listOf(Color(0xFFE7B64A), Color(0xFF8C4F08)))
                                            } else {
                                                Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                            }
                                        )
                                        .then(
                                            if (active) {
                                                Modifier.border(1.2.dp, MedalGoldLight, RoundedCornerShape(50))
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .testTag("medal_tab_${cat.name.lowercase()}"),
                                ) {
                                    Text(
                                        text = when (cat) {
                                            MedalCategory.LEVEL -> "Level"
                                            MedalCategory.GIFT -> "Gift"
                                            MedalCategory.SVIP -> "SVIP"
                                            MedalCategory.VIP -> "VIP"
                                            MedalCategory.CP -> "CP"
                                        },
                                        color = if (active) Color(0xFFFFFDF0) else MedalCream.copy(alpha = 0.78f),
                                        fontSize = 13.sp,
                                        fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Ornate Medal Showcase Container
                item {
                    Surface(
                        color = Color(0xFF21094E).copy(alpha = 0.94f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.8.dp,
                                brush = Brush.verticalGradient(listOf(MedalGold, MedalGoldDeep, MedalGold.copy(alpha = 0.6f))),
                                shape = RoundedCornerShape(18.dp),
                            ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = when (selectedCategory) {
                                    MedalCategory.LEVEL -> "Tips: Level 10–100 medals unlock automatically & display on your profile."
                                    MedalCategory.GIFT -> "Tips: Send the same gift 10 times to unlock its exclusive Gift Medal."
                                    MedalCategory.SVIP -> "Tips: SVIP 1–10 medals shine first in rankings, rooms & public screen."
                                    MedalCategory.VIP -> "Tips: VIP 1–10 medals showcase your royal status across STAR Party."
                                    MedalCategory.CP -> "Tips: Send Couple gifts to level up CP and unlock Love Medals."
                                },
                                color = MedalCream.copy(alpha = 0.9f),
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                            )

                            AnimatedContent(
                                targetState = categoryMedals,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "medal_category_grid",
                            ) { list ->
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    list.chunked(2).forEach { pair ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            pair.forEach { medal ->
                                                val progress = MedalCatalog.progressOf(medal, state.user, state.giftSendCounts)
                                                val unlocked = progress >= medal.targetValue
                                                val equipped = state.equippedMedalIds.contains(medal.id)
                                                MedalGridCard(
                                                    medal = medal,
                                                    progress = progress,
                                                    unlocked = unlocked,
                                                    equipped = equipped,
                                                    onClick = { inspectedMedal = medal },
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                            if (pair.size == 1) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Interactive Detail / Equip / Unlock Dialog
    val activeMedal = inspectedMedal
    if (activeMedal != null) {
        val progress = MedalCatalog.progressOf(activeMedal, state.user, state.giftSendCounts)
        val unlocked = progress >= activeMedal.targetValue
        val equipped = state.equippedMedalIds.contains(activeMedal.id)
        MedalDetailDialog(
            medal = activeMedal,
            progress = progress,
            unlocked = unlocked,
            equipped = equipped,
            userCoins = state.user.coins,
            equippedCount = state.equippedMedalIds.size,
            onDismiss = { inspectedMedal = null },
            onToggleEquip = {
                onToggleEquip(activeMedal.id)
                inspectedMedal = null
            },
            onUnlockTier = {
                onUnlockTier(activeMedal)
                inspectedMedal = null
            },
        )
    }
}

@Composable
private fun MedalGridCard(
    medal: HonorMedal,
    progress: Int,
    unlocked: Boolean,
    equipped: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = when {
        equipped -> MedalGoldLight
        unlocked -> medal.primaryColor.copy(alpha = 0.85f)
        else -> MedalGold.copy(alpha = 0.35f)
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        if (equipped) MedalCardBgSelected else MedalCardBg,
                        Color(0xFF1A073D),
                    )
                )
            )
            .border(if (equipped) 2.dp else 1.2.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp)
            .testTag("medal_card_${medal.id}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Top Row: Rank Badge + Status/Play Circle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RankEmblemBadge(rank = medal.rank, size = 24.dp)
            if (equipped) {
                Surface(
                    color = Color(0xFF14E0A8),
                    shape = RoundedCornerShape(50),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Equipped",
                            tint = Color(0xFF072B22),
                            modifier = Modifier.size(11.dp),
                        )
                        Text(
                            text = "ON",
                            color = Color(0xFF072B22),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = MedalCream.copy(alpha = 0.72f),
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }

        // Center Winged Crest + Lock Overlay if locked
        Box(
            modifier = Modifier.size(102.dp),
            contentAlignment = Alignment.Center,
        ) {
            HonorMedalCrest(
                medal = medal,
                size = 98.dp,
                locked = !unlocked,
            )
            if (!unlocked) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .border(1.2.dp, MedalGoldLight.copy(alpha = 0.75f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Locked",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }

        Text(
            text = medal.title,
            color = if (unlocked) MedalGoldLight else MedalCream.copy(alpha = 0.85f),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )

        // Progress Indicator / Unlocked label
        if (!unlocked) {
            val pct = (progress.toFloat() / medal.targetValue.coerceAtLeast(1)).coerceIn(0f, 1f)
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                LinearProgressIndicator(
                    progress = { pct },
                    color = MedalGold,
                    trackColor = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(50)),
                )
                Text(
                    text = "$progress / ${medal.targetValue}",
                    color = MedalCream.copy(alpha = 0.7f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        } else {
            Text(
                text = if (equipped) "Shown on profile" else "Tap to equip",
                color = if (equipped) Color(0xFF14E0A8) else MedalGold.copy(alpha = 0.9f),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun MedalDetailDialog(
    medal: HonorMedal,
    progress: Int,
    unlocked: Boolean,
    equipped: Boolean,
    userCoins: Long,
    equippedCount: Int,
    onDismiss: () -> Unit,
    onToggleEquip: () -> Unit,
    onUnlockTier: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = Color(0xFF280D58),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 2.dp,
                    brush = Brush.verticalGradient(listOf(MedalGoldLight, MedalGold, MedalGoldDeep)),
                    shape = RoundedCornerShape(24.dp),
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    RankEmblemBadge(rank = medal.rank, size = 26.dp)
                    Text(
                        text = medal.title,
                        color = MedalGoldLight,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Serif,
                    )
                }

                HonorMedalCrest(medal = medal, size = 112.dp, locked = !unlocked)

                Text(
                    text = medal.subtitle,
                    color = MedalCream,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )

                val pct = (progress.toFloat() / medal.targetValue.coerceAtLeast(1)).coerceIn(0f, 1f)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    LinearProgressIndicator(
                        progress = { pct },
                        color = if (unlocked) Color(0xFF14E0A8) else MedalGold,
                        trackColor = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                    )
                    Text(
                        text = if (unlocked) "Unlocked! ($progress/${medal.targetValue})" else "Progress: $progress / ${medal.targetValue}",
                        color = if (unlocked) Color(0xFF14E0A8) else MedalGoldLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                when {
                    unlocked -> {
                        Button(
                            onClick = onToggleEquip,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (equipped) Color(0xFFE53935) else MedalGold,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("medal_equip_toggle_button"),
                        ) {
                            Text(
                                text = if (equipped) "Remove from Profile" else "Equip to Profile ($equippedCount/${MedalCatalog.MAX_EQUIPPED_SLOTS})",
                                color = if (equipped) Color.White else Color(0xFF2B1700),
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                    medal.tierCostCoins > 0L && (medal.category == MedalCategory.SVIP || medal.category == MedalCategory.VIP) -> {
                        val canAfford = userCoins >= medal.tierCostCoins
                        Button(
                            onClick = onUnlockTier,
                            enabled = canAfford,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MedalGold,
                                disabledContainerColor = Color.White.copy(alpha = 0.18f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("medal_unlock_tier_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = null,
                                tint = if (canAfford) Color(0xFF2B1700) else Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Unlock for ${formatCoins(medal.tierCostCoins)} Coins",
                                color = if (canAfford) Color(0xFF2B1700) else Color.White.copy(alpha = 0.6f),
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                        if (!canAfford) {
                            Text(
                                text = "Your balance: ${formatCoins(userCoins)} Coins",
                                color = MedalCream.copy(alpha = 0.72f),
                                fontSize = 11.sp,
                            )
                        }
                    }
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Text("Close", color = MedalCream.copy(alpha = 0.85f), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Reusable glossy winged crest medallion drawn cleanly in Compose Canvas.
 * Used both in MedalOfHonorScreen and on the user's Profile showcase.
 */
@Composable
fun HonorMedalCrest(
    medal: HonorMedal,
    size: Dp,
    locked: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val contentAlpha = if (locked) 0.45f else 1f
    Box(
        modifier = modifier
            .size(size)
            .alpha(contentAlpha),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f

            // Ambient radial aura behind unlocked crests
            if (!locked) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            medal.primaryColor.copy(alpha = 0.45f),
                            medal.secondaryColor.copy(alpha = 0.16f),
                            Color.Transparent,
                        ),
                        center = Offset(cx, cy),
                        radius = w * 0.50f,
                    ),
                    radius = w * 0.50f,
                    center = Offset(cx, cy),
                )
            }

            // Left & Right golden/accent feathered wings
            val wingColors = listOf(MedalGoldLight, medal.primaryColor, medal.secondaryColor)
            val leftWing = Path().apply {
                moveTo(cx - w * 0.16f, cy - h * 0.04f)
                quadraticTo(cx - w * 0.42f, cy - h * 0.24f, cx - w * 0.48f, cy - h * 0.22f)
                quadraticTo(cx - w * 0.42f, cy - h * 0.02f, cx - w * 0.44f, cy + h * 0.06f)
                quadraticTo(cx - w * 0.34f, cy + h * 0.16f, cx - w * 0.15f, cy + h * 0.18f)
                close()
            }
            val rightWing = Path().apply {
                moveTo(cx + w * 0.16f, cy - h * 0.04f)
                quadraticTo(cx + w * 0.42f, cy - h * 0.24f, cx + w * 0.48f, cy - h * 0.22f)
                quadraticTo(cx + w * 0.42f, cy - h * 0.02f, cx + w * 0.44f, cy + h * 0.06f)
                quadraticTo(cx + w * 0.34f, cy + h * 0.16f, cx + w * 0.15f, cy + h * 0.18f)
                close()
            }
            val wingBrush = Brush.verticalGradient(wingColors)
            drawPath(leftWing, wingBrush)
            drawPath(leftWing, MedalGoldLight.copy(alpha = 0.85f), style = Stroke(width = w * 0.02f, join = StrokeJoin.Round))
            drawPath(rightWing, wingBrush)
            drawPath(rightWing, MedalGoldLight.copy(alpha = 0.85f), style = Stroke(width = w * 0.02f, join = StrokeJoin.Round))

            // Feather ridges
            for (i in 0..2) {
                val dy = h * (-0.06f + i * 0.07f)
                drawLine(
                    color = Color.White.copy(alpha = 0.45f),
                    start = Offset(cx - w * 0.24f, cy + dy),
                    end = Offset(cx - w * (0.40f - i * 0.03f), cy + dy - h * 0.05f),
                    strokeWidth = w * 0.014f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.45f),
                    start = Offset(cx + w * 0.24f, cy + dy),
                    end = Offset(cx + w * (0.40f - i * 0.03f), cy + dy - h * 0.05f),
                    strokeWidth = w * 0.014f,
                    cap = StrokeCap.Round,
                )
            }

            // Crown above shield
            val crownPath = Path().apply {
                moveTo(cx - w * 0.16f, cy - h * 0.26f)
                lineTo(cx - w * 0.20f, cy - h * 0.40f)
                lineTo(cx - w * 0.07f, cy - h * 0.32f)
                lineTo(cx, cy - h * 0.45f)
                lineTo(cx + w * 0.07f, cy - h * 0.32f)
                lineTo(cx + w * 0.20f, cy - h * 0.40f)
                lineTo(cx + w * 0.16f, cy - h * 0.26f)
                close()
            }
            drawPath(
                crownPath,
                Brush.verticalGradient(listOf(MedalGoldLight, MedalGold, MedalGoldDeep)),
            )
            drawPath(crownPath, Color.White.copy(alpha = 0.7f), style = Stroke(width = w * 0.016f, join = StrokeJoin.Round))

            // Central Royal Shield
            val shield = Path().apply {
                moveTo(cx, cy - h * 0.28f)
                lineTo(cx + w * 0.25f, cy - h * 0.20f)
                lineTo(cx + w * 0.23f, cy + h * 0.08f)
                quadraticTo(cx + w * 0.14f, cy + h * 0.25f, cx, cy + h * 0.31f)
                quadraticTo(cx - w * 0.14f, cy + h * 0.25f, cx - w * 0.23f, cy + h * 0.08f)
                lineTo(cx - w * 0.25f, cy - h * 0.20f)
                close()
            }
            drawPath(
                shield,
                Brush.verticalGradient(listOf(medal.primaryColor, medal.secondaryColor, Color(0xFF1A073D))),
            )
            drawPath(
                shield,
                Brush.linearGradient(listOf(MedalGoldLight, MedalGold, MedalGoldDeep, MedalGoldLight)),
                style = Stroke(width = w * 0.042f, join = StrokeJoin.Round),
            )

            // Bottom curved golden banner ribbon
            val bannerTop = cy + h * 0.22f
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(MedalGoldDeep, MedalGoldLight, MedalGold, MedalGoldDeep)),
                topLeft = Offset(cx - w * 0.28f, bannerTop),
                size = Size(w * 0.56f, h * 0.13f),
                cornerRadius = CornerRadius(h * 0.06f, h * 0.06f),
            )
        }

        // Centered Medal Glyph (Level / Gift Emoji / SVIP / VIP / CP)
        Text(
            text = medal.glyph,
            color = Color.White,
            fontSize = (size.value * (if (medal.glyph.length >= 4) 0.19f else 0.25f)).sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            modifier = Modifier.offset(y = -(size * 0.01f)),
        )

        // Small Rank label on the bottom ribbon
        Text(
            text = medal.rank.label,
            color = Color(0xFF3A1A00),
            fontSize = (size.value * 0.115f).sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.offset(y = size * 0.285f),
        )
    }
}

/**
 * Golden crowned "+" locket for empty showcase slots, matching the screenshot.
 */
@Composable
fun EmptyMedalLocket(
    size: Dp,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h * 0.56f
            val r = w * 0.34f

            // Little top crown
            val crown = Path().apply {
                moveTo(cx - w * 0.16f, cy - r * 0.90f)
                lineTo(cx - w * 0.21f, cy - r * 1.38f)
                lineTo(cx - w * 0.07f, cy - r * 1.12f)
                lineTo(cx, cy - r * 1.52f)
                lineTo(cx + w * 0.07f, cy - r * 1.12f)
                lineTo(cx + w * 0.21f, cy - r * 1.38f)
                lineTo(cx + w * 0.16f, cy - r * 0.90f)
                close()
            }
            drawPath(crown, Brush.verticalGradient(listOf(MedalGoldLight, MedalGold, MedalGoldDeep)))
            drawCircle(Color(0xFFFF4081), w * 0.032f, Offset(cx, cy - r * 1.15f))

            // Outer ornate gold rim
            drawCircle(
                brush = Brush.verticalGradient(listOf(MedalGoldLight, MedalGold, MedalGoldDeep)),
                radius = r * 1.10f,
                center = Offset(cx, cy),
            )
            // Inner bright gold face
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF8D6), Color(0xFFFFDF73), Color(0xFFD99824)),
                    center = Offset(cx - r * 0.2f, cy - r * 0.25f),
                    radius = r * 1.25f,
                ),
                radius = r * 0.90f,
                center = Offset(cx, cy),
            )
            // Center dark '+' sign
            val arm = r * 0.36f
            val sw = w * 0.055f
            drawLine(Color(0xFF4A2500), Offset(cx - arm, cy), Offset(cx + arm, cy), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(Color(0xFF4A2500), Offset(cx, cy - arm), Offset(cx, cy + arm), strokeWidth = sw, cap = StrokeCap.Round)
        }
    }
}

@Composable
private fun RankEmblemBadge(rank: MedalRank, size: Dp) {
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val shield = Path().apply {
                moveTo(cx, h * 0.08f)
                lineTo(w * 0.90f, h * 0.24f)
                lineTo(w * 0.80f, h * 0.72f)
                lineTo(cx, h * 0.94f)
                lineTo(w * 0.20f, h * 0.72f)
                lineTo(w * 0.10f, h * 0.24f)
                close()
            }
            drawPath(shield, Brush.verticalGradient(listOf(rank.primary, rank.secondary)))
            drawPath(shield, MedalGoldLight.copy(alpha = 0.8f), style = Stroke(width = w * 0.08f, join = StrokeJoin.Round))
        }
        Text(
            text = rank.label,
            color = Color.White,
            fontSize = (size.value * 0.48f).sp,
            fontWeight = FontWeight.Black,
        )
    }
}

@Composable
private fun StarryRoyalBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Top radiant spotlight
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF8C41EC).copy(alpha = 0.55f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.05f),
                radius = w * 0.72f,
            ),
            radius = w * 0.72f,
            center = Offset(w * 0.5f, h * 0.05f),
        )
        // Twinkling deterministic star points
        for (i in 0 until 42) {
            val angle = i * 2.39996f
            val fx = ((sin(i * 12.9898f) * 43758.5453f) % 1f).let { if (it < 0) it + 1 else it }
            val fy = ((cos(i * 78.233f) * 19283.412f) % 1f).let { if (it < 0) it + 1 else it }
            val r = (1.2f + (i % 3) * 0.9f).dp.toPx()
            drawCircle(
                color = if (i % 4 == 0) MedalGoldLight.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.30f),
                radius = r,
                center = Offset(fx * w, fy * h * 0.75f + cos(angle) * 2f),
            )
        }
    }
}
