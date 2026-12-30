package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.CountryUtils
import com.example.viewmodel.StarPartyUiState
import com.example.viewmodel.formatCoins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveRoomScreen(
    state: StarPartyUiState,
    onCloseRoom: () -> Unit,
    onCloseBoard: () -> Unit,
    onOpenOverlay: (OverlayScreen) -> Unit,
    onToggleFollow: (String) -> Unit,
    onToggleBoss: () -> Unit,
    onTogglePk: () -> Unit,
    onToggleMic: (Boolean) -> Unit,
    onTakeMic: (Int) -> Unit,
    onLeaveMic: (Int) -> Unit,
    onToggleLockMic: (Int) -> Unit,
    onInviteMic: (Int) -> Unit,
    onSelectChatTab: (Int) -> Unit,
    onSendMessage: (String) -> Unit,
    onSendGift: (GiftItem, Int, Int) -> Unit,
    onEmitReaction: (String, Color) -> Unit,
    onAddFreeCoins: (Long, String) -> Unit,
    onShareToast: (String) -> Unit,
    onClaimRocketXp: (GlobalRocketLaunch) -> Unit = {},
    onDismissRocketXp: () -> Unit = {},
    onUpdateBoardSettings: (title: String, announcement: String, coverImageUri: String, isLocked: Boolean, lockPin: String, allMicMuted: Boolean) -> Unit = { _, _, _, _, _, _ -> },
    onToggleRoomLock: () -> Unit = {},
    onToggleAllMicMute: () -> Unit = {},
    onToggleParticipantMicMute: (Int) -> Unit = {},
    onGrantAdmin: (uid: String, name: String) -> Unit = { _, _ -> },
    onRevokeAdmin: (uid: String, name: String) -> Unit = { _, _ -> },
    onKickUser: (uid: String, name: String, seatIndex: Int?) -> Unit = { _, _, _ -> },
    onUnkickUser: (uid: String, name: String) -> Unit = { _, _ -> },
    onOpenUserProfile: (authUid: String, name: String, initials: String, color: Color, level: Int, frame: FrameStyle, countryCode: String, displayId: String, avatarUri: String, announcement: String, seatIdx: Int?) -> Unit = { _, _, _, _, _, _, _, _, _, _, _ -> },
    onCloseUserProfile: () -> Unit = {},
    onBlockUser: (uid: String, name: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    BackHandler { onCloseRoom() }

    val room = state.currentRoom ?: return
    val isHost = room.hostUid == state.currentUserId
    val isModerator = isHost || room.adminUids.contains(state.currentUserId)
    val context = LocalContext.current
    var selectedSeatForSheet by remember { mutableStateOf<MicSeat?>(null) }
    var showGiftSheet by remember { mutableStateOf(false) }
    var showEmojiSheet by remember { mutableStateOf(false) }
    var showRocketSheet by remember { mutableStateOf(false) }
    var showGamesSheet by remember { mutableStateOf(false) }
    var showMoreOptionsSheet by remember { mutableStateOf(false) }
    var showBoardSettingsSheet by remember { mutableStateOf(false) }
    var boardSettingsInitialTab by remember { mutableIntStateOf(0) }
    var showChatInput by remember { mutableStateOf(false) }
    var showCloseBoardDialog by remember { mutableStateOf(false) }
    var draftMessage by remember { mutableStateOf("") }
    // Floating circular Combo Repeat state
    var lastComboGift by remember { mutableStateOf<Triple<GiftItem, Int, Int>?>(null) }
    var comboStreak by remember { mutableIntStateOf(0) }
    var comboSecondsLeft by remember { mutableIntStateOf(0) }

    LaunchedEffect(comboSecondsLeft, lastComboGift) {
        if (lastComboGift != null && comboSecondsLeft > 0) {
            kotlinx.coroutines.delay(1000L)
            if (comboSecondsLeft <= 1) {
                lastComboGift = null
                comboStreak = 0
                comboSecondsLeft = 0
            } else {
                comboSecondsLeft -= 1
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        onToggleMic(granted)
    }

    val listState = rememberLazyListState()
    LaunchedEffect(state.roomMessages.size) {
        if (state.roomMessages.isNotEmpty()) {
            listState.animateScrollToItem(state.roomMessages.lastIndex)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StageMidnight),
    ) {
        // Stage background art (custom room cover image if uploaded by host)
        if (room.coverImageUri.isNotBlank()) {
            AsyncImage(
                model = room.coverImageUri,
                contentDescription = "Room stage background",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            BundledImage(
                resId = R.drawable.img_room_stage_bg,
                contentDescription = "Voice room stage",
                modifier = Modifier.fillMaxSize(),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x880B081B), Color(0x55140E2E), Color(0xCC0A0716))
                    )
                )
        )

        // Subtle ambient golden stardust particles
        val starTransition = rememberInfiniteTransition(label = "stardust")
        val drift by starTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
            label = "drift",
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val seeds = listOf(
                0.12f to 0.14f, 0.28f to 0.32f, 0.65f to 0.18f,
                0.88f to 0.26f, 0.44f to 0.46f, 0.78f to 0.58f, 0.19f to 0.64f,
            )
            seeds.forEachIndexed { idx, (xf, yf) ->
                val yPos = ((yf - drift + 1f) % 1f) * size.height
                drawCircle(
                    color = StarGoldBright.copy(alpha = if (idx % 2 == 0) 0.45f else 0.28f),
                    radius = (if (idx % 2 == 0) 2.6f else 1.8f).dp.toPx(),
                    center = Offset(xf * size.width, yPos),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            // Top bar: Room identity + Follow + Share + Exit
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x8816112C))
                        .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(50))
                        .padding(start = 4.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(room.hostColor)
                            .clickable {
                                onOpenUserProfile(
                                    room.hostUid,
                                    room.hostName,
                                    room.hostInitials,
                                    room.hostColor,
                                    room.hostLevel,
                                    FrameStyle.GOLDEN_CROWN,
                                    room.countryCode,
                                    "",
                                    "",
                                    room.announcement,
                                    0,
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (room.coverImageUri.isNotBlank()) {
                            AsyncImage(
                                model = room.coverImageUri,
                                contentDescription = room.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Text(room.hostInitials, color = Color.White, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (room.isLocked) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Room locked",
                                    tint = StarGoldBright,
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                            Text(
                                text = room.title,
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = "${CountryUtils.flagEmoji(room.countryCode)} ${room.countryName} • ID:${room.uid}",
                            color = StageTextSecondary,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(if (room.isFollowed) StarMint else StarCoral)
                            .clickable { onToggleFollow(room.id) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (room.isFollowed) Icons.Rounded.Favorite else Icons.Rounded.Add,
                            contentDescription = "Follow board",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                IconButton(
                    onClick = { onShareToast("Board invite link copied! (ID:${room.uid})") },
                    modifier = Modifier.testTag("room_share_button"),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share board", tint = Color.White)
                }

                if (isHost) {
                    IconButton(
                        onClick = { showCloseBoardDialog = true },
                        modifier = Modifier.testTag("room_close_board_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PowerSettingsNew,
                            contentDescription = "Close board",
                            tint = Color(0xFFFF8A80),
                        )
                    }
                }

                IconButton(
                    onClick = onCloseRoom,
                    modifier = Modifier.testTag("room_exit_button"),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = "Leave board", tint = Color.White)
                }
            }

            // Secondary Status Row: Trophy Rank + BOSS Toggle + PK Button + Viewer Count
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    onClick = { onOpenOverlay(OverlayScreen.LEADERBOARD) },
                    color = Color(0x88241C3C),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(0.8.dp, StarGold.copy(alpha = 0.5f), RoundedCornerShape(50)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = StarGoldBright, modifier = Modifier.size(14.dp))
                        Text(room.trophyPoints, color = StarGoldBright, style = MaterialTheme.typography.labelSmall)
                    }
                }

                // BOSS Toggle chip
                Surface(
                    onClick = onToggleBoss,
                    color = if (state.showBossInRoom) StarCoral.copy(alpha = 0.85f) else Color(0x771E1733),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("room_boss_toggle"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                        Text("BOSS", color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                }

                // PK Mode toggle
                Surface(
                    onClick = onTogglePk,
                    color = Color.Transparent,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (state.isPkMode) Brush.horizontalGradient(listOf(PkRedStart, PkBlueStart))
                            else Brush.horizontalGradient(listOf(Color(0x883A2850), Color(0x88251E42)))
                        )
                        .testTag("room_pk_toggle"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = StarGoldBright, modifier = Modifier.size(14.dp))
                        Text(if (state.isPkMode) "PK ON" else "PK", color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Viewer count pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x881A142E))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Rounded.Person, contentDescription = "Viewers", tint = StageTextSecondary, modifier = Modifier.size(14.dp))
                    Text(room.viewerCount.toString(), color = Color.White, style = MaterialTheme.typography.labelSmall)
                }
            }

            // Room Announcement Banner (if set by host)
            if (room.announcement.isNotBlank()) {
                Surface(
                    onClick = {
                        boardSettingsInitialTab = 0
                        showBoardSettingsSheet = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0x88241448),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 3.dp)
                        .border(0.8.dp, StarGoldBright.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Rounded.Campaign, contentDescription = null, tint = StarGoldBright, modifier = Modifier.size(15.dp))
                        Text(
                            text = room.announcement,
                            color = Color(0xFFFFF4DC),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Optional BOSS mini-banner when toggled on
            AnimatedVisibility(visible = state.showBossInRoom) {
                Surface(
                    onClick = { onOpenOverlay(OverlayScreen.EVENTS) },
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xCC4A1019),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .border(1.dp, StarGold.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = StarGoldBright)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Dragon Raid Event • ${(state.dragonProgress * 100).toInt()}%", color = Color.White, style = MaterialTheme.typography.labelMedium)
                            LinearProgressIndicator(
                                progress = { state.dragonProgress },
                                color = StarGold,
                                trackColor = Color.White.copy(alpha = 0.25f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50)),
                            )
                        }
                        Text("GO", color = StarGoldBright, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // PK Tug-of-War Score Bar
            AnimatedVisibility(visible = state.isPkMode) {
                PkScoreBanner(
                    redScore = state.pkRedScore,
                    blueScore = state.pkBlueScore,
                    secondsLeft = state.pkSecondsLeft,
                )
            }

            // Host Seat (center top)
            val hostSeat = room.seats.firstOrNull { it.index == 0 }
            if (hostSeat != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    MicSeatCell(
                        seat = hostSeat,
                        isHost = true,
                        teamColor = null,
                        onClick = { selectedSeatForSheet = hostSeat },
                    )
                }
            }

            // 8 Party Mic Seats (2 rows x 4 columns)
            val partySeats = room.seats.filter { it.index in 1..8 }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (rowIdx in 0..1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        for (colIdx in 0..3) {
                            val seatIdx = rowIdx * 4 + colIdx
                            val seat = partySeats.getOrNull(seatIdx)
                            if (seat != null) {
                                val teamColor = if (state.isPkMode) {
                                    if (colIdx < 2) PkRedStart else PkBlueStart
                                } else null
                                MicSeatCell(
                                    seat = seat,
                                    isHost = false,
                                    teamColor = teamColor,
                                    onClick = { selectedSeatForSheet = seat },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            // All / Chat Filter Tabs + Live Feed
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RoomFeedTab("All", state.roomChatTab == 0) { onSelectChatTab(0) }
                RoomFeedTab("Chat", state.roomChatTab == 1) { onSelectChatTab(1) }
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    onClick = { showGamesSheet = true },
                    shape = RoundedCornerShape(50),
                    color = Color(0xBB192954),
                    modifier = Modifier.border(1.dp, StarGold, RoundedCornerShape(50)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = StarGoldBright, modifier = Modifier.size(13.dp))
                        Text("Games", color = StarGoldBright, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            val displayedMessages = state.roomMessages.filter {
                if (state.roomChatTab == 1) it.kind != ChatKind.GIFT_WIN else true
            }
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (displayedMessages.isEmpty()) {
                    item {
                        SystemMessageRow("Live board is open from ${room.countryName}! Say hello or take a mic seat.")
                    }
                } else {
                    items(displayedMessages, key = { it.id }) { msg ->
                        when (msg.kind) {
                            ChatKind.GIFT_WIN -> GiftWinBannerRow(msg)
                            ChatKind.SYSTEM -> SystemMessageRow(msg.text)
                            ChatKind.CHAT -> ChatMessageRow(
                                msg = msg,
                                onClickSender = {
                                    onOpenUserProfile(
                                        msg.senderUid,
                                        msg.senderName,
                                        msg.senderInitials,
                                        msg.senderColor,
                                        msg.level,
                                        FrameStyle.GOLDEN_CROWN,
                                        room.countryCode,
                                        msg.senderDisplayId,
                                        msg.senderAvatarUri,
                                        "",
                                        null,
                                    )
                                },
                            )
                        }
                    }
                }
            }

            // Bottom Task Bar matching reference screenshot
            Surface(
                onClick = { onOpenOverlay(OverlayScreen.EVENTS) },
                color = Color(0x991C1630),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Complete party quests to get energy rewards",
                        color = StageTextPrimary,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Icon(
                        imageVector = Icons.Rounded.ArrowForward,
                        contentDescription = "Open quests",
                        tint = StarGoldBright,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            // Chat Input Bar (toggles on demand)
            AnimatedVisibility(visible = showChatInput) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xDD140E2A))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = draftMessage,
                        onValueChange = { draftMessage = it },
                        placeholder = { Text("Say hi to the room...", color = StageTextSecondary) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = StarMint,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
                        ),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("room_chat_input"),
                    )
                    IconButton(
                        onClick = {
                            onSendMessage(draftMessage)
                            draftMessage = ""
                            showChatInput = false
                        },
                        modifier = Modifier.testTag("room_chat_send"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = StarMint)
                    }
                }
            }

            // Bottom Toolbar Row: Chat | Mic | Emoji | Center Gift | Greedy Game | More
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                ToolbarIconCircle(
                    icon = Icons.Rounded.ChatBubbleOutline,
                    contentDescription = "Chat message",
                    onClick = { showChatInput = !showChatInput },
                    testTag = "room_toolbar_chat",
                )
                ToolbarIconCircle(
                    icon = if (state.isMicMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                    contentDescription = if (state.isMicMuted) "Unmute microphone" else "Mute microphone",
                    tint = if (state.isMicMuted) Color.White else StarMint,
                    onClick = {
                        if (state.isMicMuted) {
                            val granted = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) onToggleMic(true)
                            else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        } else {
                            onToggleMic(true)
                        }
                    },
                    testTag = "room_toolbar_mic",
                )
                ToolbarIconCircle(
                    icon = Icons.Rounded.SentimentSatisfiedAlt,
                    contentDescription = "Emoji reactions",
                    onClick = { showEmojiSheet = true },
                    testTag = "room_toolbar_emoji",
                )

                // Prominent center Gift button
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(Color(0xFFFFF59D), StarMint, StarTeal)))
                        .border(2.dp, StarGoldBright, CircleShape)
                        .clickable { showGiftSheet = true }
                        .testTag("room_toolbar_gift"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = "Send Gift",
                        tint = Color(0xFF17262A),
                        modifier = Modifier.size(28.dp),
                    )
                }

                ToolbarIconCircle(
                    icon = Icons.Rounded.SportsEsports,
                    contentDescription = "Room Game Center",
                    tint = Color(0xFF9C7AFF),
                    onClick = { showGamesSheet = true },
                    testTag = "room_toolbar_games",
                )
                ToolbarIconCircle(
                    icon = Icons.Rounded.GridView,
                    contentDescription = "Board Options & Settings",
                    onClick = { showMoreOptionsSheet = true },
                    testTag = "room_toolbar_more",
                )
            }
        }

        // Floating Rocket Logo Button on right side above the 4-dot button
        RoomRocketButton(
            rocket = state.roomRocket,
            onClick = { showRocketSheet = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(end = 10.dp, bottom = 106.dp),
        )

        // Floating Circular Combo Repeat Button (appears after sending a gift!)
        val combo = lastComboGift
        AnimatedVisibility(
            visible = combo != null && comboSecondsLeft > 0,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(end = 82.dp, bottom = 92.dp),
        ) {
            if (combo != null) {
                FloatingComboGiftButton(
                    gift = combo.first,
                    quantity = combo.second,
                    comboCount = comboStreak,
                    secondsLeft = comboSecondsLeft,
                    onRepeatSend = {
                        onSendGift(combo.first, combo.second, combo.third)
                        comboStreak += 1
                        comboSecondsLeft = 6
                    },
                    onDismiss = {
                        lastComboGift = null
                        comboStreak = 0
                        comboSecondsLeft = 0
                    },
                )
            }
        }

        // Floating Emoji Reactions layer
        FloatingReactionsOverlay(reactions = state.floatingReactions)

        // Epic Animated Gift Banner & Luxury Yacht Overlay
        AnimatedVisibility(
            visible = state.activeGiftEffect != null,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 },
            modifier = Modifier.align(Alignment.Center),
        ) {
            state.activeGiftEffect?.let { effect ->
                LuxuryGiftEffectOverlay(effect = effect)
            }
        }

        // Full-Screen Rocket Launch & Golden Burst Animation Overlay
        AnimatedVisibility(
            visible = state.roomRocket.showLaunchBanner && state.roomRocket.lastLaunchedLevel != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            RocketBurstAnimationOverlay(
                launchedLevel = state.roomRocket.lastLaunchedLevel ?: 1,
                nextLevel = state.roomRocket.activeLevel,
            )
        }

        // Interactive Top 3 XP Catcher Drop Card inside the Room
        val xpDrop = state.roomXpDropLaunch
        AnimatedVisibility(
            visible = xpDrop != null && !state.roomRocket.showLaunchBanner,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 174.dp),
        ) {
            if (xpDrop != null) {
                RocketXpDropCard(
                    launch = xpDrop,
                    currentUserId = state.currentUserId,
                    onClaim = { onClaimRocketXp(xpDrop) },
                    onDismiss = onDismissRocketXp,
                )
            }
        }

        // Top-of-Board Game Winning Lead Banner
        val winBanner = state.activeGameWinBanner
        AnimatedVisibility(
            visible = winBanner != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 64.dp, start = 12.dp, end = 12.dp),
        ) {
            if (winBanner != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xEB4A148C), Color(0xEB8E24AA), Color(0xEBD84315)),
                            ),
                        )
                        .border(1.5.dp, StarGoldBright, RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("room_game_win_banner"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("🏆", fontSize = 18.sp)
                    Text(
                        text = "${winBanner.playerName} won +${formatCoins(winBanner.winAmount)} in ${winBanner.gameName}!",
                        color = StarGoldBright,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }

    // Mic Action Sheet (with Open Profile for occupied seats!)
    selectedSeatForSheet?.let { seat ->
        val occ = seat.occupant
        MicSeatActionSheet(
            seat = seat,
            onDismiss = { selectedSeatForSheet = null },
            onOpenProfile = if (occ != null) {
                {
                    onOpenUserProfile(
                        occ.id,
                        occ.name,
                        occ.initials,
                        occ.avatarColor,
                        occ.level,
                        occ.frame,
                        occ.countryCode,
                        occ.displayId,
                        occ.avatarUri,
                        occ.announcement,
                        seat.index,
                    )
                    selectedSeatForSheet = null
                }
            } else null,
            onInvite = {
                onInviteMic(seat.index)
                selectedSeatForSheet = null
            },
            onToggleLock = {
                onToggleLockMic(seat.index)
                selectedSeatForSheet = null
            },
            onTakeOrLeave = {
                if (seat.isUserSeated) onLeaveMic(seat.index)
                else onTakeMic(seat.index)
                selectedSeatForSheet = null
            },
        )
    }

    // 4-Dot Board Options Sheet
    if (showMoreOptionsSheet) {
        RoomMoreOptionsSheet(
            room = room,
            isPkActive = state.isPkMode,
            onDismiss = { showMoreOptionsSheet = false },
            onOpenBoardSettings = { tab ->
                boardSettingsInitialTab = tab
                showBoardSettingsSheet = true
            },
            onToggleLock = onToggleRoomLock,
            onToggleAllMicMute = onToggleAllMicMute,
            onTogglePk = onTogglePk,
            onOpenEvents = { onOpenOverlay(OverlayScreen.EVENTS) },
            onOpenSvip = { onOpenOverlay(OverlayScreen.SVIP) },
            onShare = { onShareToast("Board invite link copied! (ID:${room.uid})") },
        )
    }

    // Full Board Settings & Admin/Kick Log Sheet
    if (showBoardSettingsSheet) {
        BoardSettingsSheet(
            room = room,
            initialTab = boardSettingsInitialTab,
            adminNames = state.roomAdminNamesByBoard[room.id] ?: emptyMap(),
            kickedNames = state.roomKickedNamesByBoard[room.id] ?: emptyMap(),
            actionLogs = state.roomActionLogsByBoard[room.id] ?: emptyList(),
            onDismiss = { showBoardSettingsSheet = false },
            onSaveSettings = onUpdateBoardSettings,
            onRevokeAdmin = onRevokeAdmin,
            onUnkick = onUnkickUser,
        )
    }

    // Open Profile Action Card & Full Viewer Sheet
    state.inspectedUser?.let { profile ->
        UserProfileViewerSheet(
            profile = profile,
            canModerate = isModerator,
            isTargetAdmin = room.adminUids.contains(profile.authUid),
            isTargetHost = (profile.authUid == room.hostUid),
            currentUserEquippedMedalIds = state.equippedMedalIds,
            onDismiss = onCloseUserProfile,
            onSendGift = { showGiftSheet = true },
            onToggleMuteSeat = profile.fromSeatIndex?.let { seatIdx ->
                { onToggleParticipantMicMute(seatIdx) }
            },
            onToggleAdmin = {
                if (room.adminUids.contains(profile.authUid)) {
                    onRevokeAdmin(profile.authUid, profile.name)
                } else {
                    onGrantAdmin(profile.authUid, profile.name)
                }
            },
            onKick = { onKickUser(profile.authUid, profile.name, profile.fromSeatIndex) },
            onBlock = { onBlockUser(profile.authUid, profile.name) },
            onCopyId = { id -> onShareToast("ID $id copied!") },
        )
    }

    // Gift Tray Sheet
    if (showGiftSheet) {
        GiftTraySheet(
            coins = state.user.coins,
            seats = room.seats,
            isAdmin = state.isAdmin,
            onDismiss = { showGiftSheet = false },
            onSend = { gift, qty, seatIdx ->
                onSendGift(gift, qty, seatIdx)
                showGiftSheet = false
                lastComboGift = Triple(gift, qty, seatIdx)
                comboStreak = 1
                comboSecondsLeft = 6
            },
            onQuickRefill = { onAddFreeCoins(50_000L, "Admin Refill") },
        )
    }

    // Emoji Reaction Sheet
    if (showEmojiSheet) {
        EmojiReactionSheet(
            onDismiss = { showEmojiSheet = false },
            onPick = { label, color ->
                onEmitReaction(label, color)
                showEmojiSheet = false
            },
        )
    }

    // Room Rocket System Sheet (5 rockets: 2M -> 4M -> 6M -> 8M -> 10M)
    if (showRocketSheet) {
        RocketSystemSheet(
            rocket = state.roomRocket,
            onDismiss = { showRocketSheet = false },
            onSendGiftClick = {
                showRocketSheet = false
                showGiftSheet = true
            },
        )
    }

    // Room Game Center Sheet (all 4 games)
    if (showGamesSheet) {
        RoomGameCenterSheet(
            onDismiss = { showGamesSheet = false },
            onSelectGame = { overlay ->
                showGamesSheet = false
                onOpenOverlay(overlay)
            },
        )
    }

    if (showCloseBoardDialog) {
        AlertDialog(
            onDismissRequest = { showCloseBoardDialog = false },
            title = { Text("Close Live Board?") },
            text = { Text("This will end your live board and remove it from the public list.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCloseBoardDialog = false
                        onCloseBoard()
                    },
                    modifier = Modifier.testTag("confirm_close_board_button"),
                ) {
                    Text("Close Board", color = StarCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCloseBoardDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun PkScoreBanner(
    redScore: Long,
    blueScore: Long,
    secondsLeft: Int,
) {
    val total = (redScore + blueScore).coerceAtLeast(1L)
    val redFraction = (redScore.toFloat() / total.toFloat()).coerceIn(0.15f, 0.85f)
    val mins = secondsLeft / 60
    val secs = secondsLeft % 60

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .clip(RoundedCornerShape(50))
                .background(PkBlueStart)
                .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(50)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(redFraction)
                    .background(Brush.horizontalGradient(listOf(PkRedStart, PkRedEnd))),
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(formatCoins(redScore), color = Color.White, style = MaterialTheme.typography.labelSmall)
                Surface(
                    color = Color(0xCC120B26),
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = "PK  %d:%02d".format(mins, secs),
                        color = StarGoldBright,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
                Text(formatCoins(blueScore), color = Color.White, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun MicSeatCell(
    seat: MicSeat,
    isHost: Boolean,
    teamColor: Color?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val occupant = seat.occupant
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
            .testTag("mic_seat_${seat.index}"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            if (occupant != null) {
                PartyAvatarWithFrame(
                    initials = occupant.initials,
                    avatarColor = occupant.avatarColor,
                    frameStyle = occupant.frame,
                    size = if (isHost) 60.dp else 50.dp,
                    isSpeaking = occupant.isSpeaking && !occupant.isMuted,
                    showWings = isHost,
                    showCrown = isHost,
                    avatarUri = occupant.avatarUri.ifBlank { null },
                )
                if (occupant.isMuted) {
                    Box(
                        modifier = Modifier
                            .offset(x = (-6).dp, y = (-6).dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE68A00))
                            .border(1.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MicOff,
                            contentDescription = "Muted",
                            tint = Color.White,
                            modifier = Modifier.size(11.dp),
                        )
                    }
                }
            } else {
                // Empty sofa / locked seat matching screenshot 6
                val ringColor = teamColor ?: Color(0xFF9CCC65)
                Box(
                    modifier = Modifier
                        .size(if (isHost) 64.dp else 54.dp)
                        .clip(CircleShape)
                        .background(
                            if (teamColor != null) teamColor.copy(alpha = 0.25f) else Color(0xFF282616)
                        )
                        .border(2.dp, ringColor.copy(alpha = 0.78f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (seat.isLocked) Icons.Rounded.Lock else Icons.Rounded.Chair,
                        contentDescription = if (seat.isLocked) "Locked seat" else "Empty seat",
                        tint = if (seat.isLocked) StarGoldBright else Color(0xFFFFD54F),
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = occupant?.name ?: if (isHost) "Host" else "No.${seat.index}",
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = null,
                tint = teamColor ?: StarCoral,
                modifier = Modifier.size(9.dp),
            )
            Text(
                text = (occupant?.hearts ?: 0).toString(),
                color = StageTextSecondary,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            )
        }
    }
}

@Composable
private fun RoomFeedTab(title: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            color = if (selected) Color.White else StageTextSecondary,
            style = MaterialTheme.typography.titleSmall,
        )
        Box(
            modifier = Modifier
                .width(if (selected) 20.dp else 0.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(if (selected) StarMint else Color.Transparent),
        )
    }
}

@Composable
private fun GiftWinBannerRow(msg: RoomMessage) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xAA293D7A), Color(0xAA6A3EA1), Color(0x9930264C))
                )
            )
            .border(1.dp, StarGoldBright.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(msg.senderColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(msg.senderInitials.take(1), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = msg.senderName,
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                    )
                    if (msg.isHighest) {
                        Surface(color = Color(0xFF4A2E00), shape = RoundedCornerShape(4.dp)) {
                            Text(
                                text = "Pro",
                                color = StarGoldBright,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                            )
                        }
                    }
                }
                Text(
                    text = "Won a total of ${msg.coinAmount ?: "0"} ${msg.text}",
                    color = StarGoldBright,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = msg.highlightMultiplier ?: "x1",
                    color = StarGoldBright,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                )
                if (msg.isHighest) {
                    Text(
                        text = "Highest",
                        color = Color(0xFFFFF59D),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SystemMessageRow(text: String) {
    Surface(
        color = Color(0x6616112C),
        shape = RoundedCornerShape(10.dp),
    ) {
        Text(
            text = text,
            color = StarCyan,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun ChatMessageRow(
    msg: RoomMessage,
    onClickSender: () -> Unit = {},
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x6616112C))
            .clickable(onClick = onClickSender)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        LevelBadge(level = msg.level)
        Text(
            text = "${msg.senderName}: ",
            color = StarGoldBright,
            style = MaterialTheme.typography.labelMedium,
        )
        Text(
            text = msg.text,
            color = Color.White,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun ToolbarIconCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color = Color.White,
    onClick: () -> Unit,
    testTag: String,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.testTag(testTag),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0x99241D3C))
                .border(0.8.dp, Color.White.copy(alpha = 0.22f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(21.dp),
            )
        }
    }
}
