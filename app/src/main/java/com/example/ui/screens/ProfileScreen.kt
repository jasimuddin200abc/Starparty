package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.MedalCatalog
import com.example.data.StarPartySeedData
import com.example.model.*
import com.example.ui.components.LevelBadge
import com.example.ui.components.PartyAvatarWithFrame
import com.example.ui.theme.*
import com.example.util.CountryInfo
import com.example.util.CountryPickerSheet
import com.example.util.CountryUtils
import com.example.util.LocalAppStrings
import com.example.viewmodel.StarPartyUiState
import com.example.viewmodel.formatCoins
import com.example.viewmodel.formatDollars

private enum class ProfileSheetKind {
    NONE, EDIT, WALLET, INVITE, CP_SPACE, STORE, DRESS, BAG, MEDAL, LEVEL, CD_KEY, SETTINGS, SUPPORT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    state: StarPartyUiState,
    detectedCountry: CountryInfo,
    onOpenOverlay: (OverlayScreen) -> Unit,
    onUpdateName: (String) -> Unit,
    onUpdateFullProfile: (name: String, announcement: String, avatarUri: String, bgImageUri: String) -> Unit = { n, _, _, _ -> onUpdateName(n) },
    onUpdateCountry: (CountryInfo) -> Unit,
    onAddFreeCoins: (Long, String) -> Unit,
    onPurchaseItem: (StoreItem, Int) -> Unit,
    onEquipFrame: (FrameStyle) -> Unit,
    onRedeemCode: (String) -> Boolean,
    onUpdateSettings: (Boolean, Boolean, Boolean, String) -> Unit,
    onSignOut: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val user = state.user
    val strings = LocalAppStrings.current
    val clipboard = LocalClipboardManager.current
    var activeSheet by remember { mutableStateOf(ProfileSheetKind.NONE) }
    var showCountryPicker by remember { mutableStateOf(false) }
    val currentCountryFlag = CountryUtils.flagEmoji(user.countryCode)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StarSurfaceLight),
        contentPadding = PaddingValues(bottom = 92.dp),
    ) {
        // Mint-Emerald Gradient Header matching Screenshots 1 & 5
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(StarMint, Color(0xFF1AD1B8), Color(0xFF2ED9C3)))
                    ),
            ) {
                if (user.bgImageUri.isNotBlank()) {
                    AsyncImage(
                        model = user.bgImageUri,
                        contentDescription = "Profile background",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize(),
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.55f))
                                )
                            ),
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp, bottom = 38.dp),
                ) {
                    IconButton(
                        onClick = { activeSheet = ProfileSheetKind.EDIT },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 8.dp)
                            .testTag("profile_edit_button"),
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit profile", tint = Color.White)
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        PartyAvatarWithFrame(
                            initials = user.name.take(2).uppercase(),
                            avatarColor = Color(0xFF263238),
                            frameStyle = user.equippedFrame,
                            size = 82.dp,
                            showWings = true,
                            showCrown = true,
                            avatarUri = user.avatarUri.ifBlank { null },
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = user.name,
                                color = Color.White,
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            )
                            Surface(color = Color(0xFF42A5F5), shape = RoundedCornerShape(50)) {
                                Text(
                                    text = "${user.gender} ${user.age}",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    clipboard.setText(AnnotatedString(user.uid))
                                    onShowToast("ID ${user.uid} copied!")
                                }
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = "ID:${user.uid}",
                                color = Color.White.copy(alpha = 0.92f),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy ID",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            onClick = { showCountryPicker = true },
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("profile_country_chip"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(text = "$currentCountryFlag ${user.countryName}", color = Color.White, style = MaterialTheme.typography.labelMedium)
                                Icon(Icons.Rounded.Public, contentDescription = "Change country", tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                        if (user.announcement.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                onClick = { activeSheet = ProfileSheetKind.EDIT },
                                color = Color.Black.copy(alpha = 0.26f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.padding(horizontal = 24.dp),
                            ) {
                                Text(
                                    text = "📢 ${user.announcement}",
                                    color = Color.White.copy(alpha = 0.95f),
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Curved White Stats Overlap Card: Friend | Following | Followers | Visitors
        item {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-22).dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                ) {
                    ProfileStatItem(strings.friend, user.friendsCount.toString())
                    ProfileStatItem(strings.following, user.followingCount.toString())
                    ProfileStatItem(strings.followers, user.followersCount.toString())
                    ProfileStatItem(strings.visitors, user.visitorsCount.toString(), badge = user.unreadVisitors)
                }
            }
        }

        // Dual Gleaming SVIP & Wallet Banner Cards
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-14).dp)
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ProfilePromoBanner(
                    title = strings.svip,
                    subtitle = "Tier ${user.svipTier}",
                    icon = Icons.Rounded.WorkspacePremium,
                    gradient = listOf(Color(0xFF2B2012), Color(0xFF8B6220), Color(0xFFD9A343)),
                    onClick = { onOpenOverlay(OverlayScreen.SVIP) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profile_svip_banner"),
                )
                ProfilePromoBanner(
                    title = strings.wallet,
                    subtitle = "${formatCoins(user.coins)} • ${formatDollars(user.pendingWeeklyCents)}",
                    icon = Icons.Rounded.AccountBalanceWallet,
                    gradient = listOf(Color(0xFF0A2444), Color(0xFF155C93), Color(0xFF2E9CFF)),
                    onClick = { onOpenOverlay(OverlayScreen.WALLET) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profile_wallet_banner"),
                )
            }
        }

        // Quick 3-Currency Wallet Summary Strip: Coin | Diamond | Cash
        item {
            Surface(
                onClick = { onOpenOverlay(OverlayScreen.WALLET) },
                color = Color.White,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 2.dp)
                    .offset(y = (-6).dp)
                    .border(1.dp, StarMint.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                    .testTag("profile_currency_strip"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("🪙 ${strings.coin}", color = Color(0xFF8A6200), style = MaterialTheme.typography.labelSmall)
                        Text(formatCoins(user.coins), color = StarInk, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold))
                    }
                    Box(modifier = Modifier.width(1.dp).height(26.dp).background(StarBorderLight))
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("💎 ${strings.diamond}", color = Color(0xFF1A43B8), style = MaterialTheme.typography.labelSmall)
                        Text(formatCoins(user.diamonds), color = StarInk, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold))
                    }
                    Box(modifier = Modifier.width(1.dp).height(26.dp).background(StarBorderLight))
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("💵 ${strings.dollar}", color = Color(0xFF0A8F6A), style = MaterialTheme.typography.labelSmall)
                        Text(formatDollars(user.pendingWeeklyCents), color = Color(0xFF0A8F6A), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold))
                    }
                }
            }
        }

        // Equipped "My Medals" Profile Showcase Strip (visible to anyone viewing the profile)
        item {
            val equippedList = remember(state.equippedMedalIds) {
                state.equippedMedalIds.mapNotNull { MedalCatalog.byId(it) }.take(MedalCatalog.MAX_EQUIPPED_SLOTS)
            }
            Surface(
                onClick = { onOpenOverlay(OverlayScreen.MEDALS) },
                color = Color.Transparent,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .offset(y = (-4).dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFF2B0E60), Color(0xFF43168F), Color(0xFF2B0E60)))
                    )
                    .border(1.4.dp, StarGold.copy(alpha = 0.78f), RoundedCornerShape(18.dp))
                    .testTag("profile_medals_showcase"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MilitaryTech,
                                contentDescription = null,
                                tint = StarGoldBright,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "${strings.medal} (${equippedList.size}/${MedalCatalog.MAX_EQUIPPED_SLOTS})",
                                color = Color(0xFFFFF4DC),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Open Medal of Honor",
                            tint = StarGoldBright,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (equippedList.isEmpty()) {
                            EmptyMedalLocket(size = 38.dp)
                            Text(
                                text = "Tap to equip your honor medals",
                                color = Color.White.copy(alpha = 0.8f),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        } else {
                            equippedList.forEach { medal ->
                                HonorMedalCrest(medal = medal, size = 40.dp, locked = false)
                            }
                            if (equippedList.size < MedalCatalog.MAX_EQUIPPED_SLOTS) {
                                EmptyMedalLocket(size = 36.dp)
                            }
                        }
                    }
                }
            }
        }

        // Primary Menu Card (matching screenshots 1 & 5)
        item {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
            ) {
                Column {
                    ProfileMenuRow(Icons.Rounded.PersonAdd, strings.invite, Color(0xFF2196F3), pillText = strings.free) {
                        activeSheet = ProfileSheetKind.INVITE
                    }
                    ProfileDivider()
                    ProfileMenuRow(Icons.Rounded.Home, strings.cpSpace, Color(0xFFFF4081)) {
                        activeSheet = ProfileSheetKind.CP_SPACE
                    }
                    ProfileDivider()
                    ProfileMenuRow(Icons.Rounded.Storefront, strings.store, Color(0xFFFF7043)) {
                        activeSheet = ProfileSheetKind.STORE
                    }
                    ProfileDivider()
                    ProfileMenuRow(Icons.Rounded.Checkroom, strings.dress, Color(0xFF7E57C2)) {
                        activeSheet = ProfileSheetKind.DRESS
                    }
                    ProfileDivider()
                    ProfileMenuRow(Icons.Rounded.Work, strings.bag, Color(0xFF1E88E5)) {
                        activeSheet = ProfileSheetKind.BAG
                    }
                    ProfileDivider()
                    ProfileMenuRow(Icons.Rounded.MilitaryTech, strings.medal, Color(0xFFFF5252), testTag = "profile_medal_row") {
                        onOpenOverlay(OverlayScreen.MEDALS)
                    }
                    ProfileDivider()
                    ProfileMenuRow(Icons.Rounded.Star, strings.level, Color(0xFFFF9800), levelBadge = user.level) {
                        activeSheet = ProfileSheetKind.LEVEL
                    }
                    ProfileDivider()
                    ProfileMenuRow(Icons.Rounded.ConfirmationNumber, strings.cdKey, Color(0xFF7C4DFF)) {
                        activeSheet = ProfileSheetKind.CD_KEY
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }

        // Secondary Settings Card
        item {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
            ) {
                Column {
                    ProfileMenuRow(
                        icon = Icons.Rounded.Public,
                        title = strings.countryRegion,
                        tint = StarMint,
                        trailingLabel = "$currentCountryFlag ${user.countryName}",
                    ) {
                        showCountryPicker = true
                    }
                    ProfileDivider()
                    ProfileMenuRow(Icons.Rounded.Language, strings.language, StarInk, trailingLabel = user.language) {
                        onOpenOverlay(OverlayScreen.SETTINGS)
                    }
                    ProfileDivider()
                    ProfileMenuRow(Icons.Rounded.Settings, strings.settings, StarInk, testTag = "profile_settings_row") {
                        onOpenOverlay(OverlayScreen.SETTINGS)
                    }
                    ProfileDivider()
                    ProfileMenuRow(Icons.Rounded.HeadsetMic, strings.customerService, StarInk) {
                        activeSheet = ProfileSheetKind.SUPPORT
                    }
                    ProfileDivider()
                    ProfileMenuRow(Icons.Rounded.HelpOutline, strings.helpFeedback, StarInk) {
                        activeSheet = ProfileSheetKind.SUPPORT
                    }
                    ProfileDivider()
                    ProfileMenuRow(
                        icon = Icons.Rounded.Logout,
                        title = strings.signOut,
                        tint = StarCoral,
                        testTag = "profile_sign_out_button",
                    ) {
                        onSignOut()
                    }
                }
            }
        }
    }

    // Interactive Modal Sheets for every profile menu item
    if (activeSheet != ProfileSheetKind.NONE) {
        val sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = activeSheet == ProfileSheetKind.STORE || activeSheet == ProfileSheetKind.EDIT
        )
        ModalBottomSheet(
            onDismissRequest = { activeSheet = ProfileSheetKind.NONE },
            sheetState = sheetState,
            containerColor = if (activeSheet == ProfileSheetKind.STORE) Color(0xFF0A1026) else Color.White,
        ) {
            when (activeSheet) {
                ProfileSheetKind.EDIT -> ProfileEditSheetContent(
                    user = user,
                    onSave = { newName, newAnnouncement, newAvatar, newBg ->
                        onUpdateFullProfile(newName, newAnnouncement, newAvatar, newBg)
                        activeSheet = ProfileSheetKind.NONE
                    },
                    onCancel = { activeSheet = ProfileSheetKind.NONE },
                )
                ProfileSheetKind.WALLET -> Unit
                ProfileSheetKind.INVITE -> InviteSheetContent(user.uid, state.isAdmin) {
                    clipboard.setText(AnnotatedString("STAR-${user.uid}"))
                    if (state.isAdmin) {
                        onAddFreeCoins(25_000L, "Invite Bonus")
                    } else {
                        onShowToast("Invite code STAR-${user.uid} copied!")
                    }
                    activeSheet = ProfileSheetKind.NONE
                }
                ProfileSheetKind.CP_SPACE -> CpSpaceSheetContent(user.name, user.cpPartnerName, user.cpDays) {
                    onShowToast("CP Heartbeat sent to ${user.cpPartnerName}!")
                }
                ProfileSheetKind.STORE -> StoreSheetContent(state, onPurchaseItem, onEquipFrame)
                ProfileSheetKind.DRESS -> DressSheetContent(user.name.take(2).uppercase(), state.ownedFrames, state.frameDaysByStyle, user.equippedFrame, onEquipFrame)
                ProfileSheetKind.BAG -> BagSheetContent(state.bagItems)
                ProfileSheetKind.MEDAL -> MedalSheetContent(state.medals)
                ProfileSheetKind.LEVEL -> LevelSheetContent(user.level, user.totalGiftCoinsSent)
                ProfileSheetKind.CD_KEY -> CdKeySheetContent { code ->
                    if (onRedeemCode(code)) activeSheet = ProfileSheetKind.NONE
                }
                ProfileSheetKind.SETTINGS -> SettingsSheetContent(user, onUpdateSettings)
                ProfileSheetKind.SUPPORT -> SupportSheetContent {
                    onShowToast("Feedback submitted to STAR Party support!")
                    activeSheet = ProfileSheetKind.NONE
                }
                ProfileSheetKind.NONE -> Unit
            }
        }
    }

    if (showCountryPicker) {
        CountryPickerSheet(
            selectedCode = user.countryCode,
            detectedCountry = detectedCountry,
            onDismiss = { showCountryPicker = false },
            onSelect = { country ->
                onUpdateCountry(country)
                onShowToast("Location updated to ${country.flag} ${country.name}")
            },
        )
    }
}

