package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.StarPartyPreferences
import com.example.data.StarPartyRepository
import com.example.model.ADMIN_EMAIL
import com.example.model.BottomTab
import com.example.model.OverlayScreen
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.util.AppLocalizer
import com.example.util.CountryInfo
import com.example.util.CountryUtils
import com.example.util.LocalAppStrings
import com.example.viewmodel.StarPartyViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StarPartyTheme {
                StarPartyRoot()
            }
        }
    }
}

@Composable
fun StarPartyRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val detectedCountry = remember(context) { CountryUtils.detectDeviceCountry(context) }
    var selectedAuthCountry by remember(detectedCountry) { mutableStateOf(detectedCountry) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            selectedCountry = selectedAuthCountry,
            detectedCountry = detectedCountry,
            onSelectCountry = { selectedAuthCountry = it },
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
        )
    } else {
        key(user.uid) {
            val vm: StarPartyViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = this[APPLICATION_KEY] as Application
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val firestore = FirebaseFirestore.getInstance(databaseId)
                        val repository = StarPartyRepository(db = firestore, auth = Firebase.auth)
                        val prefs = StarPartyPreferences(app)
                        StarPartyViewModel(
                            repository = repository,
                            currentUserId = user.uid,
                            initialDisplayName = user.displayName.orEmpty().ifBlank {
                                user.phoneNumber?.takeLast(4)?.let { "Star $it" } ?: "Star Player"
                            },
                            detectedCountry = selectedAuthCountry,
                            isAdmin = user.email.equals(ADMIN_EMAIL, ignoreCase = true),
                            preferences = prefs,
                        )
                    }
                },
            )
            StarPartyApp(
                vm = vm,
                detectedCountry = detectedCountry,
                onSignOut = {
                    signOutStarParty(
                        credentialManager = credentialManager,
                        scope = scope,
                    )
                },
            )
        }
    }
}

