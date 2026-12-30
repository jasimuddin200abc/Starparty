package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BlockedUserEntry
import com.example.ui.theme.*
import com.example.util.AppLanguage
import com.example.util.AppLocalizer
import com.example.util.LocalAppStrings
import com.example.viewmodel.StarPartyUiState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

enum class SettingsSubPage {
    MAIN,
    NOTIFICATION,
    BIND_ACCOUNT,
    LANGUAGE,
    ABOUT,
    FEEDBACK,
    BLACKLIST,
    PRIVACY,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: StarPartyUiState,
    initialPage: SettingsSubPage = SettingsSubPage.MAIN,
    onClose: () -> Unit,
    onUpdateNotifications: (Boolean, Boolean, Boolean, Boolean, Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onUpdateBoundContact: (String) -> Unit,
    onBlockUser: (String, String) -> Unit,
    onUnblockUser: (String) -> Unit,
    onSubmitFeedback: (String, String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    var currentPage by remember { mutableStateOf(initialPage) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (currentPage != SettingsSubPage.MAIN && initialPage == SettingsSubPage.MAIN) {
            currentPage = SettingsSubPage.MAIN
        } else {
            onClose()
        }
    }

    val headerTitle = when (currentPage) {
        SettingsSubPage.MAIN -> strings.settingTitle
        SettingsSubPage.NOTIFICATION -> strings.messageNotification
        SettingsSubPage.BIND_ACCOUNT -> strings.bindAccount
        SettingsSubPage.LANGUAGE -> strings.languageSettings
        SettingsSubPage.ABOUT -> strings.aboutStarParty
        SettingsSubPage.FEEDBACK -> strings.feedback
        SettingsSubPage.BLACKLIST -> strings.blacklist
        SettingsSubPage.PRIVACY -> strings.privacyStatement
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F6F8)),
    ) {
        // Clean white top bar matching screenshot
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .statusBarsPadding()
                .height(54.dp)
                .padding(horizontal = 4.dp),
        ) {
            IconButton(
                onClick = {
                    if (currentPage != SettingsSubPage.MAIN && initialPage == SettingsSubPage.MAIN) {
                        currentPage = SettingsSubPage.MAIN
                    } else {
                        onClose()
                    }
                },
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .testTag("settings_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFF2B2E36),
                )
            }
            Text(
                text = headerTitle,
                color = Color(0xFF1E222A),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                modifier = Modifier.align(Alignment.Center),
            )
        }

        HorizontalDivider(color = Color(0xFFECEEF2), thickness = 1.dp)