@Composable
private fun ProfileStatItem(label: String, value: String, badge: Int = 0) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box {
            Text(
                text = value,
                color = StarInk,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            )
            if (badge > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 12.dp, y = (-4).dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(StarCoral),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(badge.toString(), color = Color.White, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        Text(label, color = StarInkMuted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ProfilePromoBanner(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradient: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        modifier = modifier.height(74.dp),
    ) {
        Box(
            modifier = Modifier
                .background(Brush.horizontalGradient(gradient))
                .padding(horizontal = 14.dp),
        ) {
            Column(
                modifier = Modifier.align(Alignment.CenterStart),
            ) {
                Text(title, color = Color.White, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold))
                Text(subtitle, color = StarGoldBright, style = MaterialTheme.typography.labelSmall)
            }
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = StarGoldBright,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(40.dp),
            )
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    tint: Color,
    pillText: String? = null,
    levelBadge: Int? = null,
    trailingLabel: String? = null,
    testTag: String? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .let { if (testTag != null) it.testTag(testTag) else it },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
        Text(text = title, color = StarInk, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        pillText?.let {
            Surface(color = Color(0xFFFFF3C4), shape = RoundedCornerShape(50)) {
                Text(it, color = Color(0xFFC25E00), style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
            }
        }
        levelBadge?.let { LevelBadge(level = it) }
        trailingLabel?.let { Text(it, color = StarInkMuted, style = MaterialTheme.typography.bodyMedium) }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color(0xFFBAC0CE))
    }
}

@Composable
private fun ProfileDivider() {
    HorizontalDivider(color = StarBorderLight.copy(alpha = 0.6f), modifier = Modifier.padding(start = 54.dp))
}

@Composable
private fun EditProfileSheetContent(currentName: String, onSave: (String) -> Unit) {
    var name by remember { mutableStateOf(currentName) }
    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Edit Profile", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Display Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Button(onClick = { onSave(name) }, colors = ButtonDefaults.buttonColors(containerColor = StarMint), modifier = Modifier.fillMaxWidth()) {
            Text("Save Changes")
        }
    }
}

@Composable
private fun WalletSheetContent(coins: Long, diamonds: Long, isAdmin: Boolean, onClaim: (Long) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Star Wallet (Virtual)", style = MaterialTheme.typography.titleLarge)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(color = Color(0xFFFFF4D1), shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f)) {
                Column(Modifier.padding(14.dp)) {
                    Text("Play Coins", color = Color(0xFF6B4200), style = MaterialTheme.typography.labelMedium)
                    Text(formatCoins(coins), color = Color(0xFF3E2600), style = MaterialTheme.typography.headlineMedium)
                }
            }
            Surface(color = Color(0xFFE3F2FD), shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f)) {
                Column(Modifier.padding(14.dp)) {
                    Text("Diamonds", color = Color(0xFF0D47A1), style = MaterialTheme.typography.labelMedium)
                    Text(formatCoins(diamonds), color = Color(0xFF0B357A), style = MaterialTheme.typography.headlineMedium)
                }
            }
        }
        if (isAdmin) {
            Text("Admin Coin Refill", style = MaterialTheme.typography.labelLarge, color = StarInkMuted)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(50_000L, 150_000L, 500_000L).forEach { amt ->
                    Button(
                        onClick = { onClaim(amt) },
                        colors = ButtonDefaults.buttonColors(containerColor = StarMint),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("+${amt / 1000}K")
                    }
                }
            }
        } else {
            Text(
                text = "Coins can be earned by playing games or added by an admin.",
                style = MaterialTheme.typography.bodySmall,
                color = StarInkMuted,
            )
        }
    }
}

