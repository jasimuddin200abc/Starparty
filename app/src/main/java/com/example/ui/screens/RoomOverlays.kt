package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import kotlin.random.Random
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import com.example.model.*
import com.example.ui.components.BundledImage
import com.example.ui.components.GiftIconArt
import com.example.ui.theme.*
import com.example.viewmodel.formatCoins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MicSeatActionSheet(
    seat: MicSeat,
    onDismiss: () -> Unit,
    onInvite: () -> Unit,
    onToggleLock: () -> Unit,
    onTakeOrLeave: () -> Unit,
    onOpenProfile: (() -> Unit)? = null,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (onOpenProfile != null && seat.occupant != null) {
                MicSheetOption(
                    text = "Open Profile (${seat.occupant.name})",
                    color = StarTealDark,
                    onClick = onOpenProfile,
                    testTag = "mic_sheet_open_profile",
                )
                HorizontalDivider(color = StarBorderLight)
            }
            MicSheetOption(
                text = "Invite to the microphone",
                color = StarInk,
                onClick = onInvite,
                testTag = "mic_sheet_invite",
            )
            HorizontalDivider(color = StarBorderLight)
            MicSheetOption(
                text = if (seat.isLocked) "Unlock Microphone" else "Mic Locked",
                color = StarInk,
                onClick = onToggleLock,
                testTag = "mic_sheet_lock",
            )
            HorizontalDivider(color = StarBorderLight)
            MicSheetOption(
                text = if (seat.isUserSeated) "Leave microphone" else "Get on the microphone by yourself",
                color = if (seat.isUserSeated) StarCoral else StarInk,
                onClick = onTakeOrLeave,
                testTag = "mic_sheet_take",
            )
            HorizontalDivider(color = StarBorderLight)
            MicSheetOption(
                text = "Cancel",
                color = StarInkMuted,
                onClick = onDismiss,
                testTag = "mic_sheet_cancel",
            )
        }
    }
}