@Composable
fun StarPartyApp(
    vm: StarPartyViewModel,
    detectedCountry: CountryInfo,
    onSignOut: () -> Unit,
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val activeLang = remember(state.user.languageCode, state.user.language) {
        AppLocalizer.findLanguage(state.user.languageCode.ifBlank { state.user.language })
    }
    val appStrings = remember(activeLang.code) { AppLocalizer.stringsFor(activeLang.code) }
    val layoutDir = if (activeLang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            vm.clearToast()
        }
    }

    CompositionLocalProvider(
        LocalAppStrings provides appStrings,
        LocalLayoutDirection provides layoutDir,
    ) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Main Tab Shell
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (state.overlayScreen == OverlayScreen.NONE) {
                    StarPartyBottomBar(
                        activeTab = state.activeTab,
                        unreadInbox = state.unreadInboxCount,
                        onSelectTab = vm::selectTab,
                    )
                }
            },
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
        ) { innerPadding ->
            AnimatedContent(
                targetState = state.activeTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                label = "main_tab_switch",
            ) { tab ->
                when (tab) {
                    BottomTab.ROOMS -> PopularScreen(
                        state = state,
                        onSelectFilterTab = vm::setRoomFilterTab,
                        onSelectCountryFilter = vm::selectCountryFilter,
                        onToggleSearch = vm::toggleSearch,
                        onSearchChange = vm::updateSearchQuery,
                        onOpenRoom = { vm.openRoom(it) },
                        onOpenOverlay = vm::openOverlay,
                        onCreateRoom = vm::createRoom,
                        onClaimDailyBonus = vm::claimDailyBonus,
                    )
                    BottomTab.GAMES -> GamesHubScreen(
                        state = state,
                        onOpenOverlay = vm::openOverlay,
                        onAddFreeCoins = vm::addFreeCoins,
                    )
                    BottomTab.INBOX -> MessagesScreen(
                        state = state,
                        onMarkRead = vm::markThreadRead,
                        onSendReply = vm::sendInboxReply,
                        onOpenRoom = { vm.openRoom(it) },
                    )
                    BottomTab.PROFILE -> ProfileScreen(
                        state = state,
                        detectedCountry = detectedCountry,
                        onOpenOverlay = vm::openOverlay,
                        onUpdateName = vm::updateUserName,
                        onUpdateFullProfile = vm::updateFullProfile,
                        onUpdateCountry = vm::updateUserCountry,
                        onAddFreeCoins = vm::addFreeCoins,
                        onPurchaseItem = vm::purchaseStoreItem,
                        onEquipFrame = vm::equipFrame,
                        onRedeemCode = vm::redeemCdKey,
                        onUpdateSettings = vm::updateSettings,
                        onSignOut = onSignOut,
                        onShowToast = vm::showToast,
                    )
                }
            }
        }

        // Full-Screen Immersive Overlays
        var loadedGameScreen by remember { mutableStateOf<OverlayScreen?>(null) }
        val gameScreens = remember {
            setOf(
                OverlayScreen.GREEDY_STAR,
                OverlayScreen.GREEDY_ELEPHANT,
                OverlayScreen.FRUIT_PARTY,
                OverlayScreen.DRAGON_TIGER,
                OverlayScreen.LUCKY_WHEEL,
                OverlayScreen.ROULETTE,
            )
        }
        LaunchedEffect(state.overlayScreen) {
            if (state.overlayScreen !in gameScreens) {
                loadedGameScreen = null
            }
        }

        AnimatedContent(
            targetState = state.overlayScreen,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "overlay_switch",
        ) { screen ->
            if (screen in gameScreens && loadedGameScreen != screen) {
                GameLoadingOverlay(
                    gameScreen = screen,
                    onLoaded = { loadedGameScreen = screen },
                )
            } else when (screen) {
                OverlayScreen.NONE -> Unit
                OverlayScreen.LIVE_ROOM -> LiveRoomScreen(
                    state = state,
                    onCloseRoom = vm::closeOverlay,
                    onCloseBoard = vm::closeCurrentBoard,
                    onOpenOverlay = vm::openOverlay,
                    onToggleFollow = vm::toggleRoomFollow,
                    onToggleBoss = vm::toggleBossBanner,
                    onTogglePk = vm::togglePkMode,
                    onToggleMic = vm::toggleMicMute,
                    onTakeMic = vm::takeMicSeat,
                    onLeaveMic = vm::leaveMicSeat,
                    onToggleLockMic = vm::toggleLockMicSeat,
                    onInviteMic = vm::inviteFriendToMic,
                    onSelectChatTab = vm::setRoomChatTab,
                    onSendMessage = { vm.sendRoomMessage(it) },
                    onSendGift = vm::sendGift,
                    onEmitReaction = vm::emitReaction,
                    onAddFreeCoins = vm::addFreeCoins,
                    onShareToast = vm::showToast,
                    onClaimRocketXp = vm::claimRocketXpDrop,
                    onDismissRocketXp = vm::dismissRoomXpDrop,
                    onUpdateBoardSettings = vm::updateBoardSettings,
                    onToggleRoomLock = { vm.toggleRoomLock() },
                    onToggleAllMicMute = vm::toggleAllMicMute,
                    onToggleParticipantMicMute = vm::toggleParticipantMicMute,
                    onGrantAdmin = vm::grantRoomAdmin,
                    onRevokeAdmin = vm::revokeRoomAdmin,
                    onKickUser = vm::kickFromRoom,
                    onUnkickUser = vm::unkickFromRoom,
                    onOpenUserProfile = vm::openUserProfile,
                    onCloseUserProfile = vm::closeUserProfile,
                    onBlockUser = vm::blockUser,
                )
                OverlayScreen.GREEDY_STAR -> GreedyStarScreen(
                    state = state,
                    onClose = vm::closeOverlay,
                    onSelectChip = vm::selectGreedyChip,
                    onPlaceBet = vm::placeGreedyBet,
                    onSpinNow = vm::spinGreedyNow,
                    onAddFreeCoins = vm::addFreeCoins,
                    onToggleSound = {
                        val u = state.user
                        vm.updateSettings(!u.soundEnabled, u.vibrationEnabled, u.notificationsEnabled, u.language)
                    },
                )
                OverlayScreen.GREEDY_ELEPHANT -> GreedyElephantScreen(
                    state = state,
                    onClose = vm::closeOverlay,
                    onSpendCoins = vm::spendGameCoins,
                    onAwardCoins = vm::awardGameCoins,
                    onAddFreeCoins = vm::addFreeCoins,
                    onToggleSound = {
                        val u = state.user
                        vm.updateSettings(!u.soundEnabled, u.vibrationEnabled, u.notificationsEnabled, u.language)
                    },
                )
                OverlayScreen.FRUIT_PARTY -> FruitPartyScreen(
                    state = state,
                    onClose = vm::closeOverlay,
                    onSpendCoins = vm::spendGameCoins,
                    onAwardCoins = vm::awardGameCoins,
                    onAddFreeCoins = vm::addFreeCoins,
                    onContributeJackpot = vm::contributeFruitJackpot,
                    onAdminFundJackpot = { vm.adminFundFruitJackpot(50_000L) },
                    onAwardJackpot = vm::awardFruitJackpotIfEligible,
                    onAdvanceBonusRound = vm::advanceFruitBonusRound,
                    onToggleSound = {
                        val u = state.user
                        vm.updateSettings(!u.soundEnabled, u.vibrationEnabled, u.notificationsEnabled, u.language)
                    },
                )
                OverlayScreen.DRAGON_TIGER -> DragonTigerScreen(
                    state = state,
                    onClose = vm::closeOverlay,
                    onSpendCoins = vm::spendGameCoins,
                    onAwardCoins = vm::awardGameCoins,
                    onAddFreeCoins = vm::addFreeCoins,
                    onToggleSound = {
                        val u = state.user
                        vm.updateSettings(!u.soundEnabled, u.vibrationEnabled, u.notificationsEnabled, u.language)
                    },
                )
                OverlayScreen.LUCKY_WHEEL -> LuckyWheelScreen(
                    state = state,
                    onClose = vm::closeOverlay,
                    onSpendCoins = vm::spendGameCoins,
                    onAwardCoins = vm::awardGameCoins,
                    onAddFreeCoins = vm::addFreeCoins,
                    onToggleSound = {
                        val u = state.user
                        vm.updateSettings(!u.soundEnabled, u.vibrationEnabled, u.notificationsEnabled, u.language)
                    },
                )
                OverlayScreen.ROULETTE -> RouletteScreen(
                    state = state,
                    onClose = vm::closeOverlay,
                    onSpendCoins = vm::spendGameCoins,
                    onAwardCoins = vm::awardGameCoins,
                    onAddFreeCoins = vm::addFreeCoins,
                    onToggleSound = {
                        val u = state.user
                        vm.updateSettings(!u.soundEnabled, u.vibrationEnabled, u.notificationsEnabled, u.language)
                    },
                )
                OverlayScreen.LEADERBOARD -> LeaderboardScreen(
                    state = state,
                    onSelectPeriod = vm::setLeaderboardPeriod,
                    onBack = vm::closeOverlay,
                )
                OverlayScreen.SVIP -> SvipScreen(
                    state = state,
                    onActivateTier = vm::activateSvip,
                    onBack = vm::closeOverlay,
                )
                OverlayScreen.EVENTS -> EventsScreen(
                    state = state,
                    onAttackDragon = { vm.attackDragon() },
                    onClaimReward = vm::claimEventReward,
                    onBack = vm::closeOverlay,
                )
                OverlayScreen.WALLET -> WalletScreen(
                    state = state,
                    onClose = vm::closeOverlay,
                    onExchangeDiamonds = vm::exchangeDiamondsForCoins,
                    onAddFreeCoins = vm::addFreeCoins,
                    onShowToast = vm::showToast,
                )
                OverlayScreen.SETTINGS -> SettingsScreen(
                    state = state,
                    onClose = vm::closeOverlay,
                    onUpdateNotifications = vm::updateNotificationSettings,
                    onSelectLanguage = vm::setAppLanguage,
                    onUpdateBoundContact = vm::updateBoundContact,
                    onBlockUser = vm::blockUser,
                    onUnblockUser = vm::unblockUser,
                    onSubmitFeedback = vm::submitFeedback,
                    onSignOut = onSignOut,
                )
                OverlayScreen.MEDALS -> MedalOfHonorScreen(
                    state = state,
                    onClose = vm::closeOverlay,
                    onToggleEquip = vm::toggleEquipMedal,
                    onUnlockTier = vm::unlockMedalTierWithCoins,
                )
            }
        }

        // Global Live-Streaming Rocket Banner across ALL screens & boards
        val globalLaunch = state.activeGlobalLaunch
        AnimatedVisibility(
            visible = state.showGlobalRocketBanner && globalLaunch != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 4.dp),
        ) {
            if (globalLaunch != null) {
                GlobalRocketBroadcastBanner(
                    launch = globalLaunch,
                    onTapJoin = { vm.onTapGlobalRocketBanner(globalLaunch) },
                    onDismiss = vm::dismissGlobalRocketBanner,
                )
            }
        }
    }
    }
}