@Composable
private fun InviteSheetContent(uid: String, isAdmin: Boolean, onCopyAndClaim: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = StarCoral, modifier = Modifier.size(48.dp))
        Text("Invite Friends", style = MaterialTheme.typography.titleLarge)
        Text(
            text = if (isAdmin) "Share code STAR-$uid to earn 25,000 bonus play coins!" else "Share your invite code STAR-$uid with friends.",
            style = MaterialTheme.typography.bodyMedium,
            color = StarInkMuted,
        )
        Button(onClick = onCopyAndClaim, colors = ButtonDefaults.buttonColors(containerColor = StarMint), modifier = Modifier.fillMaxWidth()) {
            Text(if (isAdmin) "Copy Code & Claim +25K" else "Copy Invite Code")
        }
    }
}

@Composable
private fun CpSpaceSheetContent(me: String, partner: String, days: Int, onSendHeart: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("CP Space", style = MaterialTheme.typography.titleLarge, color = StarCoral)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            PartyAvatarWithFrame(me.take(2).uppercase(), StarMint, FrameStyle.GOLDEN_CROWN, size = 56.dp)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = StarCoral, modifier = Modifier.size(32.dp))
                Text("$days days", style = MaterialTheme.typography.labelLarge, color = StarInk)
            }
            PartyAvatarWithFrame(partner.take(2).uppercase(), Color(0xFFE040FB), FrameStyle.PHOENIX_FLAME, size = 56.dp)
        }
        Button(onClick = onSendHeart, colors = ButtonDefaults.buttonColors(containerColor = StarCoral), modifier = Modifier.fillMaxWidth()) {
            Text("Send CP Heartbeat")
        }
    }
}