@Composable
private fun MicSheetOption(
    text: String,
    color: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GiftTraySheet(
    coins: Long,
    seats: List<MicSeat>,
    onDismiss: () -> Unit,
    onSend: (GiftItem, Int, Int) -> Unit,
    onQuickRefill: () -> Unit,
    isAdmin: Boolean = false,
) {
    var selectedCategory by remember { mutableStateOf(GiftCategory.NORMAL) }
    val filteredGifts = remember(selectedCategory) {
        StarPartySeedData.gifts.filter { it.category == selectedCategory }
    }
    var selectedGift by remember(selectedCategory) { mutableStateOf(filteredGifts.first()) }
    var selectedQty by remember { mutableIntStateOf(1) }
    val occupiedSeats = remember(seats) { seats.filter { it.occupant != null } }
    var targetSeatIdx by remember { mutableIntStateOf(occupiedSeats.firstOrNull()?.index ?: 0) }
    val quantities = listOf(1, 10, 77, 777)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF15102B),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Gift Box", color = Color.White, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold))
                Surface(
                    color = Color(0xFF2B1F47),
                    shape = RoundedCornerShape(50),
                    modifier = if (isAdmin) Modifier.clickable(onClick = onQuickRefill) else Modifier,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = StarGoldBright, modifier = Modifier.size(16.dp))
                        Text(formatCoins(coins), color = StarGoldBright, style = MaterialTheme.typography.labelLarge)
                        if (isAdmin) {
                            Icon(Icons.Rounded.AddCircle, contentDescription = "Admin add coins", tint = StarMint, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // 3 Gift Category Tabs: Gifts (Live bikes & animals) | Lucky (Coin-back) | Couple (CP Pair)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GiftCategory.entries.forEach { cat ->
                    val active = selectedCategory == cat
                    val accent = when (cat) {
                        GiftCategory.NORMAL -> StarMint
                        GiftCategory.LUCKY -> StarGoldBright
                        GiftCategory.COUPLE -> Color(0xFFFF4081)
                    }
                    Surface(
                        onClick = { selectedCategory = cat },
                        color = if (active) accent.copy(alpha = 0.25f) else Color(0xFF211A3D),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .border(
                                width = if (active) 1.5.dp else 0.8.dp,
                                color = if (active) accent else Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50),
                            )
                            .testTag("gift_tab_${cat.name.lowercase()}"),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 7.dp)) {
                            Text(
                                text = when (cat) {
                                    GiftCategory.NORMAL -> "🏍️ Gifts"
                                    GiftCategory.LUCKY -> "🍀 Lucky"
                                    GiftCategory.COUPLE -> "💞 Couple"
                                },
                                color = if (active) accent else Color.White.copy(alpha = 0.8f),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // Helper caption per category
            Text(
                text = when (selectedCategory) {
                    GiftCategory.NORMAL -> "Live moving motorcycles, cars & wild animals (1K–1M)"
                    GiftCategory.LUCKY -> "Surprise coin-back chance up to x100! (10–1,000 coins)"
                    GiftCategory.COUPLE -> "Pair with a player as Couple/CP! (100K–1M)"
                },
                color = StageTextSecondary,
                style = MaterialTheme.typography.labelSmall,
            )

            // Recipient seat selector row
            if (occupiedSeats.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("To:", color = StageTextSecondary, style = MaterialTheme.typography.labelMedium)
                    occupiedSeats.take(5).forEach { seat ->
                        val occ = seat.occupant ?: return@forEach
                        val selected = targetSeatIdx == seat.index
                        Surface(
                            onClick = { targetSeatIdx = seat.index },
                            shape = RoundedCornerShape(50),
                            color = if (selected) StarMint else Color(0xFF261E42),
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Text(
                                text = occ.name.take(6),
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(236.dp),
            ) {
                items(filteredGifts, key = { it.id }) { gift ->
                    val isSelected = selectedGift.id == gift.id
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) Color(0xFF33265A) else Color(0xFF1F183A))
                            .border(
                                width = if (isSelected) 2.dp else 0.8.dp,
                                color = if (isSelected) StarGoldBright else gift.accent.copy(alpha = 0.28f),
                                shape = RoundedCornerShape(14.dp),
                            )
                            .clickable { selectedGift = gift }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("gift_item_${gift.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(gift.accent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(gift.emoji, fontSize = 26.sp)
                            }
                            if (gift.motionType == "RIDE" || gift.motionType == "SOAR" || gift.category != GiftCategory.NORMAL) {
                                Surface(
                                    color = gift.accent,
                                    shape = RoundedCornerShape(50),
                                ) {
                                    Text(
                                        text = when (gift.category) {
                                            GiftCategory.LUCKY -> "🍀"
                                            GiftCategory.COUPLE -> "CP"
                                            GiftCategory.NORMAL -> "LIVE"
                                        },
                                        color = Color(0xFF101324),
                                        fontSize = 7.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = gift.name,
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            maxLines = 1,
                        )
                        Text(
                            text = formatCoins(gift.costCoins),
                            color = StarGoldBright,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.ExtraBold),
                            maxLines = 1,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    quantities.forEach { qty ->
                        val selected = selectedQty == qty
                        Surface(
                            onClick = { selectedQty = qty },
                            shape = RoundedCornerShape(50),
                            color = if (selected) StarGold else Color(0xFF281F45),
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Text(
                                text = "x$qty",
                                color = if (selected) Color(0xFF2B1A00) else Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            )
                        }
                    }
                }

                Button(
                    onClick = { onSend(selectedGift, selectedQty, targetSeatIdx) },
                    colors = ButtonDefaults.buttonColors(containerColor = StarMint),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("send_gift_confirm_button"),
                ) {
                    Text("Send", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold))
                }
            }
        }
    }
}

private data class RoomEmojiItem(
    val glyph: String,
    val badgeText: String? = null,
    val badgeColor: Color = Color(0xFFE53935),
    val accent: Color = StarGoldBright,
    val interactiveKind: String? = null, // SLOT, RPS, COIN, DICE
)

private val roomEmojiPages: List<List<RoomEmojiItem>> = listOf(
    // Page 1 (15 emojis matching Screenshot 1)
    listOf(
        RoomEmojiItem("🎰", accent = Color(0xFFE040FB), interactiveKind = "SLOT"),
        RoomEmojiItem("✊", badgeText = "RPS", badgeColor = Color(0xFF8D6E63), accent = Color(0xFFFFB74D), interactiveKind = "RPS"),
        RoomEmojiItem("💛", badgeText = "COIN", badgeColor = Color(0xFFFFB300), accent = StarGoldBright, interactiveKind = "COIN"),
        RoomEmojiItem("🎲", accent = Color(0xFFECEFF1), interactiveKind = "DICE"),
        RoomEmojiItem("🚨", accent = Color(0xFFFF4081)),
        RoomEmojiItem("☺️", accent = Color(0xFFFFD54F)),
        RoomEmojiItem("🎧", accent = Color(0xFFAB47BC)),
        RoomEmojiItem("🤐", accent = Color(0xFF90CAF9)),
        RoomEmojiItem("👳", badgeText = "OK", badgeColor = Color(0xFF26A69A), accent = Color(0xFFFFFFFF)),
        RoomEmojiItem("🤑", accent = StarGoldBright),
        RoomEmojiItem("👏", accent = Color(0xFFFFCA28)),
        RoomEmojiItem("🤭", accent = Color(0xFFFFCC80)),
        RoomEmojiItem("😘", accent = Color(0xFFFF4081)),
        RoomEmojiItem("😗", accent = Color(0xFFF48FB1)),
        RoomEmojiItem("😂", accent = Color(0xFF40C4FF)),
    ),
    // Page 2 (15 emojis matching Screenshot 2)
    listOf(
        RoomEmojiItem("🐾", accent = Color(0xFFFFAB91)),
        RoomEmojiItem("🤗", accent = Color(0xFFF48FB1)),
        RoomEmojiItem("😄", accent = Color(0xFFFFD54F)),
        RoomEmojiItem("😎", accent = Color(0xFF42A5F5)),
        RoomEmojiItem("😊", badgeText = "Thank You", badgeColor = Color(0xFFE53935), accent = Color(0xFFFF8A80)),
        RoomEmojiItem("😉", badgeText = "WelCome", badgeColor = Color(0xFFE53935), accent = Color(0xFFFFD54F)),
        RoomEmojiItem("🥺", badgeText = "GoodBye", badgeColor = Color(0xFFD32F2F), accent = Color(0xFFFFAB91)),
        RoomEmojiItem("🍳", accent = Color(0xFFFFCA28)),
        RoomEmojiItem("🔨", accent = Color(0xFFFF7043)),
        RoomEmojiItem("🛠️", accent = Color(0xFF78909C)),
        RoomEmojiItem("😝", accent = Color(0xFFFF5252)),
        RoomEmojiItem("😭", accent = Color(0xFF40C4FF)),
        RoomEmojiItem("🥰", accent = Color(0xFFFF80AB)),
        RoomEmojiItem("😵‍💫", accent = Color(0xFFFFD54F)),
        RoomEmojiItem("🤬", accent = Color(0xFFFF3D00)),
    ),
    // Page 3 (14 emojis matching Screenshot 3)
    listOf(
        RoomEmojiItem("👎", accent = Color(0xFFFFB74D)),
        RoomEmojiItem("🙄", accent = Color(0xFFFFD54F)),
        RoomEmojiItem("🤣", accent = Color(0xFF29B6F6)),
        RoomEmojiItem("😔", accent = Color(0xFF90A4AE)),
        RoomEmojiItem("🤦", accent = Color(0xFF40C4FF)),
        RoomEmojiItem("😍", accent = Color(0xFFFF1744)),
        RoomEmojiItem("😳", accent = Color(0xFFFF8A65)),
        RoomEmojiItem("🤔", badgeText = "?", badgeColor = Color(0xFFFF9800), accent = Color(0xFFFFD54F)),
        RoomEmojiItem("😰", accent = Color(0xFF4FC3F7)),
        RoomEmojiItem("😱", accent = Color(0xFF7986CB)),
        RoomEmojiItem("🤮", accent = Color(0xFF76FF03)),
        RoomEmojiItem("🥹", accent = Color(0xFFFFD54F)),
        RoomEmojiItem("🕺", accent = Color(0xFF2979FF)),
        RoomEmojiItem("💃", accent = Color(0xFFFF1744)),
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmojiReactionSheet(
    onDismiss: () -> Unit,
    onPick: (String, Color) -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { roomEmojiPages.size })

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xF5110A21),
        dragHandle = { BottomSheetDefaults.DragHandle(color = Color.White.copy(alpha = 0.35f)) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp)
                .padding(bottom = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(228.dp)
                    .testTag("room_emoji_pager"),
            ) { pageIndex ->
                val items = roomEmojiPages[pageIndex]
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceEvenly,
                ) {
                    items.chunked(5).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            rowItems.forEach { item ->
                                Box(
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            val resultLabel = when (item.interactiveKind) {
                                                "SLOT" -> {
                                                    val s1 = Random.nextInt(1, 8)
                                                    val s2 = Random.nextInt(1, 8)
                                                    val s3 = Random.nextInt(1, 8)
                                                    "🎰 $s1-$s2-$s3"
                                                }
                                                "RPS" -> listOf("✊ Rock", "✌️ Scissors", "🖐️ Paper").random()
                                                "COIN" -> if (Random.nextBoolean()) "💛 Heads" else "💛 Tails"
                                                "DICE" -> "🎲 ${Random.nextInt(1, 7)}"
                                                else -> if (item.badgeText != null && item.badgeText.length > 3) {
                                                    "${item.glyph} ${item.badgeText}"
                                                } else {
                                                    item.glyph
                                                }
                                            }
                                            onPick(resultLabel, item.accent)
                                        }
                                        .testTag("emoji_item_${pageIndex}_${item.glyph}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = item.glyph,
                                        fontSize = if (item.badgeText != null) 34.sp else 38.sp,
                                    )
                                    if (item.badgeText != null) {
                                        Surface(
                                            color = item.badgeColor,
                                            shape = RoundedCornerShape(4.dp),
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(bottom = 4.dp)
                                                .border(0.8.dp, Color.White, RoundedCornerShape(4.dp)),
                                        ) {
                                            Text(
                                                text = item.badgeText,
                                                color = Color.White,
                                                fontSize = 7.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                            )
                                        }
                                    }
                                }
                            }
                            repeat(5 - rowItems.size) {
                                Spacer(modifier = Modifier.size(62.dp))
                            }
                        }
                    }
                }
            }

            // 3 Page indicator dots matching Screenshots 1, 2, 3
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(roomEmojiPages.size) { idx ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .size(if (active) 9.dp else 7.dp)
                            .clip(CircleShape)
                            .background(if (active) Color.White else Color.White.copy(alpha = 0.35f)),
                    )
                }
            }
        }
    }
}