@Composable
private fun StarPartyBottomBar(
    activeTab: BottomTab,
    unreadInbox: Int,
    onSelectTab: (BottomTab) -> Unit,
) {
    val strings = LocalAppStrings.current
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 4.dp,
        windowInsets = WindowInsets.navigationBars,
    ) {
        NavigationBarItem(
            selected = activeTab == BottomTab.ROOMS,
            onClick = { onSelectTab(BottomTab.ROOMS) },
            icon = {
                Icon(
                    imageVector = if (activeTab == BottomTab.ROOMS) Icons.Rounded.Home else Icons.Outlined.Home,
                    contentDescription = strings.navRooms,
                )
            },
            label = { Text(strings.navRooms, maxLines = 1) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = StarMint,
                selectedTextColor = StarTealDark,
                indicatorColor = Color(0xFFD9F7EF),
                unselectedIconColor = Color(0xFF9AA2B4),
            ),
            modifier = Modifier.testTag("nav_rooms"),
        )
        NavigationBarItem(
            selected = activeTab == BottomTab.GAMES,
            onClick = { onSelectTab(BottomTab.GAMES) },
            icon = {
                Icon(
                    imageVector = if (activeTab == BottomTab.GAMES) Icons.Rounded.Extension else Icons.Outlined.Extension,
                    contentDescription = strings.navGames,
                )
            },
            label = { Text(strings.navGames, maxLines = 1) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = StarMint,
                selectedTextColor = StarTealDark,
                indicatorColor = Color(0xFFD9F7EF),
                unselectedIconColor = Color(0xFF9AA2B4),
            ),
            modifier = Modifier.testTag("nav_games"),
        )
        NavigationBarItem(
            selected = activeTab == BottomTab.INBOX,
            onClick = { onSelectTab(BottomTab.INBOX) },
            icon = {
                BadgedBox(
                    badge = {
                        if (unreadInbox > 0) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(StarCoral),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = unreadInbox.coerceAtMost(99).toString(),
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (activeTab == BottomTab.INBOX) Icons.Rounded.ChatBubble else Icons.Outlined.ChatBubbleOutline,
                        contentDescription = strings.navInbox,
                    )
                }
            },
            label = { Text(strings.navInbox, maxLines = 1) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = StarMint,
                selectedTextColor = StarTealDark,
                indicatorColor = Color(0xFFD9F7EF),
                unselectedIconColor = Color(0xFF9AA2B4),
            ),
            modifier = Modifier.testTag("nav_inbox"),
        )
        NavigationBarItem(
            selected = activeTab == BottomTab.PROFILE,
            onClick = { onSelectTab(BottomTab.PROFILE) },
            icon = {
                Icon(
                    imageVector = if (activeTab == BottomTab.PROFILE) Icons.Rounded.SentimentSatisfiedAlt else Icons.Outlined.SentimentSatisfied,
                    contentDescription = strings.navMe,
                )
            },
            label = { Text(strings.navMe, maxLines = 1) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = StarMint,
                selectedTextColor = StarTealDark,
                indicatorColor = Color(0xFFD9F7EF),
                unselectedIconColor = Color(0xFF9AA2B4),
            ),
            modifier = Modifier.testTag("nav_profile"),
        )
    }
}