@Composable
private fun StoreSheetContent(
    state: StarPartyUiState,
    onBuy: (StoreItem, Int) -> Unit,
    onEquip: (FrameStyle) -> Unit,
) {
    var selectedCategory by remember { mutableStateOf("Frame") }
    var selectedDays by remember { mutableIntStateOf(15) }
    val dayOptions = listOf(15, 30, 60, 90)
    val multiplier = selectedDays / 15
    val items = remember(selectedCategory) {
        if (selectedCategory == "Frame") {
            StarPartySeedData.storeItems.filter { it.category == "Frame" }
        } else {
            StarPartySeedData.storeItems.filter { it.category != "Frame" }
        }
    }
    val initials = state.user.name.take(2).uppercase().ifBlank { "ST" }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.86f)
            .background(Color(0xFF0A1026))
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Header + Coin Balance
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = "Frame Store",
                    color = StarGoldBright,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                )
                Text(
                    text = "16 unique frames • Paid with coins",
                    color = StageTextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Surface(
                color = Color(0xFF1A264A),
                shape = RoundedCornerShape(50),
                modifier = Modifier.border(1.dp, StarGold, RoundedCornerShape(50)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = StarGoldBright, modifier = Modifier.size(16.dp))
                    Text(formatCoins(state.user.coins), color = StarGoldBright, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Category Toggle: Frames (16) vs Rides & More
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Frame" to "Frames (16)", "Other" to "Rides & More").forEach { (key, label) ->
                val active = selectedCategory == key
                Surface(
                    onClick = { selectedCategory = key },
                    color = if (active) StarMint else Color(0xFF192242),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .border(1.dp, if (active) Color.White.copy(alpha = 0.7f) else StarMint.copy(alpha = 0.4f), RoundedCornerShape(50)),
                ) {
                    Text(
                        text = label,
                        color = if (active) Color(0xFF0A241E) else Color.White,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    )
                }
            }
        }

        // Duration Selector Chips (15D Base -> Extendable to 30D / 60D / 90D)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("Duration:", color = StageTextSecondary, style = MaterialTheme.typography.labelMedium)
            dayOptions.forEach { d ->
                val selected = selectedDays == d
                Surface(
                    onClick = { selectedDays = d },
                    color = if (selected) StarGoldBright else Color(0xFF1A2242),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .border(1.dp, if (selected) Color.White else StarGold.copy(alpha = 0.5f), RoundedCornerShape(50))
                        .testTag("store_duration_${d}d"),
                ) {
                    Text(
                        text = "${d}D",
                        color = if (selected) Color(0xFF2B1A00) else Color.White,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }

        // Scrollable 2-column grid of frames or list of other items
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (selectedCategory == "Frame") {
                items.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        rowItems.forEach { item ->
                            val frame = item.frameStyle
                            val owned = frame != null && state.ownedFrames.contains(frame)
                            val equipped = frame != null && state.user.equippedFrame == frame
                            val daysLeft = frame?.let { state.frameDaysByStyle[it] } ?: 0
                            val computedPrice = item.priceCoins * multiplier

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        Brush.verticalGradient(listOf(Color(0xFF151E3E), Color(0xFF0E142C)))
                                    )
                                    .border(
                                        width = if (equipped) 2.dp else 1.2.dp,
                                        color = if (equipped) StarMint else item.accent.copy(alpha = 0.6f),
                                        shape = RoundedCornerShape(18.dp),
                                    )
                                    .padding(10.dp)
                                    .testTag("store_frame_${item.id}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.height(82.dp)) {
                                    if (frame != null) {
                                        PartyAvatarWithFrame(
                                            initials = initials,
                                            avatarColor = item.accent.copy(alpha = 0.65f),
                                            frameStyle = frame,
                                            size = 54.dp,
                                        )
                                    }
                                    if (owned) {
                                        Surface(
                                            color = StarMint,
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier.align(Alignment.TopEnd),
                                        ) {
                                            Text(
                                                text = if (daysLeft >= 900) "PERM" else "${daysLeft}D",
                                                color = Color(0xFF09211B),
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.ExtraBold),
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = item.name,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${formatCoins(computedPrice)} • ${selectedDays}D",
                                    color = StarGoldBright,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    if (owned && frame != null && !equipped) {
                                        OutlinedButton(
                                            onClick = { onEquip(frame) },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                            modifier = Modifier.weight(1f).height(34.dp),
                                        ) {
                                            Text("Wear", color = StarMint, fontSize = 10.sp, maxLines = 1)
                                        }
                                    }
                                    Button(
                                        onClick = { onBuy(item, selectedDays) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (owned) Color(0xFF283C75) else StarGoldBright,
                                        ),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                        modifier = Modifier.weight(1f).height(34.dp),
                                    ) {
                                        Text(
                                            text = if (owned) "+${selectedDays}D" else "Buy",
                                            color = if (owned) Color.White else Color(0xFF2B1A00),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items.forEach { item ->
                    val owned = state.ownedStoreIds.contains(item.id)
                    val computedPrice = item.priceCoins * multiplier
                    Surface(
                        color = Color(0xFF151E3E),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, item.accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(CircleShape).background(item.accent.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = item.accent)
                            }
                            Column(Modifier.weight(1f)) {
                                Text(item.name, color = Color.White, style = MaterialTheme.typography.titleSmall)
                                Text("${item.category} • ${selectedDays} Days", color = StageTextSecondary, style = MaterialTheme.typography.bodySmall)
                            }
                            Button(
                                onClick = { onBuy(item, selectedDays) },
                                colors = ButtonDefaults.buttonColors(containerColor = if (owned) StarMint else StarGoldBright),
                            ) {
                                Text(
                                    text = if (owned) "+${selectedDays}D" else formatCoins(computedPrice),
                                    color = if (owned) Color(0xFF0A241E) else Color(0xFF2B1A00),
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun DressSheetContent(
    initials: String,
    owned: Set<FrameStyle>,
    frameDays: Map<FrameStyle, Int>,
    equipped: FrameStyle,
    onEquip: (FrameStyle) -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("My Frames & Dress", style = MaterialTheme.typography.titleLarge)
        owned.forEach { frame ->
            val active = frame == equipped
            val days = frameDays[frame] ?: 0
            val validityLabel = when {
                days >= 900 -> "Permanent"
                days > 0 -> "$days days left"
                else -> "Owned"
            }
            Surface(
                onClick = { onEquip(frame) },
                color = if (active) Color(0xFFDFF9F1) else StarSurfaceLight,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().border(if (active) 2.dp else 0.dp, StarMint, RoundedCornerShape(14.dp)),
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PartyAvatarWithFrame(initials, StarMint, frame, size = 44.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(frame.label, style = MaterialTheme.typography.titleSmall)
                        Text(validityLabel, style = MaterialTheme.typography.bodySmall, color = StarInkMuted)
                    }
                    Text(if (active) "Equipped" else "Wear", color = StarTealDark, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun BagSheetContent(items: List<BagItem>) {
    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("My Bag", style = MaterialTheme.typography.titleLarge)
        items.forEach { item ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(StarSurfaceLight).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Work, contentDescription = null, tint = item.accent)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(item.name, style = MaterialTheme.typography.titleSmall)
                    Text(item.category, style = MaterialTheme.typography.bodySmall, color = StarInkMuted)
                }
                Text("x${item.count}", style = MaterialTheme.typography.titleMedium, color = StarInk)
            }
        }
    }
}

@Composable
private fun MedalSheetContent(medals: List<MedalItem>) {
    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Achievement Medals", style = MaterialTheme.typography.titleLarge)
        medals.forEach { m ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(StarSurfaceLight).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.MilitaryTech, contentDescription = null, tint = if (m.unlocked) m.accent else Color.Gray, modifier = Modifier.size(30.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(m.title, style = MaterialTheme.typography.titleSmall, color = if (m.unlocked) StarInk else StarInkMuted)
                    Text(m.description, style = MaterialTheme.typography.bodySmall, color = StarInkMuted)
                }
                Text(if (m.unlocked) "Unlocked" else "Locked", color = if (m.unlocked) StarMint else StarInkMuted, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun LevelSheetContent(level: Int, totalGiftCoins: Long) {
    val info = remember(totalGiftCoins) { LevelProgression.fromTotalGiftCoins(totalGiftCoins) }
    val displayLevel = maxOf(info.level, level).coerceIn(LevelProgression.MIN_LEVEL, LevelProgression.MAX_LEVEL)
    val isMax = displayLevel >= LevelProgression.MAX_LEVEL
    val nextNeed = LevelProgression.coinsRequiredForNextLevel(displayLevel)
    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Star Level (1–100)", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold))
            LevelBadge(level = displayLevel)
        }
        LinearProgressIndicator(
            progress = { if (isMax) 1f else info.progress },
            color = StarCoral,
            trackColor = StarBorderLight,
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50)),
        )
        Text(
            text = if (isMax) {
                "MAX Level 100 reached! Total gifts sent: ${formatCoins(totalGiftCoins)} Coins."
            } else {
                "${formatCoins(info.currentLevelCoins)} / ${formatCoins(nextNeed)} gift coins to Lv.${displayLevel + 1} (${(info.progress * 100).toInt()}%)"
            },
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = StarInk,
        )
        Text(
            text = "Level grows by sending gifts: Lv.1→2 takes 20,000, Lv.2→3 takes 40,000 (2×), increasing by +20,000 each level up to Lv.100.",
            style = MaterialTheme.typography.bodySmall,
            color = StarInkMuted,
        )
    }
}

@Composable
private fun CdKeySheetContent(onRedeem: (String) -> Unit) {
    var code by remember { mutableStateOf("") }
    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Redeem CD-KEY", style = MaterialTheme.typography.titleLarge)
        Text("Try sample codes: STAR2026, PARTY777, DRAGON99", style = MaterialTheme.typography.bodySmall, color = StarInkMuted)
        OutlinedTextField(value = code, onValueChange = { code = it }, placeholder = { Text("Enter code") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("cdkey_input"))
        Button(onClick = { onRedeem(code) }, colors = ButtonDefaults.buttonColors(containerColor = StarViolet), modifier = Modifier.fillMaxWidth().testTag("cdkey_submit")) {
            Text("Redeem Bonus")
        }
    }
}

@Composable
private fun SettingsSheetContent(user: UserProfile, onSave: (Boolean, Boolean, Boolean, String) -> Unit) {
    var sound by remember { mutableStateOf(user.soundEnabled) }
    var vib by remember { mutableStateOf(user.vibrationEnabled) }
    var notif by remember { mutableStateOf(user.notificationsEnabled) }
    var lang by remember { mutableStateOf(user.language) }
    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Settings & Language", style = MaterialTheme.typography.titleLarge)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Sound Effects")
            Switch(checked = sound, onCheckedChange = { sound = it; onSave(sound, vib, notif, lang) })
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Vibration Feedback")
            Switch(checked = vib, onCheckedChange = { vib = it; onSave(sound, vib, notif, lang) })
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Room Notifications")
            Switch(checked = notif, onCheckedChange = { notif = it; onSave(sound, vib, notif, lang) })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("English", "Bangla", "Arabic").forEach { opt ->
                FilterChip(selected = lang == opt, onClick = { lang = opt; onSave(sound, vib, notif, lang) }, label = { Text(opt) })
            }
        }
    }
}

@Composable
private fun SupportSheetContent(onSubmit: () -> Unit) {
    var feedback by remember { mutableStateOf("") }
    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Help & Feedback", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(value = feedback, onValueChange = { feedback = it }, label = { Text("Tell us how we can help") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = onSubmit, colors = ButtonDefaults.buttonColors(containerColor = StarMint), modifier = Modifier.fillMaxWidth()) {
            Text("Send Feedback")
        }
    }
}