        when (currentPage) {
            SettingsSubPage.MAIN -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding(),
                ) {
                    Spacer(modifier = Modifier.height(10.dp))
                    // Group 1: Message notification
                    Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
                        SettingsMainRow(
                            title = strings.messageNotification,
                            trailing = if (state.user.notificationsEnabled) "ON" else "OFF",
                            testTag = "settings_row_notification",
                            onClick = { currentPage = SettingsSubPage.NOTIFICATION },
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    // Group 2: Bind account & Language settings
                    Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
                        Column {
                            SettingsMainRow(
                                title = strings.bindAccount,
                                trailing = strings.boundStatus,
                                trailingColor = Color(0xFF0A8F6A),
                                testTag = "settings_row_bind",
                                onClick = { currentPage = SettingsSubPage.BIND_ACCOUNT },
                            )
                            HorizontalDivider(color = Color(0xFFF0F2F5), modifier = Modifier.padding(horizontal = 18.dp))
                            val currentLang = AppLocalizer.findLanguage(state.user.languageCode.ifBlank { state.user.language })
                            SettingsMainRow(
                                title = strings.languageSettings,
                                trailing = "${currentLang.flag} ${currentLang.nativeName}",
                                testTag = "settings_row_language",
                                onClick = { currentPage = SettingsSubPage.LANGUAGE },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    // Group 3: About STAR Party & Feedback
                    Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
                        Column {
                            SettingsMainRow(
                                title = strings.aboutStarParty,
                                trailing = "v1.0.0",
                                testTag = "settings_row_about",
                                onClick = { currentPage = SettingsSubPage.ABOUT },
                            )
                            HorizontalDivider(color = Color(0xFFF0F2F5), modifier = Modifier.padding(horizontal = 18.dp))
                            SettingsMainRow(
                                title = strings.feedback,
                                testTag = "settings_row_feedback",
                                onClick = { currentPage = SettingsSubPage.FEEDBACK },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    // Group 4: Blacklist & Privacy statement
                    Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
                        Column {
                            SettingsMainRow(
                                title = strings.blacklist,
                                trailing = if (state.blockedUsers.isNotEmpty()) "${state.blockedUsers.size}" else null,
                                testTag = "settings_row_blacklist",
                                onClick = { currentPage = SettingsSubPage.BLACKLIST },
                            )
                            HorizontalDivider(color = Color(0xFFF0F2F5), modifier = Modifier.padding(horizontal = 18.dp))
                            SettingsMainRow(
                                title = strings.privacyStatement,
                                testTag = "settings_row_privacy",
                                onClick = { currentPage = SettingsSubPage.PRIVACY },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    // Group 5: Centered Red Sign Out
                    Surface(
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clickable { showSignOutDialog = true }
                            .testTag("settings_row_sign_out"),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
                            Text(
                                text = strings.signOut,
                                color = Color(0xFFEF5350),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            SettingsSubPage.NOTIFICATION -> NotificationSubPage(
                state = state,
                onSave = onUpdateNotifications,
            )

            SettingsSubPage.BIND_ACCOUNT -> BindAccountSubPage(
                state = state,
                onSaveContact = onUpdateBoundContact,
            )

            SettingsSubPage.LANGUAGE -> LanguageSubPage(
                selectedCode = state.user.languageCode.ifBlank { "en" },
                onPick = { lang ->
                    onSelectLanguage(lang)
                    if (initialPage == SettingsSubPage.MAIN) {
                        currentPage = SettingsSubPage.MAIN
                    } else {
                        onClose()
                    }
                },
            )

            SettingsSubPage.ABOUT -> AboutSubPage()

            SettingsSubPage.FEEDBACK -> FeedbackSubPage(
                submittedCount = state.feedbackSubmittedCount,
                onSubmit = { cat, msg ->
                    onSubmitFeedback(cat, msg)
                    currentPage = SettingsSubPage.MAIN
                },
            )

            SettingsSubPage.BLACKLIST -> BlacklistSubPage(
                blocked = state.blockedUsers,
                onBlock = onBlockUser,
                onUnblock = onUnblockUser,
            )

            SettingsSubPage.PRIVACY -> PrivacySubPage()
        }
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text(strings.signOutConfirmTitle) },
            text = { Text(strings.signOutConfirmBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutDialog = false
                        onSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350)),
                    modifier = Modifier.testTag("confirm_settings_sign_out"),
                ) {
                    Text(strings.signOut, color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text(strings.cancel)
                }
            },
        )
    }
}

@Composable
private fun SettingsMainRow(
    title: String,
    trailing: String? = null,
    trailingColor: Color = Color(0xFF8C94A3),
    testTag: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = Color(0xFF21242B),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
            modifier = Modifier.weight(1f),
        )
        if (!trailing.isNullOrBlank()) {
            Text(
                text = trailing,
                color = trailingColor,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(end = 6.dp),
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = Color(0xFFBFC5D0),
        )
    }
}

@Composable
private fun NotificationSubPage(
    state: StarPartyUiState,
    onSave: (Boolean, Boolean, Boolean, Boolean, Boolean) -> Unit,
) {
    val strings = LocalAppStrings.current
    val u = state.user
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(color = Color.White, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column {
                NotificationToggleRow(
                    title = strings.pushNotifications,
                    subtitle = "Direct messages, mentions & replies",
                    checked = u.notificationsEnabled,
                    onCheckedChange = { onSave(it, u.soundEnabled, u.vibrationEnabled, u.roomAlertsEnabled, u.giftAlertsEnabled) },
                )
                HorizontalDivider(color = Color(0xFFF0F2F5), modifier = Modifier.padding(horizontal = 16.dp))
                NotificationToggleRow(
                    title = strings.soundEffects,
                    subtitle = "Room audio cues & game sounds",
                    checked = u.soundEnabled,
                    onCheckedChange = { onSave(u.notificationsEnabled, it, u.vibrationEnabled, u.roomAlertsEnabled, u.giftAlertsEnabled) },
                )
                HorizontalDivider(color = Color(0xFFF0F2F5), modifier = Modifier.padding(horizontal = 16.dp))
                NotificationToggleRow(
                    title = strings.vibration,
                    subtitle = "Haptic feedback on gifts & buttons",
                    checked = u.vibrationEnabled,
                    onCheckedChange = { onSave(u.notificationsEnabled, u.soundEnabled, it, u.roomAlertsEnabled, u.giftAlertsEnabled) },
                )
                HorizontalDivider(color = Color(0xFFF0F2F5), modifier = Modifier.padding(horizontal = 16.dp))
                NotificationToggleRow(
                    title = strings.roomChatAlerts,
                    subtitle = "Live room invites & rocket launches",
                    checked = u.roomAlertsEnabled,
                    onCheckedChange = { onSave(u.notificationsEnabled, u.soundEnabled, u.vibrationEnabled, it, u.giftAlertsEnabled) },
                )
                HorizontalDivider(color = Color(0xFFF0F2F5), modifier = Modifier.padding(horizontal = 16.dp))
                NotificationToggleRow(
                    title = strings.giftSalaryAlerts,
                    subtitle = "Diamonds, weekly dollars & payouts",
                    checked = u.giftAlertsEnabled,
                    onCheckedChange = { onSave(u.notificationsEnabled, u.soundEnabled, u.vibrationEnabled, u.roomAlertsEnabled, it) },
                )
            }
        }
    }
}

@Composable
private fun NotificationToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = StarInk, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
            Text(subtitle, color = StarInkMuted, style = MaterialTheme.typography.bodySmall)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = StarMint),
        )
    }
}