@Composable
fun FloatingReactionsOverlay(reactions: List<FloatingReaction>) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val h = maxHeight
        val w = maxWidth
        reactions.forEach { item ->
            key(item.id) {
                val anim = remember { Animatable(0f) }
                LaunchedEffect(Unit) {
                    anim.animateTo(1f, animationSpec = tween(2200, easing = FastOutSlowInEasing))
                }
                val progress = anim.value
                val isShortEmoji = item.label.length <= 4
                Box(
                    modifier = Modifier
                        .offset(x = w * item.xFraction, y = h * (0.76f - progress * 0.50f))
                        .alpha(1f - progress * 0.9f)
                        .clip(CircleShape)
                        .background(if (isShortEmoji) Color.Transparent else item.color.copy(alpha = 0.88f))
                        .padding(horizontal = if (isShortEmoji) 2.dp else 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = item.label,
                        color = Color.White,
                        fontSize = if (isShortEmoji) 38.sp else 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

@Composable
fun LuxuryGiftEffectOverlay(effect: ActiveGiftEffect) {
    val isRide = effect.gift.motionType == "RIDE"
    val isSoar = effect.gift.motionType == "SOAR"
    val isGrand = isRide || isSoar || effect.isCouplePair
    val travel = remember(effect.id) { Animatable(0f) }
    LaunchedEffect(effect.id) {
        travel.animateTo(1f, animationSpec = tween(durationMillis = 2600, easing = FastOutSlowInEasing))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xEE181134))
            .border(
                2.dp,
                Brush.horizontalGradient(listOf(StarGoldBright, effect.gift.accent, StarGold)),
                RoundedCornerShape(24.dp),
            ),
    ) {
        if (isGrand) {
            BundledImage(
                resId = if (effect.gift.effectTag == "DRAGON") R.drawable.img_dragon_event else R.drawable.img_banner_party,
                contentDescription = effect.gift.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(166.dp)
                    .alpha(0.55f),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xCC170E32), Color(0x55170E32), Color(0xCC2C1347))
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Live moving motorcycle / car / animal / bird animation lane!
            if (isRide || isSoar) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                ) {
                    val laneW = maxWidth
                    val xOff = laneW * (-0.12f + travel.value * 0.92f)
                    val yOff = if (isSoar) (14.dp * kotlin.math.sin(travel.value * Math.PI).toFloat()) else (4.dp * kotlin.math.abs(kotlin.math.sin(travel.value * Math.PI * 5).toFloat()))
                    // Glowing speed trail
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxWidth(travel.value.coerceIn(0.05f, 1f))
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(Color.Transparent, effect.gift.accent, StarGoldBright))),
                    )
                    Text(
                        text = effect.gift.emoji,
                        fontSize = 44.sp,
                        modifier = Modifier.offset(x = xOff, y = if (isSoar) -yOff else yOff),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(effect.gift.accent.copy(alpha = 0.25f))
                        .border(1.5.dp, effect.gift.accent, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(effect.gift.emoji, fontSize = 30.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${effect.senderName} → ${effect.recipientName}",
                        color = StarGoldBright,
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = if (effect.isCouplePair) "💞 Couple Paired • ${effect.gift.name}!" else "Sent ${effect.gift.name}!",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    )
                    Text(
                        text = if (effect.luckyWinCoins > 0L) {
                            "🍀 LUCKY x${effect.luckyMultiplier}! +${formatCoins(effect.luckyWinCoins)} BACK"
                        } else {
                            "${formatCoins(effect.totalCoins)} coins"
                        },
                        color = if (effect.luckyWinCoins > 0L) Color(0xFF00E676) else StarCyan,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    )
                }
                Text(
                    text = "x${effect.quantity}",
                    color = StarGoldBright,
                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 28.sp, fontWeight = FontWeight.ExtraBold),
                )
            }
        }
    }
}

