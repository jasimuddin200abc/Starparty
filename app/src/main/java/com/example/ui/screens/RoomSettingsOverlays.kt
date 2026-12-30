package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.RoomActionLogEntry
import com.example.model.VoiceRoom
import com.example.ui.theme.*
import com.example.util.LocalImageHelper
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class RoomMenuAction(
    val icon: ImageVector,
    val label: String,
    val tint: Color,
    val tag: String,
    val onClick: () -> Unit,
)

/**
 * Voice room 4-dot ("GridView") More Options menu sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomMoreOptionsSheet(
    room: VoiceRoom,
    isPkActive: Boolean,
    onDismiss: () -> Unit,
    onOpenBoardSettings: (initialTab: Int) -> Unit,
    onToggleLock: () -> Unit,
    onToggleAllMicMute: () -> Unit,
    onTogglePk: () -> Unit,
    onOpenEvents: () -> Unit,
    onOpenSvip: () -> Unit,
    onShare: () -> Unit,
) {
    val actions = listOf(
        RoomMenuAction(Icons.Rounded.Settings, "Board Setting", Color(0xFF40C4FF), "room_menu_settings") {
            onDismiss(); onOpenBoardSettings(0)
        },
        RoomMenuAction(Icons.Rounded.Campaign, "Announcement", Color(0xFFFFD54F), "room_menu_announcement") {
            onDismiss(); onOpenBoardSettings(0)
        },
        RoomMenuAction(Icons.Rounded.AdminPanelSettings, "Admin & Kick", Color(0xFFBA68C8), "room_menu_admin_kick") {
            onDismiss(); onOpenBoardSettings(1)
        },
        RoomMenuAction(
            icon = if (room.isLocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
            label = if (room.isLocked) "Unlock Room" else "Lock Room",
            tint = if (room.isLocked) Color(0xFFFF8A80) else StarMint,
            tag = "room_menu_lock",
        ) {
            onToggleLock(); onDismiss()
        },
        RoomMenuAction(
            icon = if (room.allMicMuted) Icons.Rounded.Mic else Icons.Rounded.MicOff,
            label = if (room.allMicMuted) "Unmute All" else "Mute All Mic",
            tint = if (room.allMicMuted) StarMint else Color(0xFFFFB74D),
            tag = "room_menu_mic_all",
        ) {
            onToggleAllMicMute(); onDismiss()
        },
        RoomMenuAction(Icons.Rounded.Image, "Photo & Name", Color(0xFF4DD0E1), "room_menu_photo_name") {
            onDismiss(); onOpenBoardSettings(0)
        },
        RoomMenuAction(Icons.Rounded.Bolt, if (isPkActive) "PK Stop" else "PK Mode", Color(0xFFFF5252), "room_menu_pk") {
            onTogglePk(); onDismiss()
        },
        RoomMenuAction(Icons.Rounded.LocalFireDepartment, "Boss Event", Color(0xFFFF7043), "room_menu_events") {
            onDismiss(); onOpenEvents()
        },
        RoomMenuAction(Icons.Rounded.WorkspacePremium, "SVIP", Color(0xFFFFD740), "room_menu_svip") {
            onDismiss(); onOpenSvip()
        },
        RoomMenuAction(Icons.Rounded.Share, "Share", Color(0xFF81C784), "room_menu_share") {
            onShare(); onDismiss()
        },
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1A1230),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 26.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Board Options",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                )
                Text(
                    text = "ID: ${room.uid}",
                    color = StarGoldBright,
                    style = MaterialTheme.typography.labelMedium,
                )
            }

            // 4-column grid matching voice room more-options layout
            actions.chunked(4).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                ) {
                    rowItems.forEach { item ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = item.onClick)
                                .padding(vertical = 8.dp, horizontal = 2.dp)
                                .testTag(item.tag),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(item.tint.copy(alpha = 0.18f))
                                    .border(1.dp, item.tint.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    tint = item.tint,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Text(
                                text = item.label,
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                textAlign = TextAlign.Center,
                                lineHeight = 13.sp,
                            )
                        }
                    }
                    repeat(4 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/**
 * Full Board Settings Sheet:
 * Tab 0 (Settings): Room Cover Photo, Room Name, Announcement, Lock Room + PIN, Global Mic Mute
 * Tab 1 (Members & Logs): Admins list, Kicked Users list (with Unkick), and full Action History Log
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BoardSettingsSheet(
    room: VoiceRoom,
    initialTab: Int,
    adminNames: Map<String, String>,
    kickedNames: Map<String, String>,
    actionLogs: List<RoomActionLogEntry>,
    onDismiss: () -> Unit,
    onSaveSettings: (title: String, announcement: String, coverImageUri: String, isLocked: Boolean, lockPin: String, allMicMuted: Boolean) -> Unit,
    onRevokeAdmin: (uid: String, name: String) -> Unit,
    onUnkick: (uid: String, name: String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    var title by remember(room.title) { mutableStateOf(room.title) }
    var announcement by remember(room.announcement) { mutableStateOf(room.announcement) }
    var coverUri by remember(room.coverImageUri) { mutableStateOf(room.coverImageUri) }
    var isLocked by remember(room.isLocked) { mutableStateOf(room.isLocked) }
    var lockPin by remember(room.lockPin) { mutableStateOf(room.lockPin) }
    var allMicMuted by remember(room.allMicMuted) { mutableStateOf(room.allMicMuted) }
    var isCopying by remember { mutableStateOf(false) }

    val coverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isCopying = true
                val saved = LocalImageHelper.copyPickedImageToInternal(context, uri, "room_${room.id}")
                if (saved != null) coverUri = saved
                isCopying = false
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .padding(horizontal = 18.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Board Settings",
                color = StarInk,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            )

            // Tab Switcher: Settings | Admin, Kick & Logs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(StarSurfaceLight)
                    .padding(4.dp),
            ) {
                listOf(0 to "Room Settings", 1 to "Admin & Kick Log").forEach { (idx, label) ->
                    val selected = activeTab == idx
                    Surface(
                        onClick = { activeTab = idx },
                        color = if (selected) StarMint else Color.Transparent,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                            Text(
                                text = label,
                                color = if (selected) Color(0xFF072B22) else StarInkMuted,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (activeTab == 0) {
                    // Room Cover Picture Picker
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(StarSurfaceLight)
                            .clickable {
                                coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                            .padding(12.dp)
                            .testTag("board_settings_cover_picker"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.linearGradient(room.theme.palette)),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (coverUri.isNotBlank()) {
                                AsyncImage(
                                    model = coverUri,
                                    contentDescription = "Room cover",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Text(room.hostInitials, color = Color.White, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Room Photo / Cover", color = StarInk, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text("Tap to choose from gallery", color = StarInkMuted, style = MaterialTheme.typography.bodySmall)
                        }
                        Icon(Icons.Rounded.CameraAlt, contentDescription = "Pick room photo", tint = StarTealDark)
                    }

                    // Room Name
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 50) title = it },
                        label = { Text("Board / Room Name") },
                        leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("board_settings_name_input"),
                    )

                    // Room Announcement
                    OutlinedTextField(
                        value = announcement,
                        onValueChange = { if (it.length <= 220) announcement = it },
                        label = { Text("Board Announcement") },
                        placeholder = { Text("Write welcome rules or announcement...") },
                        leadingIcon = { Icon(Icons.Rounded.Campaign, contentDescription = null) },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth().testTag("board_settings_announcement_input"),
                    )

                    // Room Lock Switch + PIN
                    Surface(
                        color = StarSurfaceLight,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = StarCoral)
                                    Column {
                                        Text("Lock Room", color = StarInk, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        Text("Restrict entry with a PIN", color = StarInkMuted, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Switch(
                                    checked = isLocked,
                                    onCheckedChange = { isLocked = it },
                                    modifier = Modifier.testTag("board_settings_lock_switch"),
                                )
                            }
                            if (isLocked) {
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = lockPin,
                                    onValueChange = { lockPin = it.filter { ch -> ch.isDigit() }.take(6) },
                                    label = { Text("Room PIN (4-6 digits)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }

                    // Global Mic Mute Toggle
                    Surface(
                        color = StarSurfaceLight,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                Icon(if (allMicMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic, contentDescription = null, tint = StarTealDark)
                                Column {
                                    Text("Mute All Speakers", color = StarInk, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text("Turn everyone's mic off or back on", color = StarInkMuted, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Switch(
                                checked = allMicMuted,
                                onCheckedChange = { allMicMuted = it },
                                modifier = Modifier.testTag("board_settings_mute_all_switch"),
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = {
                            onSaveSettings(title, announcement, coverUri, isLocked, lockPin, allMicMuted)
                            onDismiss()
                        },
                        enabled = !isCopying && title.trim().length >= 2,
                        colors = ButtonDefaults.buttonColors(containerColor = StarMint),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("board_settings_save_button"),
                    ) {
                        Text(if (isCopying) "Saving..." else "Save Board Settings", color = Color(0xFF072B22), fontWeight = FontWeight.ExtraBold)
                    }
                } else {
                    // ADMINS LIST
                    Text("Admins (${room.adminUids.size})", color = StarInk, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold))
                    if (room.adminUids.isEmpty()) {
                        Text("No extra admins yet. Tap any user on mic or chat to assign Admin.", color = StarInkMuted, style = MaterialTheme.typography.bodySmall)
                    } else {
                        room.adminUids.forEach { uid ->
                            val name = adminNames[uid] ?: "User ${uid.take(6)}"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(StarSurfaceLight)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = Color(0xFF7E57C2))
                                    Column {
                                        Text(name, color = StarInk, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                        Text("Role: Room Admin", color = StarInkMuted, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                TextButton(onClick = { onRevokeAdmin(uid, name) }) {
                                    Text("Remove", color = StarCoral)
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = StarBorderLight)

                    // KICKED USERS LIST
                    Text("Kicked Users (${room.kickedUids.size})", color = StarInk, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold))
                    if (room.kickedUids.isEmpty()) {
                        Text("No kicked users right now.", color = StarInkMuted, style = MaterialTheme.typography.bodySmall)
                    } else {
                        room.kickedUids.forEach { uid ->
                            val name = kickedNames[uid] ?: "User ${uid.take(6)}"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFFFF0F0))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.Block, contentDescription = null, tint = StarCoral)
                                    Column {
                                        Text(name, color = StarInk, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                        Text("Status: Kicked", color = StarCoral, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                TextButton(onClick = { onUnkick(uid, name) }) {
                                    Text("Unkick", color = StarTealDark, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = StarBorderLight)

                    // FULL MODERATION / ACTION HISTORY LOG
                    Text("Activity & Moderation Log (${actionLogs.size})", color = StarInk, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold))
                    val fmt = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
                    if (actionLogs.isEmpty()) {
                        Text("Admin changes, kicks, mutes, and lock actions will appear here.", color = StarInkMuted, style = MaterialTheme.typography.bodySmall)
                    } else {
                        actionLogs.forEach { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(StarSurfaceLight)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "${entry.action}: ${entry.targetName}",
                                    color = StarInk,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = fmt.format(Date(entry.timestampMs)),
                                    color = StarInkMuted,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