@Composable
private fun BindAccountSubPage(
    state: StarPartyUiState,
    onSaveContact: (String) -> Unit,
) {
    val strings = LocalAppStrings.current
    val fbUser = remember { Firebase.auth.currentUser }
    val email = fbUser?.email ?: "Not linked"
    var backupContact by remember(state.user.boundContact) { mutableStateOf(state.user.boundContact) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(color = Color.White, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFFE8F5E9)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = Color(0xFF2E7D32))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Google Account", color = StarInk, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text(email, color = StarInkMuted, style = MaterialTheme.typography.bodySmall)
                    }
                    Surface(color = Color(0xFFDFF9F1), shape = RoundedCornerShape(50)) {
                        Text(
                            text = strings.boundStatus,
                            color = Color(0xFF0A8F6A),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
                HorizontalDivider(color = Color(0xFFF0F2F5))
                Text("STAR Party ID: ${state.user.uid}", color = StarInkMuted, style = MaterialTheme.typography.bodySmall)
            }
        }

        Surface(color = Color.White, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Backup Phone / WhatsApp", color = StarInk, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Text(
                    "Optional recovery contact saved on your device for support & salary notifications.",
                    color = StarInkMuted,
                    style = MaterialTheme.typography.bodySmall,
                )
                OutlinedTextField(
                    value = backupContact,
                    onValueChange = { backupContact = it },
                    placeholder = { Text("+880 1XXX-XXXXXX") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("bind_contact_input"),
                )
                Button(
                    onClick = { onSaveContact(backupContact) },
                    colors = ButtonDefaults.buttonColors(containerColor = StarMint),
                    modifier = Modifier.fillMaxWidth().testTag("bind_contact_save_btn"),
                ) {
                    Text(strings.save, color = Color(0xFF0B291F), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun LanguageSubPage(
    selectedCode: String,
    onPick: (AppLanguage) -> Unit,
) {
    val strings = LocalAppStrings.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        if (query.isBlank()) AppLocalizer.supportedLanguages
        else AppLocalizer.supportedLanguages.filter {
            it.nativeName.contains(query, ignoreCase = true) ||
                it.englishName.contains(query, ignoreCase = true) ||
                it.code.contains(query, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        Surface(color = Color.White, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.searchLanguage) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = StarInkMuted) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("settings_language_search"),
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(filtered, key = { it.code }) { lang ->
                val isSelected = lang.code.equals(selectedCode, ignoreCase = true)
                Surface(
                    onClick = { onPick(lang) },
                    color = if (isSelected) Color(0xFFE7FAF3) else Color.White,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isSelected) 1.5.dp else 0.5.dp,
                            color = if (isSelected) StarMint else Color(0xFFE8ECF0),
                            shape = RoundedCornerShape(14.dp),
                        )
                        .testTag("language_option_${lang.code}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 58.dp)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(lang.flag, fontSize = 24.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lang.nativeName,
                                color = StarInk,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = lang.englishName,
                                color = StarInkMuted,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Selected",
                                tint = StarMint,
                            )
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun AboutSubPage() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .size(78.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(StarMint),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = "STAR Party", tint = Color.White, modifier = Modifier.size(44.dp))
        }
        Text("STAR Party", color = StarInk, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold))
        Text("Version 1.0.0", color = StarInkMuted, style = MaterialTheme.typography.bodyMedium)

        Surface(color = Color.White, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "STAR Party is a global live voice-room social platform featuring party mic seats, PK battles, live animated gifts, 5-tier rockets, 6 arcade games, and weekly dollar salary tracking.",
                    color = StarInk,
                    style = MaterialTheme.typography.bodyMedium,
                )
                HorizontalDivider(color = Color(0xFFF0F2F5))
                InfoKV("Platform", "Android • Jetpack Compose")
                InfoKV("Games Included", "6 Live Arcade Games")
                InfoKV("Languages", "${AppLocalizer.supportedLanguages.size} World Languages")
                InfoKV("Status", "Up to date")
            }
        }
    }
}