/**
 * Floating circular combo repeat button that appears right after sending a gift so users can tap
 * repeatedly to send the exact same gift again without reopening the Gift Box.
 */
@Composable
fun FloatingComboGiftButton(
    gift: GiftItem,
    quantity: Int,
    comboCount: Int,
    secondsLeft: Int,
    maxSeconds: Int = 6,
    onRepeatSend: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = (secondsLeft.toFloat() / maxSeconds.toFloat()).coerceIn(0f, 1f)
    Box(
        modifier = modifier.size(86.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Circular countdown combo button
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(gift.accent.copy(alpha = 0.85f), Color(0xFF1A1038))))
                .clickable(onClick = onRepeatSend)
                .testTag("combo_repeat_gift_button"),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 4.dp.toPx()
                drawArc(
                    color = Color.White.copy(alpha = 0.2f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(stroke),
                )
                drawArc(
                    color = StarGoldBright,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(stroke),
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(gift.emoji, fontSize = 24.sp)
                Text(
                    text = "×$comboCount",
                    color = StarGoldBright,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 11.sp),
                )
                Text(
                    text = "${secondsLeft}s",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                )
            }
        }
        // Small dismiss X badge
        Surface(
            color = Color(0xDD1A1432),
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(22.dp)
                .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                .clickable(onClick = onDismiss),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Close, contentDescription = "Dismiss combo", tint = Color.White, modifier = Modifier.size(13.dp))
            }
        }
    }
}

