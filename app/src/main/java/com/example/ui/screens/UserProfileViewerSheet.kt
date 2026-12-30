package com.example.ui.screens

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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.MedalCatalog
import com.example.model.InspectedUserProfile
import com.example.ui.components.LevelBadge
import com.example.ui.components.PartyAvatarWithFrame
import com.example.ui.theme.*
import com.example.util.CountryUtils

/**
 * Compact action popup shown when tapping another user's ID/avatar/seat.
 * Features a prominent "Open Profile" button plus host/admin controls if applicable.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileViewerSheet(
    profile: InspectedUserProfile,
    canModerate: Boolean,
    isTargetAdmin: Boolean,
    isTargetHost: Boolean,
    currentUserEquippedMedalIds: List<String>,
    onDismiss: () -> Unit,
    onSendGift: () -> Unit,
    onToggleMuteSeat: (() -> Unit)? = null,
    onToggleAdmin: () -> Unit = {},
    onKick: () -> Unit = {},
    onBlock: () -> Unit = {},
    onCopyId: (String) -> Unit = {},
) {
    val clipboard = LocalClipboardManager.current
    var showFullProfile by remember(profile.authUid) { mutableStateOf(false) }
    val flag = CountryUtils.flagEmoji(profile.countryCode)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = if (showFullProfile) Color.White else Color(0xFF1A1036),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        if (!showFullProfile) {
            // Compact User Mini-Card with prominent "Open Profile"
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PartyAvatarWithFrame(
                    initials = profile.initials,
                    avatarColor = profile.avatarColor,
                    frameStyle = profile.frame,
                    size = 70.dp,
                    avatarUri = profile.avatarUri.ifBlank { null },
                    showCrown = isTargetHost,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = profile.name,
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    )
                    LevelBadge(level = profile.level)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.12f))
                        .clickable {
                            clipboard.setText(AnnotatedString(profile.displayId))
                            onCopyId(profile.displayId)
                        }
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "$flag ID: ${profile.displayId}",
                        color = StarGoldBright,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy ID",
                        tint = StarGoldBright,
                        modifier = Modifier.size(14.dp),
                    )
                }
                if (profile.announcement.isNotBlank()) {
                    Text(
                        text = profile.announcement,
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // Prominent Open Profile Button
                Button(
                    onClick = { showFullProfile = true },
                    colors = ButtonDefaults.buttonColors(containerColor = StarMint),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("user_card_open_profile"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountCircle,
                        contentDescription = null,
                        tint = Color(0xFF072B22),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Open Profile",
                        color = Color(0xFF072B22),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }

                // Secondary Actions Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (!profile.isCurrentUser) {
                        Button(
                            onClick = {
                                onSendGift()
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StarGoldBright),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = Color(0xFF2B1700), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Gift", color = Color(0xFF2B1700), fontWeight = FontWeight.Bold)
                        }
                    }
                    if (canModerate && !profile.isCurrentUser && !isTargetHost) {
                        OutlinedButton(
                            onClick = {
                                onToggleAdmin()
                                onDismiss()
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) {
                            Text(
                                text = if (isTargetAdmin) "Unadmin" else "Make Admin",
                                color = StarGoldBright,
                                fontSize = 12.sp,
                                maxLines = 1,
                            )
                        }
                    }
                }

                if (canModerate && !profile.isCurrentUser && !isTargetHost) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (onToggleMuteSeat != null) {
                            OutlinedButton(
                                onClick = {
                                    onToggleMuteSeat()
                                    onDismiss()
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            ) {
                                Icon(Icons.Rounded.MicOff, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Mute/Unmute", color = Color.White, fontSize = 12.sp, maxLines = 1)
                            }
                        }
                        Button(
                            onClick = {
                                onKick()
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StarCoral),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Rounded.Block, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Kick", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            // Full Open Profile View
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                        .background(Brush.verticalGradient(listOf(StarMint, Color(0xFF1AD1B8), Color(0xFF2ED9C3)))),
                ) {
                    if (profile.bgImageUri.isNotBlank()) {
                        AsyncImage(
                            model = profile.bgImageUri,
                            contentDescription = "Profile background",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.55f))
                                    )
                                ),
                        )
                    }
                    IconButton(
                        onClick = { showFullProfile = false },
                        modifier = Modifier.align(Alignment.TopStart).padding(6.dp),
                    ) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        PartyAvatarWithFrame(
                            initials = profile.initials,
                            avatarColor = profile.avatarColor,
                            frameStyle = profile.frame,
                            size = 78.dp,
                            avatarUri = profile.avatarUri.ifBlank { null },
                            showWings = true,
                            showCrown = true,
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = profile.name,
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            )
                            LevelBadge(level = profile.level)
                        }
                        Text(
                            text = "$flag ${profile.countryName} • ID:${profile.displayId}",
                            color = Color.White.copy(alpha = 0.92f),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (profile.isLoading) {
                        LinearProgressIndicator(
                            color = StarMint,
                            modifier = Modifier.fillMaxWidth().height(3.dp),
                        )
                    }

                    // Announcement / Bio Card
                    Surface(
                        color = StarSurfaceLight,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Campaign, contentDescription = null, tint = StarTealDark, modifier = Modifier.size(18.dp))
                            Text(
                                text = profile.announcement.ifBlank { "Welcome to ${profile.name}'s STAR Party profile!" },
                                color = StarInk,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }

                    // Stats Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                    ) {
                        MiniStat("Friends", profile.friendsCount.toString())
                        MiniStat("Following", profile.followingCount.toString())
                        MiniStat("Followers", profile.followersCount.toString())
                        MiniStat("Visitors", profile.visitorsCount.toString())
                    }

                    // Equipped Medals Preview (shows medals when viewing profile)
                    val shownMedals = if (profile.isCurrentUser) {
                        currentUserEquippedMedalIds.mapNotNull { MedalCatalog.byId(it) }
                    } else {
                        listOfNotNull(
                            MedalCatalog.byId("lvl_${(profile.level / 10 * 10).coerceIn(10, 100)}"),
                            MedalCatalog.byId("svip_1"),
                            MedalCatalog.byId("vip_1"),
                        )
                    }
                    Surface(
                        color = Color(0xFF2B0E60),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.2.dp, StarGold, RoundedCornerShape(16.dp)),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "Honor Medals",
                                color = Color(0xFFFFF4DC),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                shownMedals.forEach { medal ->
                                    HonorMedalCrest(medal = medal, size = 40.dp, locked = false)
                                }
                            }
                        }
                    }

                    if (!profile.isCurrentUser) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = {
                                    onSendGift()
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = StarMint),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            ) {
                                Icon(Icons.Rounded.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Send Gift", fontWeight = FontWeight.ExtraBold)
                            }
                            OutlinedButton(
                                onClick = {
                                    onBlock()
                                    onDismiss()
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("Block", color = StarCoral)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = StarInk, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))
        Text(label, color = StarInkMuted, style = MaterialTheme.typography.labelSmall)
    }
}