@Composable
private fun FeedbackSubPage(
    submittedCount: Int,
    onSubmit: (String, String) -> Unit,
) {
    val strings = LocalAppStrings.current
    val categories = listOf("Bug", "Wallet", "Game", "Room", "Suggestion")
    var selectedCat by remember { mutableStateOf(categories.first()) }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(color = Color.White, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Select Category", color = StarInk, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    categories.take(3).forEach { cat ->
                        FilterChip(
                            selected = selectedCat == cat,
                            onClick = { selectedCat = cat },
                            label = { Text(cat) },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.drop(3).forEach { cat ->
                        FilterChip(
                            selected = selectedCat == cat,
                            onClick = { selectedCat = cat },
                            label = { Text(cat) },
                        )
                    }
                }
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    placeholder = { Text("Describe your issue or idea...") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth().testTag("feedback_message_input"),
                )
                Button(
                    onClick = {
                        onSubmit(selectedCat, message)
                        message = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StarMint),
                    modifier = Modifier.fillMaxWidth().testTag("feedback_submit_btn"),
                ) {
                    Text(strings.submit, color = Color(0xFF0A2A20), fontWeight = FontWeight.Bold)
                }
                if (submittedCount > 0) {
                    Text(
                        "Submitted this session: $submittedCount",
                        color = Color(0xFF0A8F6A),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@Composable
private fun BlacklistSubPage(
    blocked: List<BlockedUserEntry>,
    onBlock: (String, String) -> Unit,
    onUnblock: (String) -> Unit,
) {
    val strings = LocalAppStrings.current
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Button(
            onClick = { showAddDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B2E36)),
            modifier = Modifier.fillMaxWidth().testTag("blacklist_add_btn"),
        ) {
            Icon(Icons.Rounded.PersonOff, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(strings.blockUser, color = Color.White, fontWeight = FontWeight.Bold)
        }

        if (blocked.isEmpty()) {
            Surface(color = Color.White, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Block, contentDescription = null, tint = Color(0xFFBCC2CD), modifier = Modifier.size(44.dp))
                    Text(strings.noBlockedUsers, color = StarInkMuted, style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(blocked, key = { it.uid }) { entry ->
                    Surface(color = Color.White, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.name, color = StarInk, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Text("ID: ${entry.uid}", color = StarInkMuted, style = MaterialTheme.typography.bodySmall)
                            }
                            OutlinedButton(onClick = { onUnblock(entry.uid) }) {
                                Text(strings.unblock, color = Color(0xFFEF5350))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var uid by remember { mutableStateOf("") }
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(strings.blockUser) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = uid, onValueChange = { uid = it }, label = { Text("User ID") }, singleLine = true)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Display Name (optional)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onBlock(uid, name)
                        showAddDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350)),
                ) {
                    Text(strings.blockUser, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text(strings.cancel) }
            },
        )
    }
}

@Composable
private fun PrivacySubPage() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(color = Color.White, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("STAR Party Privacy Statement", color = StarInk, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))
                Text("Last Updated: December 2026", color = StarInkMuted, style = MaterialTheme.typography.labelSmall)
                HorizontalDivider(color = Color(0xFFF0F2F5))
                PrivacySection(
                    "1. Account & Authentication",
                    "We use Google Sign-In via Firebase Authentication to identify your account securely. Only your display name, user ID, chosen country, and app balance stats are stored.",
                )
                PrivacySection(
                    "2. Microphone & Live Audio",
                    "Microphone permission is only requested when you tap the mic button to speak inside a live voice room. You can mute or revoke permission anytime.",
                )
                PrivacySection(
                    "3. Preferences & Local Storage",
                    "Your selected app language, notification toggles, backup contact, and blacklist are saved locally on your device using Android DataStore.",
                )
                PrivacySection(
                    "4. Virtual Economy & Safety",
                    "Coins, diamonds, gifts, games, and weekly dollar counters operate strictly within the app ecosystem. Please never share your password with anyone.",
                )
                PrivacySection(
                    "5. Contact & Account Control",
                    "You may sign out anytime from Setting → Sign out, or submit feedback/privacy questions via Setting → Feedback.",
                )
            }
        }
    }
}

@Composable
private fun PrivacySection(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = StarInk, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
        Text(body, color = Color(0xFF4F5663), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun InfoKV(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = StarInkMuted, style = MaterialTheme.typography.bodySmall)
        Text(value, color = StarInk, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
    }
}