private data class RoomGameEntry(
    val title: String,
    val subtitle: String,
    val imageRes: Int,
    val accent: Color,
    val overlay: OverlayScreen,
    val testTag: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomGameCenterSheet(
    onDismiss: () -> Unit,
    onSelectGame: (OverlayScreen) -> Unit,
) {
    val games = remember {
        listOf(
            RoomGameEntry(
                title = "Greedy Star",
                subtitle = "Wheel • 20S Auto",
                imageRes = R.drawable.img_greedy_mascot,
                accent = StarGoldBright,
                overlay = OverlayScreen.GREEDY_STAR,
                testTag = "room_game_greedy_star",
            ),
            RoomGameEntry(
                title = "FruitParty2",
                subtitle = "Jackpot • 2X/3X",
                imageRes = R.drawable.img_fruit_party,
                accent = StarMint,
                overlay = OverlayScreen.FRUIT_PARTY,
                testTag = "room_game_fruit_party",
            ),
            RoomGameEntry(
                title = "Dragon vs Tiger",
                subtitle = "x3 • Tie x45 • x3",
                imageRes = R.drawable.img_dragon_tiger,
                accent = StarCoral,
                overlay = OverlayScreen.DRAGON_TIGER,
                testTag = "room_game_dragon_tiger",
            ),
            RoomGameEntry(
                title = "Luck77",
                subtitle = "🍉 x2 • 77 x8 • 🍒 x2",
                imageRes = R.drawable.img_lucky_wheel,
                accent = Color(0xFFFFB74D),
                overlay = OverlayScreen.LUCKY_WHEEL,
                testTag = "room_game_lucky_wheel",
            ),
            RoomGameEntry(
                title = "Greedy Elephant",
                subtitle = "Food x50 • 1K–5M",
                imageRes = R.drawable.img_greedy_elephant_1798618793645,
                accent = Color(0xFF66BB6A),
                overlay = OverlayScreen.GREEDY_ELEPHANT,
                testTag = "room_game_greedy_elephant",
            ),
            RoomGameEntry(
                title = "Roulette",
                subtitle = "0 x36 • Red/Black",
                imageRes = R.drawable.img_lucky_wheel,
                accent = Color(0xFF69F0AE),
                overlay = OverlayScreen.ROULETTE,
                testTag = "room_game_roulette",
            ),
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0E1328),
        dragHandle = { BottomSheetDefaults.DragHandle(color = Color.White.copy(alpha = 0.35f)) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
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
                    Icon(
                        imageVector = Icons.Rounded.SportsEsports,
                        contentDescription = null,
                        tint = StarGoldBright,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = "Game Center",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = StarGoldBright.copy(alpha = 0.16f),
                    modifier = Modifier.border(1.dp, StarGoldBright.copy(alpha = 0.65f), RoundedCornerShape(50)),
                ) {
                    Text(
                        text = "20S • AUTO",
                        color = StarGoldBright,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            games.chunked(2).forEach { rowGames ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rowGames.forEach { game ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF1A2246), Color(0xFF10152B)),
                                    ),
                                )
                                .border(1.4.dp, game.accent.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                                .clickable { onSelectGame(game.overlay) }
                                .padding(10.dp)
                                .testTag(game.testTag),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            if (game.overlay == OverlayScreen.LUCKY_WHEEL) {
                                Luck77EmblemLogo(size = 62.dp)
                            } else {
                                BundledImage(
                                    resId = game.imageRes,
                                    contentDescription = game.title,
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(1.5.dp, game.accent, RoundedCornerShape(14.dp)),
                                )
                            }
                            Text(
                                text = game.title,
                                color = Color.White,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                            )
                            Text(
                                text = game.subtitle,
                                color = game.accent,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                            )
                        }
                    }
                    if (rowGames.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

