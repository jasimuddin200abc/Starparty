package com.example.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BoardDoc
import com.example.data.BoardMessageDoc
import com.example.data.MedalCatalog
import com.example.data.RocketLaunchDoc
import com.example.data.StarPartyPreferences
import com.example.data.StarPartyRepository
import com.example.data.StarPartySeedData
import com.example.model.*
import com.example.util.AppLanguage
import com.example.util.AppLocalizer
import com.example.util.CountryInfo
import com.example.util.CountryUtils
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

data class StarPartyUiState(
    val activeTab: BottomTab = BottomTab.ROOMS,
    val roomFilterTab: Int = 1, // 0 = My Boards, 1 = All Live Boards
    val overlayScreen: OverlayScreen = OverlayScreen.NONE,
    val previousOverlay: OverlayScreen = OverlayScreen.NONE,
    val searchQuery: String = "",
    val isSearchOpen: Boolean = false,
    val selectedCountryFilter: String? = null, // null = All Countries
    val detectedCountry: CountryInfo = CountryUtils.infoForCode("BD"),
    val user: UserProfile = UserProfile(),
    val rooms: List<VoiceRoom> = emptyList(),
    val isLoadingBoards: Boolean = true,
    val boardsError: String? = null,
    val currentRoomId: String? = null,
    val roomMessages: List<RoomMessage> = emptyList(),
    val roomChatTab: Int = 0, // 0 = All, 1 = Chat
    val isMicMuted: Boolean = true,
    val showBossInRoom: Boolean = false,
    val isPkMode: Boolean = false,
    val pkRedScore: Long = 0L,
    val pkBlueScore: Long = 0L,
    val pkSecondsLeft: Int = 180,
    val activeGiftEffect: ActiveGiftEffect? = null,
    val floatingReactions: List<FloatingReaction> = emptyList(),
    val greedyGame: GreedyGameState = GreedyGameState(),
    val leaderboardPeriod: LeaderboardPeriod = LeaderboardPeriod.DAILY,
    val ownedFrames: Set<FrameStyle> = setOf(FrameStyle.GOLDEN_CROWN),
    val frameDaysByStyle: Map<FrameStyle, Int> = mapOf(FrameStyle.GOLDEN_CROWN to 999),
    val ownedStoreIds: Set<String> = emptySet(),
    val bagItems: List<BagItem> = StarPartySeedData.initialBag,
    val medals: List<MedalItem> = StarPartySeedData.initialMedals,
    val redeemedCodes: Set<String> = emptySet(),
    val dailyCheckInClaimed: Boolean = false,
    val dragonProgress: Float = 0.33f,
    val dragonDamage: Long = 33_120_000L,
    val dragonSecondsLeft: Int = 559,
    val eventRewards: List<EventRewardItem> = StarPartySeedData.eventRewards,
    val inboxThreads: List<InboxThread> = StarPartySeedData.inboxThreads,
    val toastMessage: String? = null,
    val currentUserId: String = "",
    val isAdmin: Boolean = false,
    val fruitJackpotPool: Long = FRUIT_JACKPOT_BASE_POOL,
    val fruitRoundsUntilBonus: Int = 6,
    val fruitActiveBonusMult: Int = 1,
    val roomRocket: RoomRocketState = RoomRocketState(),
    val activeGlobalLaunch: GlobalRocketLaunch? = null,
    val showGlobalRocketBanner: Boolean = false,
    val roomXpDropLaunch: GlobalRocketLaunch? = null,
    val claimedVisitorLaunchIds: Set<String> = emptySet(),
    val activeGameWinBanner: GameWinBanner? = null,
    val walletRecords: List<WalletRecord> = emptyList(),
    val blockedUsers: List<BlockedUserEntry> = emptyList(),
    val feedbackSubmittedCount: Int = 0,
    val equippedMedalIds: List<String> = listOf("svip_1", "vip_1", "cp_1"),
    val giftSendCounts: Map<String, Int> = emptyMap(),
    val roomActionLogsByBoard: Map<String, List<RoomActionLogEntry>> = emptyMap(),
    val roomAdminNamesByBoard: Map<String, Map<String, String>> = emptyMap(),
    val roomKickedNamesByBoard: Map<String, Map<String, String>> = emptyMap(),
    val inspectedUser: InspectedUserProfile? = null,
) {
    val currentRoom: VoiceRoom?
        get() = rooms.firstOrNull { it.id == currentRoomId }

    val unreadInboxCount: Int
        get() = inboxThreads.sumOf { it.unreadCount }

    val activeCountries: List<CountryInfo>
        get() = rooms.map { it.countryCode }.distinct().sorted().map { CountryUtils.infoForCode(it) }

    val filteredRooms: List<VoiceRoom>
        get() = rooms.filter { room ->
            val matchesTab = if (roomFilterTab == 0) {
                room.hostUid == currentUserId || room.isFollowed
            } else true
            val matchesCountry = selectedCountryFilter == null ||
                room.countryCode.equals(selectedCountryFilter, ignoreCase = true)
            val matchesQuery = searchQuery.isBlank() ||
                room.title.contains(searchQuery, ignoreCase = true) ||
                room.hostName.contains(searchQuery, ignoreCase = true) ||
                room.countryName.contains(searchQuery, ignoreCase = true) ||
                room.countryCode.contains(searchQuery, ignoreCase = true) ||
                room.category.contains(searchQuery, ignoreCase = true)
            matchesTab && matchesCountry && matchesQuery
        }
}

class StarPartyViewModel(
    private val repository: StarPartyRepository,
    private val currentUserId: String,
    initialDisplayName: String,
    detectedCountry: CountryInfo,
    isAdmin: Boolean = false,
    private val preferences: StarPartyPreferences? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        StarPartyUiState(
            currentUserId = currentUserId,
            isAdmin = isAdmin,
            detectedCountry = detectedCountry,
            user = UserProfile(
                name = initialDisplayName.ifBlank { "Star Player" },
                uid = "1000",
                numericId = 1000L,
                level = 1,
                countryCode = detectedCountry.code,
                countryName = detectedCountry.name,
            ),
        )
    )
    val uiState: StateFlow<StarPartyUiState> = _uiState.asStateFlow()

    private var greedyTickerJob: Job? = null
    private var pkTickerJob: Job? = null
    private var dragonTickerJob: Job? = null
    private var messageListenerJob: Job? = null
    private var effectIdCounter = 1L

    // Track local seat states (mic seats taken in session) per board
    private val localSeatsByBoard = mutableMapOf<String, List<MicSeat>>()
    // Track per-room Rocket progression (Lv.1 2M -> Lv.5 10M, resets to 0 on each launch)
    private val rocketsByBoard = mutableMapOf<String, RoomRocketState>()
    private val seenGlobalLaunchIds = mutableSetOf<String>()
    private var globalBannerHideJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(
                displayName = initialDisplayName.ifBlank { "Star Player" },
                countryCode = detectedCountry.code,
                countryName = detectedCountry.name,
            )
        }
        observeProfile()
        observePreferences()
        observeBoards()
        observeGlobalRocketLaunches()
        startDragonEventTimer()
    }

    private fun observePreferences() {
        val prefs = preferences ?: return
        viewModelScope.launch {
            prefs.profileFlow.collect { saved ->
                val lang = AppLocalizer.findLanguage(saved.languageCode.ifBlank { saved.language })
                val parsedBlocked = saved.blockedUsersRaw.mapNotNull { raw ->
                    val parts = raw.split("|")
                    val uid = parts.getOrNull(0)?.trim().orEmpty()
                    if (uid.isEmpty()) null
                    else BlockedUserEntry(
                        uid = uid,
                        name = parts.getOrNull(1)?.trim().orEmpty().ifBlank { "User $uid" },
                    )
                }
                val parsedGiftCounts = saved.giftSendCountsRaw.mapNotNull { raw ->
                    val parts = raw.split(":")
                    val id = parts.getOrNull(0)?.trim().orEmpty()
                    val count = parts.getOrNull(1)?.toIntOrNull()
                    if (id.isNotEmpty() && count != null) id to count else null
                }.toMap()
                _uiState.update { cur ->
                    cur.copy(
                        user = cur.user.copy(
                            soundEnabled = saved.soundEnabled,
                            vibrationEnabled = saved.vibrationEnabled,
                            notificationsEnabled = saved.notificationsEnabled,
                            roomAlertsEnabled = saved.roomAlertsEnabled,
                            giftAlertsEnabled = saved.giftAlertsEnabled,
                            boundContact = saved.boundContact,
                            language = lang.nativeName,
                            languageCode = lang.code,
                            vipTier = maxOf(cur.user.vipTier, saved.vipTier),
                            svipTier = maxOf(cur.user.svipTier, saved.svipTier),
                            cpLevel = maxOf(cur.user.cpLevel, saved.cpLevel),
                            announcement = saved.announcement.ifBlank { cur.user.announcement },
                            avatarUri = saved.avatarUri.ifBlank { cur.user.avatarUri },
                            bgImageUri = saved.bgImageUri.ifBlank { cur.user.bgImageUri },
                            numericId = if (saved.numericId >= 1000L) saved.numericId else cur.user.numericId,
                            uid = if (saved.numericId >= 1000L) saved.numericId.toString() else cur.user.uid,
                        ),
                        blockedUsers = parsedBlocked,
                        equippedMedalIds = saved.equippedMedalIds,
                        giftSendCounts = if (parsedGiftCounts.isNotEmpty()) parsedGiftCounts else cur.giftSendCounts,
                    )
                }
            }
        }
    }

    private fun observeProfile() {
        viewModelScope.launch {
            repository.observeUserProfile(currentUserId)
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    emit(null)
                }
                .collect { doc ->
                    if (doc != null) {
                        val frame = FrameStyle.entries.firstOrNull { it.name == doc.equippedFrame }
                            ?: FrameStyle.GOLDEN_CROWN
                        val nowMs = System.currentTimeMillis()
                        val weekMs = 7L * 24L * 60L * 60L * 1000L
                        var pendingCents = doc.pendingWeeklyCents.coerceAtLeast(0L)
                        var salaryCents = doc.salaryAccountCents.coerceAtLeast(0L)
                        var lastSettledMs = if (doc.lastSalarySettlementMs > 0L) doc.lastSalarySettlementMs else nowMs
                        var newSettlementRecord: WalletRecord? = null

                        // Auto-settle weekly salary into Salary Account every 7 days
                        if (doc.lastSalarySettlementMs > 0L && nowMs - lastSettledMs >= weekMs) {
                            if (pendingCents > 0L) {
                                val settled = pendingCents
                                salaryCents += settled
                                pendingCents = 0L
                                newSettlementRecord = WalletRecord(
                                    id = "sal_${nowMs}",
                                    type = WalletRecordType.SALARY,
                                    title = "Weekly Salary Settled",
                                    amountText = "+${formatDollars(settled)}",
                                    subtitle = "Moved to Salary Account",
                                    timestampMs = nowMs,
                                )
                            }
                            lastSettledMs = nowMs
                            viewModelScope.launch {
                                repository.updateUserProfile(
                                    pendingWeeklyCents = pendingCents,
                                    salaryAccountCents = salaryCents,
                                    lastSalarySettlementMs = lastSettledMs,
                                )
                            }
                        } else if (doc.lastSalarySettlementMs <= 0L) {
                            viewModelScope.launch {
                                repository.updateUserProfile(lastSalarySettlementMs = nowMs)
                            }
                        }

                        val giftLevelInfo = LevelProgression.fromTotalGiftCoins(doc.totalGiftCoinsSent.coerceAtLeast(0L))
                        val computedLevel = maxOf(giftLevelInfo.level, doc.level.toInt().coerceIn(1, LevelProgression.MAX_LEVEL))
                        val resolvedNumId = when {
                            doc.numericId >= 1000L -> doc.numericId
                            _uiState.value.user.numericId >= 1000L -> _uiState.value.user.numericId
                            else -> 1000L
                        }
                        if (doc.numericId >= 1000L) {
                            viewModelScope.launch { preferences?.saveProfileExtras(numericId = doc.numericId) }
                        }

                        _uiState.update { cur ->
                            cur.copy(
                                user = cur.user.copy(
                                    name = doc.displayName.ifBlank { cur.user.name },
                                    numericId = resolvedNumId,
                                    uid = resolvedNumId.toString(),
                                    announcement = doc.announcement.ifBlank { cur.user.announcement },
                                    avatarUri = doc.avatarUri.ifBlank { cur.user.avatarUri },
                                    bgImageUri = doc.bgImageUri.ifBlank { cur.user.bgImageUri },
                                    coins = doc.coins,
                                    diamonds = doc.diamonds.coerceAtLeast(0L),
                                    pendingWeeklyCents = pendingCents,
                                    salaryAccountCents = salaryCents,
                                    lastSalarySettlementMs = lastSettledMs,
                                    totalGiftCoinsSent = doc.totalGiftCoinsSent.coerceAtLeast(0L),
                                    level = computedLevel,
                                    xpProgress = giftLevelInfo.progress,
                                    equippedFrame = frame,
                                    countryCode = doc.countryCode.ifBlank { cur.detectedCountry.code },
                                    countryName = doc.countryName.ifBlank { cur.detectedCountry.name },
                                ),
                                ownedFrames = cur.ownedFrames + frame,
                                walletRecords = if (newSettlementRecord != null) {
                                    listOf(newSettlementRecord) + cur.walletRecords
                                } else cur.walletRecords,
                            )
                        }
                    }
                }
        }
    }

    private fun observeBoards() {
        viewModelScope.launch {
            repository.observeActiveBoards(countryFilter = null)
                .map<List<BoardDoc>, Pair<List<BoardDoc>, String?>> { it to null }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    emit(emptyList<BoardDoc>() to (fsError?.message ?: error.message ?: "Unable to load live boards"))
                }
                .collect { (docs, errMsg) ->
                    val mapped = docs.map { doc -> doc.toVoiceRoom() }
                    _uiState.update { cur ->
                        val activeExists = cur.currentRoomId == null || mapped.any { it.id == cur.currentRoomId }
                        cur.copy(
                            rooms = mapped,
                            isLoadingBoards = false,
                            boardsError = errMsg,
                            overlayScreen = if (!activeExists && cur.overlayScreen == OverlayScreen.LIVE_ROOM) {
                                OverlayScreen.NONE
                            } else cur.overlayScreen,
                            currentRoomId = if (!activeExists) null else cur.currentRoomId,
                        )
                    }
                }
        }
    }

    private fun RocketLaunchDoc.toGlobalLaunch(): GlobalRocketLaunch {
        val catchersList = catcherUids.mapIndexed { idx, uid ->
            RocketCatcher(
                uid = uid,
                name = catcherNames.getOrNull(idx) ?: "Player",
                rank = idx + 1,
            )
        }
        return GlobalRocketLaunch(
            id = id,
            boardId = boardId,
            boardTitle = boardTitle,
            hostName = hostName,
            launcherName = launcherName,
            rocketLevel = rocketLevel.toInt().coerceIn(1, 5),
            targetCoins = targetCoins,
            xpReward = xpReward,
            catchers = catchersList,
            createdAtMillis = (createdAt?.seconds ?: (System.currentTimeMillis() / 1000L)) * 1000L,
        )
    }

    private fun observeGlobalRocketLaunches() {
        viewModelScope.launch {
            repository.observeRecentRocketLaunches()
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    emit(emptyList())
                }
                .collect { docs ->
                    if (docs.isEmpty()) return@collect
                    val launches = docs.map { it.toGlobalLaunch() }
                    val nowMs = System.currentTimeMillis()

                    // Keep currently displayed global & room drop synced with live catcher slots
                    _uiState.update { cur ->
                        val updatedGlobal = cur.activeGlobalLaunch?.let { active ->
                            launches.firstOrNull { it.id == active.id } ?: active
                        }
                        val updatedDrop = cur.roomXpDropLaunch?.let { drop ->
                            launches.firstOrNull { it.id == drop.id } ?: drop
                        }
                        cur.copy(
                            activeGlobalLaunch = updatedGlobal,
                            roomXpDropLaunch = updatedDrop,
                        )
                    }

                    // Show top streaming banner for fresh launches (within 120s) not yet seen
                    val newest = launches.first()
                    val isFresh = (nowMs - newest.createdAtMillis) in -10_000L..120_000L
                    if (isFresh && seenGlobalLaunchIds.add(newest.id)) {
                        _uiState.update { cur ->
                            cur.copy(
                                activeGlobalLaunch = newest,
                                showGlobalRocketBanner = true,
                                roomXpDropLaunch = if (cur.currentRoomId == newest.boardId) newest else cur.roomXpDropLaunch,
                            )
                        }
                        scheduleGlobalBannerAutoHide(newest.id)
                    }
                }
        }
    }

    private fun scheduleGlobalBannerAutoHide(launchId: String) {
        globalBannerHideJob?.cancel()
        globalBannerHideJob = viewModelScope.launch {
            delay(18_000L)
            _uiState.update { cur ->
                if (cur.activeGlobalLaunch?.id == launchId) {
                    cur.copy(showGlobalRocketBanner = false)
                } else cur
            }
        }
    }

    private fun BoardDoc.toVoiceRoom(): VoiceRoom {
        val parsedColor = try {
            Color(android.graphics.Color.parseColor(hostColorHex))
        } catch (_: Exception) {
            Color(0xFF14C99E)
        }
        val theme = when (category) {
            "PK" -> RoomTheme.DRAGON_EMBER
            "CP" -> RoomTheme.COUPLE_ROSE
            "Music" -> RoomTheme.SUNSET_VIBE
            "Official" -> RoomTheme.FESTIVE_GOLD
            "Chill" -> RoomTheme.MINT_CHILL
            else -> RoomTheme.OCEAN_NEON
        }
        val existingSeats = localSeatsByBoard[id]
        val seats = existingSeats ?: (
            listOf(
                MicSeat(
                    index = 0,
                    occupant = RoomParticipant(
                        id = hostUid,
                        displayId = if (hostUid == currentUserId) _uiState.value.user.uid else "",
                        name = hostName,
                        initials = hostInitials,
                        avatarColor = parsedColor,
                        avatarUri = if (hostUid == currentUserId) _uiState.value.user.avatarUri else "",
                        announcement = if (hostUid == currentUserId) _uiState.value.user.announcement else announcement,
                        level = hostLevel.toInt().coerceAtLeast(1),
                        frame = if (hostUid == currentUserId) _uiState.value.user.equippedFrame else FrameStyle.GOLDEN_CROWN,
                        svipLabel = null,
                        isSpeaking = !allMicMuted,
                        isMuted = allMicMuted,
                        isAdmin = true,
                        hearts = 0,
                        countryCode = countryCode,
                    ),
                    isUserSeated = (hostUid == currentUserId),
                )
            ) + (1..8).map { MicSeat(index = it) }
        )
        localSeatsByBoard[id] = seats
        return VoiceRoom(
            id = id,
            uid = roomCode.ifBlank { id.take(6).uppercase() },
            hostUid = hostUid,
            title = title,
            hostName = hostName,
            hostLevel = hostLevel.toInt().coerceAtLeast(1),
            hostInitials = hostInitials,
            hostColor = parsedColor,
            countryCode = countryCode,
            countryName = countryName,
            viewerCount = viewerCount.toInt().coerceAtLeast(0),
            trophyPoints = if (pkActive) "PK" else "LIVE",
            badgeTop = if (pkActive) "PK" else "LIVE",
            isPkActive = pkActive,
            isFollowed = (hostUid == currentUserId),
            theme = theme,
            useBannerImage = (category == "Official"),
            useDragonImage = (category == "PK"),
            seats = seats,
            category = category,
            announcement = announcement,
            coverImageUri = coverImageUri,
            isLocked = isLocked,
            lockPin = lockPin,
            allMicMuted = allMicMuted,
            adminUids = adminUids,
            kickedUids = kickedUids,
        )
    }

    private fun observeMessagesForBoard(boardId: String) {
        messageListenerJob?.cancel()
        messageListenerJob = viewModelScope.launch {
            repository.observeBoardMessages(boardId)
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    emit(emptyList<BoardMessageDoc>())
                }
                .collect { docs ->
                    val mapped = docs.map { d ->
                        RoomMessage(
                            id = d.id,
                            senderUid = d.senderUid,
                            senderDisplayId = if (d.senderUid == currentUserId) _uiState.value.user.uid else "",
                            senderName = d.senderName,
                            senderInitials = d.senderInitials,
                            senderColor = Color(0xFF14C99E),
                            senderAvatarUri = if (d.senderUid == currentUserId) _uiState.value.user.avatarUri else "",
                            text = d.text,
                            kind = ChatKind.entries.firstOrNull { it.name == d.kind } ?: ChatKind.CHAT,
                            level = d.senderLevel.toInt().coerceAtLeast(1),
                        )
                    }
                    _uiState.update { it.copy(roomMessages = mapped) }
                }
        }
    }

    fun selectTab(tab: BottomTab) {
        _uiState.update { it.copy(activeTab = tab, overlayScreen = OverlayScreen.NONE) }
        stopGreedyTicker()
    }

    fun setRoomFilterTab(index: Int) {
        _uiState.update { it.copy(roomFilterTab = index) }
    }

    fun selectCountryFilter(countryCode: String?) {
        _uiState.update { it.copy(selectedCountryFilter = countryCode) }
    }

    fun toggleSearch() {
        _uiState.update {
            it.copy(
                isSearchOpen = !it.isSearchOpen,
                searchQuery = if (it.isSearchOpen) "" else it.searchQuery,
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun openOverlay(screen: OverlayScreen) {
        _uiState.update {
            it.copy(
                previousOverlay = if (it.overlayScreen == OverlayScreen.LIVE_ROOM) OverlayScreen.LIVE_ROOM else OverlayScreen.NONE,
                overlayScreen = screen,
            )
        }
        if (screen == OverlayScreen.GREEDY_STAR) {
            startGreedyTicker()
        } else if (screen != OverlayScreen.LIVE_ROOM) {
            stopGreedyTicker()
        }
    }

    fun closeOverlay() {
        val prev = _uiState.value.previousOverlay
        val current = _uiState.value.overlayScreen
        if (current == OverlayScreen.GREEDY_STAR) {
            stopGreedyTicker()
        }
        val isGameScreen = current in setOf(
            OverlayScreen.GREEDY_STAR,
            OverlayScreen.GREEDY_ELEPHANT,
            OverlayScreen.FRUIT_PARTY,
            OverlayScreen.DRAGON_TIGER,
            OverlayScreen.LUCKY_WHEEL,
            OverlayScreen.ROULETTE,
        )
        if (isGameScreen) {
            // Exiting any game always opens the Games page displaying all games
            _uiState.update {
                it.copy(
                    overlayScreen = OverlayScreen.NONE,
                    previousOverlay = OverlayScreen.NONE,
                    activeTab = BottomTab.GAMES,
                )
            }
        } else if (prev == OverlayScreen.LIVE_ROOM && current != OverlayScreen.LIVE_ROOM) {
            _uiState.update { it.copy(overlayScreen = OverlayScreen.LIVE_ROOM, previousOverlay = OverlayScreen.NONE) }
        } else {
            val exitingRoomId = if (current == OverlayScreen.LIVE_ROOM) _uiState.value.currentRoomId else null
            if (exitingRoomId != null) {
                viewModelScope.launch { repository.adjustBoardViewers(exitingRoomId, -1L) }
                messageListenerJob?.cancel()
            }
            stopPkTicker()
            _uiState.update {
                it.copy(
                    overlayScreen = OverlayScreen.NONE,
                    previousOverlay = OverlayScreen.NONE,
                    currentRoomId = if (exitingRoomId != null) null else it.currentRoomId,
                )
            }
        }
    }

    fun openRoom(roomId: String, forcePk: Boolean = false) {
        val target = _uiState.value.rooms.firstOrNull { it.id == roomId }
        if (target == null) {
            showToast("No live board found. Open a board first!")
            return
        }
        val startPk = forcePk || target.isPkActive
        _uiState.update {
            it.copy(
                currentRoomId = roomId,
                overlayScreen = OverlayScreen.LIVE_ROOM,
                previousOverlay = OverlayScreen.NONE,
                isPkMode = startPk,
                pkSecondsLeft = if (startPk) 180 else it.pkSecondsLeft,
                roomMessages = emptyList(),
                roomRocket = rocketsByBoard[roomId] ?: RoomRocketState(),
                isMicMuted = true,
            )
        }
        observeMessagesForBoard(roomId)
        viewModelScope.launch { repository.adjustBoardViewers(roomId, 1L) }
        unlockMedal("m1")
        if (startPk) startPkTicker() else stopPkTicker()
    }

    fun openPkArenaOrToast() {
        val pkBoard = _uiState.value.rooms.firstOrNull { it.isPkActive } ?: _uiState.value.rooms.firstOrNull()
        if (pkBoard != null) {
            openRoom(pkBoard.id, forcePk = true)
        } else {
            selectTab(BottomTab.ROOMS)
            showToast("No live boards yet. Tap + to open a PK board!")
        }
    }

    fun createRoom(title: String, category: String, country: CountryInfo) {
        val user = _uiState.value.user
        val cleanTitle = title.trim().ifEmpty { "${user.name}'s Board" }
        val colorHex = when (category) {
            "PK" -> "#FF5252"
            "CP" -> "#E91E63"
            "Music" -> "#7E57C2"
            "Chill" -> "#00897B"
            else -> "#14C99E"
        }
        viewModelScope.launch {
            val result = repository.createBoard(
                title = cleanTitle,
                category = category,
                hostName = user.name,
                hostLevel = user.level.toLong(),
                hostColorHex = colorHex,
                countryCode = country.code,
                countryName = country.name,
            )
            result.onSuccess { newBoardId ->
                updateUserCountry(country)
                showToast("Board opened from ${country.flag} ${country.name}!")
                _uiState.update {
                    it.copy(
                        currentRoomId = newBoardId,
                        overlayScreen = OverlayScreen.LIVE_ROOM,
                        previousOverlay = OverlayScreen.NONE,
                        isPkMode = (category == "PK"),
                        roomMessages = emptyList(),
                    )
                }
                observeMessagesForBoard(newBoardId)
                repository.sendBoardMessage(
                    boardId = newBoardId,
                    senderName = user.name,
                    senderLevel = user.level.toLong(),
                    countryCode = country.code,
                    text = "Opened a live board from ${country.flag} ${country.name}!",
                    kind = "SYSTEM",
                )
            }.onFailure { err ->
                showToast(err.message ?: "Failed to open board.")
            }
        }
    }

    fun closeCurrentBoard() {
        val room = _uiState.value.currentRoom ?: return
        if (room.hostUid != currentUserId) {
            closeOverlay()
            return
        }
        viewModelScope.launch {
            repository.closeBoard(room.id)
                .onSuccess {
                    messageListenerJob?.cancel()
                    stopPkTicker()
                    _uiState.update {
                        it.copy(
                            overlayScreen = OverlayScreen.NONE,
                            previousOverlay = OverlayScreen.NONE,
                            currentRoomId = null,
                        )
                    }
                    showToast("Your board has been closed.")
                }
                .onFailure { err ->
                    showToast(err.message ?: "Could not close board.")
                }
        }
    }

    fun updateUserCountry(country: CountryInfo) {
        _uiState.update {
            it.copy(
                user = it.user.copy(countryCode = country.code, countryName = country.name),
            )
        }
        viewModelScope.launch {
            repository.updateUserProfile(countryCode = country.code, countryName = country.name)
        }
    }

    fun toggleRoomFollow(roomId: String) {
        _uiState.update { state ->
            state.copy(
                rooms = state.rooms.map {
                    if (it.id == roomId) it.copy(isFollowed = !it.isFollowed) else it
                }
            )
        }
    }

    fun setRoomChatTab(tab: Int) {
        _uiState.update { it.copy(roomChatTab = tab) }
    }

    fun toggleBossBanner() {
        _uiState.update { it.copy(showBossInRoom = !it.showBossInRoom) }
    }

    fun togglePkMode() {
        val room = _uiState.value.currentRoom
        val next = !_uiState.value.isPkMode
        _uiState.update {
            it.copy(
                isPkMode = next,
                pkSecondsLeft = if (next) 180 else it.pkSecondsLeft,
                pkRedScore = if (next) 0L else it.pkRedScore,
                pkBlueScore = if (next) 0L else it.pkBlueScore,
            )
        }
        if (room != null && room.hostUid == currentUserId) {
            viewModelScope.launch { repository.updateBoardPk(room.id, next) }
        }
        if (next) {
            startPkTicker()
            showToast("4v4 PK Battle started!")
        } else {
            stopPkTicker()
        }
    }

    fun toggleMicMute(granted: Boolean = true) {
        if (!granted) {
            showToast("Microphone permission needed to unmute.")
            return
        }
        val nextMuted = !_uiState.value.isMicMuted
        val roomId = _uiState.value.currentRoomId ?: return
        val updatedSeats = (localSeatsByBoard[roomId] ?: emptyList()).map { seat ->
            if (seat.isUserSeated && seat.occupant != null) {
                seat.copy(occupant = seat.occupant.copy(isMuted = nextMuted, isSpeaking = !nextMuted))
            } else seat
        }
        localSeatsByBoard[roomId] = updatedSeats
        _uiState.update { state ->
            state.copy(
                isMicMuted = nextMuted,
                rooms = state.rooms.map { if (it.id == roomId) it.copy(seats = updatedSeats) else it },
            )
        }
    }

    fun takeMicSeat(seatIndex: Int) {
        val state = _uiState.value
        val roomId = state.currentRoomId ?: return
        val user = state.user
        val myParticipant = RoomParticipant(
            id = currentUserId,
            displayId = user.uid,
            name = user.name,
            initials = user.name.take(2).uppercase(),
            avatarColor = Color(0xFF14C99E),
            avatarUri = user.avatarUri,
            announcement = user.announcement,
            level = user.level,
            frame = user.equippedFrame,
            svipLabel = "SVIP${user.svipTier}",
            isSpeaking = !state.isMicMuted,
            isMuted = state.isMicMuted,
            isAdmin = (state.currentRoom?.hostUid == currentUserId || state.currentRoom?.adminUids?.contains(currentUserId) == true),
            hearts = 0,
            countryCode = user.countryCode,
        )
        val currentSeats = localSeatsByBoard[roomId] ?: state.currentRoom?.seats ?: return
        val updatedSeats = currentSeats
            .map { s -> if (s.isUserSeated) s.copy(occupant = null, isUserSeated = false) else s }
            .map { s ->
                if (s.index == seatIndex) s.copy(occupant = myParticipant, isLocked = false, isUserSeated = true) else s
            }
        localSeatsByBoard[roomId] = updatedSeats
        _uiState.update { cur ->
            cur.copy(rooms = cur.rooms.map { if (it.id == roomId) it.copy(seats = updatedSeats) else it })
        }
        unlockMedal("m2")
        showToast("You hopped onto Mic #${seatIndex + 1}!")
    }

    fun leaveMicSeat(seatIndex: Int) {
        val roomId = _uiState.value.currentRoomId ?: return
        val currentSeats = localSeatsByBoard[roomId] ?: return
        val updatedSeats = currentSeats.map { s ->
            if (s.index == seatIndex && s.isUserSeated) s.copy(occupant = null, isUserSeated = false) else s
        }
        localSeatsByBoard[roomId] = updatedSeats
        _uiState.update { cur ->
            cur.copy(rooms = cur.rooms.map { if (it.id == roomId) it.copy(seats = updatedSeats) else it })
        }
        showToast("Left microphone seat.")
    }

    fun toggleLockMicSeat(seatIndex: Int) {
        val roomId = _uiState.value.currentRoomId ?: return
        val currentSeats = localSeatsByBoard[roomId] ?: return
        val updatedSeats = currentSeats.map { s ->
            if (s.index == seatIndex) s.copy(isLocked = !s.isLocked) else s
        }
        localSeatsByBoard[roomId] = updatedSeats
        _uiState.update { cur ->
            cur.copy(rooms = cur.rooms.map { if (it.id == roomId) it.copy(seats = updatedSeats) else it })
        }
    }

    fun inviteFriendToMic(seatIndex: Int) {
        showToast("Invite sent for Mic #${seatIndex + 1}!")
        sendRoomMessage("Invited friends to join Mic #${seatIndex + 1}!", ChatKind.SYSTEM)
    }

    fun sendRoomMessage(text: String, kind: ChatKind = ChatKind.CHAT) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val roomId = _uiState.value.currentRoomId ?: return
        val user = _uiState.value.user
        viewModelScope.launch {
            repository.sendBoardMessage(
                boardId = roomId,
                senderName = user.name,
                senderLevel = user.level.toLong(),
                countryCode = user.countryCode,
                text = clean,
                kind = kind.name,
            )
        }
    }

    fun sendGift(gift: GiftItem, quantity: Int, targetSeatIndex: Int) {
        val totalCost = gift.costCoins * quantity
        val state = _uiState.value
        if (state.user.coins < totalCost) {
            showToast(
                if (state.isAdmin) "Not enough coins. Tap + to refill."
                else "Not enough coins to send this gift."
            )
            return
        }
        val room = state.currentRoom ?: return
        val targetSeat = room.seats.firstOrNull { it.index == targetSeatIndex }
        val recipientName = targetSeat?.occupant?.name ?: room.hostName
        // Lucky Gift random coin-back mechanic!
        var luckyMult = 0
        var luckyWin = 0L
        if (gift.category == GiftCategory.LUCKY) {
            val roll = Random.nextInt(100)
            luckyMult = when {
                roll == 0 -> 100
                roll < 3 -> 50
                roll < 7 -> 25
                roll < 15 -> 10
                roll < 27 -> 5
                roll < 42 -> 2
                else -> 0
            }
            if (luckyMult > 0) {
                luckyWin = totalCost * luckyMult
            }
        }
        val isCoupleGift = gift.category == GiftCategory.COUPLE
        val newCoins = state.user.coins - totalCost + luckyWin
        val newDiamonds = state.user.diamonds + totalCost // 1:1 count into Diamonds
        val oldTotalGiftCoins = state.user.totalGiftCoinsSent
        val newTotalGiftCoins = oldTotalGiftCoins + totalCost
        // 100,000 gift = $0.50 (50 cents), 200,000 gift = $1.00 (100 cents) -> 1 cent per 2,000 gift coins
        val earnedCents = (newTotalGiftCoins / 2_000L) - (oldTotalGiftCoins / 2_000L)
        val newPendingWeeklyCents = state.user.pendingWeeklyCents + earnedCents
        val oldLevel = state.user.level
        val newLevelInfo = LevelProgression.fromTotalGiftCoins(newTotalGiftCoins)
        val newLevel = maxOf(newLevelInfo.level, oldLevel).coerceAtMost(LevelProgression.MAX_LEVEL)
        val leveledUp = newLevel > oldLevel
        val newToday = if (luckyWin > 0L) state.user.todayAcquisition + luckyWin else state.user.todayAcquisition
        val giftRecord = WalletRecord(
            id = "dm_${System.currentTimeMillis()}_${++effectIdCounter}",
            type = WalletRecordType.DIAMOND,
            title = "Gift Sent: ${quantity}x ${gift.name}",
            amountText = "+${formatCoins(totalCost)} 💎",
            subtitle = if (earnedCents > 0L) "Weekly Dollar +${formatDollars(earnedCents)}" else "To $recipientName",
        )

        val effect = ActiveGiftEffect(
            id = ++effectIdCounter,
            senderName = state.user.name,
            recipientName = recipientName,
            gift = gift,
            quantity = quantity,
            totalCoins = totalCost,
            luckyWinCoins = luckyWin,
            luckyMultiplier = luckyMult,
            isCouplePair = isCoupleGift,
        )
        val updatedSeats = (localSeatsByBoard[room.id] ?: room.seats).map { s ->
            if (s.index == targetSeatIndex && s.occupant != null) {
                s.copy(occupant = s.occupant.copy(hearts = s.occupant.hearts + quantity))
            } else s
        }
        localSeatsByBoard[room.id] = updatedSeats

        // Update Room Rocket fuel progression (2M -> 4M -> 6M -> 8M -> 10M, resets to 0 on launch)
        val currentRocket = rocketsByBoard[room.id] ?: RoomRocketState()
        val currentTier = StarPartySeedData.rocketTiers.firstOrNull { it.level == currentRocket.activeLevel }
            ?: StarPartySeedData.rocketTiers.first()
        val fueledCoins = currentRocket.currentCoins + totalCost
        val didLaunch = fueledCoins >= currentTier.targetCoins
        val nextLevel = if (didLaunch) {
            if (currentRocket.activeLevel >= 5) 1 else currentRocket.activeLevel + 1
        } else {
            currentRocket.activeLevel
        }
        val nextTier = StarPartySeedData.rocketTiers.firstOrNull { it.level == nextLevel }
            ?: StarPartySeedData.rocketTiers.first()
        val updatedRocket = if (didLaunch) {
            RoomRocketState(
                activeLevel = nextLevel,
                currentCoins = 0L,
                launchedCount = currentRocket.launchedCount + 1,
                lastLaunchedLevel = currentRocket.activeLevel,
                showLaunchBanner = true,
            )
        } else {
            currentRocket.copy(currentCoins = fueledCoins)
        }
        rocketsByBoard[room.id] = updatedRocket

        val localLaunch = if (didLaunch) {
            GlobalRocketLaunch(
                id = "local_${++effectIdCounter}",
                boardId = room.id,
                boardTitle = room.title,
                hostName = room.hostName,
                launcherName = state.user.name,
                rocketLevel = currentTier.level,
                targetCoins = currentTier.targetCoins,
                xpReward = currentTier.xpReward,
            )
        } else null

        val updatedGiftCounts = state.giftSendCounts.toMutableMap().apply {
            put(gift.id, (get(gift.id) ?: 0) + quantity)
        }.toMap()
        val prevGiftCount = state.giftSendCounts[gift.id] ?: 0
        val newGiftCount = updatedGiftCounts[gift.id] ?: 0
        val unlockedGiftMedal = prevGiftCount < 10 && newGiftCount >= 10
        val newCpLevel = if (isCoupleGift) (state.user.cpLevel + 1).coerceAtMost(8) else state.user.cpLevel
        val unlockedCpMedal = isCoupleGift && newCpLevel > state.user.cpLevel

        val addToRed = targetSeatIndex in listOf(0, 1, 2, 5, 6)
        _uiState.update { cur ->
            cur.copy(
                user = cur.user.copy(
                    coins = newCoins,
                    diamonds = newDiamonds,
                    pendingWeeklyCents = newPendingWeeklyCents,
                    totalGiftCoinsSent = newTotalGiftCoins,
                    level = newLevel,
                    xpProgress = newLevelInfo.progress,
                    todayAcquisition = newToday,
                    cpPartnerName = if (isCoupleGift) recipientName else cur.user.cpPartnerName,
                    cpDays = if (isCoupleGift && cur.user.cpPartnerName != recipientName) 1 else cur.user.cpDays,
                    cpLevel = newCpLevel,
                ),
                giftSendCounts = updatedGiftCounts,
                walletRecords = (listOf(giftRecord) + cur.walletRecords).take(60),
                rooms = cur.rooms.map { if (it.id == room.id) it.copy(seats = updatedSeats) else it },
                activeGiftEffect = effect,
                roomRocket = updatedRocket,
                activeGlobalLaunch = localLaunch ?: cur.activeGlobalLaunch,
                showGlobalRocketBanner = if (localLaunch != null) true else cur.showGlobalRocketBanner,
                roomXpDropLaunch = localLaunch ?: cur.roomXpDropLaunch,
                pkRedScore = if (cur.isPkMode && addToRed) cur.pkRedScore + totalCost else cur.pkRedScore,
                pkBlueScore = if (cur.isPkMode && !addToRed) cur.pkBlueScore + totalCost else cur.pkBlueScore,
            )
        }
        viewModelScope.launch {
            preferences?.saveTiersAndGifts(
                vipTier = state.user.vipTier,
                svipTier = state.user.svipTier,
                cpLevel = newCpLevel,
                giftCounts = updatedGiftCounts,
            )
        }
        if (localLaunch != null) {
            scheduleGlobalBannerAutoHide(localLaunch.id)
        }
        if (unlockedGiftMedal) {
            showToast("🏅 Gift Medal Unlocked: ${gift.name} Star!")
        } else if (unlockedCpMedal) {
            showToast("💞 CP Medal Unlocked: CP Lv.$newCpLevel Love!")
        } else if (leveledUp) {
            showToast("🎉 LEVEL UP! You are now Lv.$newLevel!")
        } else if (luckyWin > 0L) {
            showToast("🍀 LUCKY x$luckyMult! +${formatCoins(luckyWin)} coins back!")
        } else if (isCoupleGift) {
            showToast("💞 Paired with $recipientName via ${gift.name}!")
        } else if (earnedCents > 0L) {
            showToast("💎 +${formatCoins(totalCost)} Diamonds • +${formatDollars(earnedCents)} Dollar!")
        }
        viewModelScope.launch {
            repository.updateUserProfile(
                coins = newCoins,
                diamonds = newDiamonds,
                pendingWeeklyCents = newPendingWeeklyCents,
                totalGiftCoinsSent = newTotalGiftCoins,
                level = newLevel.toLong(),
            )
            val msgText = when {
                luckyWin > 0L -> "Won x$luckyMult (+${formatCoins(luckyWin)} coins) from ${quantity}x ${gift.name}!"
                isCoupleGift -> "💞 paired with $recipientName using ${quantity}x ${gift.name} (${formatCoins(totalCost)} coins)!"
                else -> "sent ${quantity}x ${gift.name} to $recipientName (${formatCoins(totalCost)} coins)"
            }
            repository.sendBoardMessage(
                boardId = room.id,
                senderName = state.user.name,
                senderLevel = state.user.level.toLong(),
                countryCode = state.user.countryCode,
                text = msgText,
                kind = "GIFT_WIN",
            )
            if (didLaunch && localLaunch != null) {
                repository.sendBoardMessage(
                    boardId = room.id,
                    senderName = "STAR Rocket",
                    senderLevel = 1L,
                    countryCode = state.user.countryCode,
                    text = "🚀 Rocket Lv.${currentTier.level} (${formatShortChip(currentTier.targetCoins)}) LAUNCHED! ${formatShortChip(currentTier.xpReward)} XP Drop open for Top 3 catchers — Next: Lv.${nextTier.level} (${formatShortChip(nextTier.targetCoins)})!",
                    kind = "SYSTEM",
                )
                // Publish global rocket launch across all live users/boards
                val published = repository.publishRocketLaunch(
                    boardId = room.id,
                    boardTitle = room.title,
                    hostName = room.hostName,
                    launcherName = state.user.name,
                    rocketLevel = currentTier.level,
                    targetCoins = currentTier.targetCoins,
                    xpReward = currentTier.xpReward,
                )
                published.getOrNull()?.let { remoteId ->
                    seenGlobalLaunchIds.add(remoteId)
                    _uiState.update { cur ->
                        val updatedGlobal = if (cur.activeGlobalLaunch?.id == localLaunch.id) {
                            cur.activeGlobalLaunch.copy(id = remoteId)
                        } else cur.activeGlobalLaunch
                        val updatedDrop = if (cur.roomXpDropLaunch?.id == localLaunch.id) {
                            cur.roomXpDropLaunch.copy(id = remoteId)
                        } else cur.roomXpDropLaunch
                        cur.copy(
                            activeGlobalLaunch = updatedGlobal,
                            roomXpDropLaunch = updatedDrop,
                        )
                    }
                    scheduleGlobalBannerAutoHide(remoteId)
                }
            }
            if (gift.isLuxury) unlockMedal("m3")
            if (state.isPkMode) unlockMedal("m4")
            delay(3200)
            _uiState.update { if (it.activeGiftEffect?.id == effect.id) it.copy(activeGiftEffect = null) else it }
            if (didLaunch) {
                delay(1200)
                val cleared = (rocketsByBoard[room.id] ?: updatedRocket).copy(showLaunchBanner = false)
                rocketsByBoard[room.id] = cleared
                _uiState.update { cur ->
                    if (cur.currentRoomId == room.id) cur.copy(roomRocket = cleared) else cur
                }
            }
        }
    }

    fun dismissGlobalRocketBanner() {
        _uiState.update { it.copy(showGlobalRocketBanner = false) }
    }

    fun dismissRoomXpDrop() {
        _uiState.update { it.copy(roomXpDropLaunch = null) }
    }

    /**
     * Tapping the top global streaming rocket banner jumps straight into the launching board
     * and grants a surprise Visitor Drop reward (coins up to 100K, free gift, or free frame).
     */
    fun onTapGlobalRocketBanner(launch: GlobalRocketLaunch) {
        _uiState.update { cur ->
            val updatedRocket = (rocketsByBoard[launch.boardId] ?: cur.roomRocket).copy(
                lastLaunchedLevel = launch.rocketLevel,
                showLaunchBanner = true,
            )
            rocketsByBoard[launch.boardId] = updatedRocket
            cur.copy(
                showGlobalRocketBanner = false,
                roomXpDropLaunch = launch,
                roomRocket = if (cur.currentRoomId == launch.boardId) updatedRocket else cur.roomRocket,
            )
        }
        val targetRoomExists = _uiState.value.rooms.any { it.id == launch.boardId }
        if (targetRoomExists && _uiState.value.currentRoomId != launch.boardId) {
            openRoom(launch.boardId)
        }
        // Grant one-time Visitor Surprise Drop (Coins max 100K / Free Gift / Free Frame)
        val alreadyClaimed = launch.id in _uiState.value.claimedVisitorLaunchIds
        if (!alreadyClaimed) {
            _uiState.update { it.copy(claimedVisitorLaunchIds = it.claimedVisitorLaunchIds + launch.id) }
            val roll = Random.nextInt(100)
            when {
                roll < 55 -> {
                    val coinOptions = listOf(10_000L, 20_000L, 35_000L, 50_000L, 75_000L, 100_000L)
                    val bonusCoins = coinOptions.random()
                    val newCoins = _uiState.value.user.coins + bonusCoins
                    _uiState.update { cur ->
                        cur.copy(
                            user = cur.user.copy(
                                coins = newCoins,
                                todayAcquisition = cur.user.todayAcquisition + bonusCoins,
                            )
                        )
                    }
                    showToast("🎁 Rocket Visitor Drop: +${formatCoins(bonusCoins)} Free Coins!")
                    viewModelScope.launch { repository.updateUserProfile(coins = newCoins) }
                }
                roll < 82 -> {
                    val giftPool = listOf(
                        "Street Moto (10K)" to Color(0xFFFF6E40),
                        "Superbike X (25K)" to Color(0xFF00E5FF),
                        "Royal Horse (50K)" to Color(0xFFFFB74D),
                        "Diamond Gem (5K)" to Color(0xFF40C4FF),
                        "Rose Bouquet (1K)" to Color(0xFFFF4D7D),
                    )
                    val (giftName, accent) = giftPool.random()
                    _uiState.update { cur ->
                        cur.copy(
                            bagItems = listOf(
                                BagItem("rv_gift_${launch.id}", giftName, "Gift", 1, accent)
                            ) + cur.bagItems
                        )
                    }
                    showToast("🎁 Rocket Visitor Drop: Free $giftName added to Bag!")
                }
                else -> {
                    val framePool = StarPartySeedData.storeItems.filter { it.category == "Frame" && it.frameStyle != null }
                    val picked = framePool.randomOrNull()?.frameStyle ?: FrameStyle.CYBER_GAMER
                    _uiState.update { cur ->
                        val prevDays = cur.frameDaysByStyle[picked] ?: 0
                        cur.copy(
                            ownedFrames = cur.ownedFrames + picked,
                            frameDaysByStyle = cur.frameDaysByStyle + (picked to (prevDays + 15)),
                        )
                    }
                    showToast("🖼️ Rocket Visitor Drop: ${picked.label} Frame (15D) unlocked!")
                }
            }
        }
        viewModelScope.launch {
            delay(3800)
            val cleared = (rocketsByBoard[launch.boardId] ?: _uiState.value.roomRocket).copy(showLaunchBanner = false)
            rocketsByBoard[launch.boardId] = cleared
            _uiState.update { cur ->
                if (cur.currentRoomId == launch.boardId) cur.copy(roomRocket = cleared) else cur
            }
        }
    }

    /**
     * Claims one of the 3 XP Catcher slots for a rocket launch:
     * - Top 1: 1M Free Gift + Free Frame (15D) + Full XP (4M..64M) + 500K Coins + Rocket Entry Ride (15D)
     * - Top 2: Full XP (4M..64M) + 500K Coins
     * - Top 3: Full XP (4M..64M) only
     */
    fun claimRocketXpDrop(launch: GlobalRocketLaunch) {
        val state = _uiState.value
        val activeDrop = if (state.roomXpDropLaunch?.id == launch.id) state.roomXpDropLaunch else launch
        if (activeDrop.catchers.any { it.uid == currentUserId }) {
            showToast("You already claimed XP for this rocket!")
            return
        }
        if (activeDrop.catchers.size >= 3) {
            showToast("All 3 XP catcher slots are already filled!")
            return
        }
        viewModelScope.launch {
            val assignedRank: Int? = if (!activeDrop.id.startsWith("local_")) {
                val res = repository.claimRocketXpSlot(activeDrop.id, state.user.name)
                res.getOrElse { null }
            } else {
                activeDrop.catchers.size + 1
            }

            if (assignedRank == null || assignedRank !in 1..3) {
                showToast("Too late — all 3 XP slots are already claimed!")
                return@launch
            }

            val tier = StarPartySeedData.rocketTiers.firstOrNull { it.level == activeDrop.rocketLevel }
                ?: StarPartySeedData.rocketTiers.first()
            val gainedXp = activeDrop.xpReward
            val coinBonus = when (assignedRank) {
                1, 2 -> 500_000L // 5 Lakh Coins for Top 1 & Top 2
                else -> 0L       // Top 3 gets XP only
            }

            val newCatcher = RocketCatcher(uid = currentUserId, name = state.user.name, rank = assignedRank)
            var updatedCoins = 0L
            var updatedLevel = 1

            _uiState.update { cur ->
                val newTotalXp = cur.user.xpTotal + gainedXp
                val gainedLevels = (gainedXp / 2_000_000L).toInt()
                updatedLevel = (cur.user.level + gainedLevels).coerceIn(1, 500)
                val newProgress = ((newTotalXp % 2_000_000L).toFloat() / 2_000_000f).coerceIn(0f, 1f)
                updatedCoins = cur.user.coins + coinBonus

                val extraBag = mutableListOf<BagItem>()
                var nextOwnedFrames = cur.ownedFrames
                var nextFrameDays = cur.frameDaysByStyle
                if (assignedRank == 1) {
                    extraBag += BagItem("top1_gift_${activeDrop.id}", "Golden Dragon (1M Gift)", "Gift", 1, Color(0xFFE040FB))
                    extraBag += BagItem("top1_entry_${activeDrop.id}", "Rocket Entry Ride (15D)", "Ride", 1, Color(0xFFFFCA28))
                    val f = tier.topFrame
                    nextOwnedFrames = nextOwnedFrames + f
                    nextFrameDays = nextFrameDays + (f to ((nextFrameDays[f] ?: 0) + 15))
                }

                val updatedCatchers = (activeDrop.catchers.filterNot { it.uid == currentUserId } + newCatcher)
                    .sortedBy { it.rank }
                    .take(3)
                val updatedDrop = activeDrop.copy(catchers = updatedCatchers)

                cur.copy(
                    user = cur.user.copy(
                        coins = updatedCoins,
                        todayAcquisition = cur.user.todayAcquisition + coinBonus,
                        xpTotal = newTotalXp,
                        xpProgress = newProgress,
                        level = updatedLevel,
                    ),
                    ownedFrames = nextOwnedFrames,
                    frameDaysByStyle = nextFrameDays,
                    bagItems = extraBag + cur.bagItems,
                    roomXpDropLaunch = if (cur.roomXpDropLaunch?.id == activeDrop.id) updatedDrop else cur.roomXpDropLaunch,
                    activeGlobalLaunch = if (cur.activeGlobalLaunch?.id == activeDrop.id) updatedDrop else cur.activeGlobalLaunch,
                )
            }

            val toastSummary = when (assignedRank) {
                1 -> "🥇 TOP 1! +${formatShortChip(gainedXp)} XP, +500K Coins, 1M Gift, ${tier.topFrame.label} Frame & Rocket Entry!"
                2 -> "🥈 TOP 2! +${formatShortChip(gainedXp)} XP & +500K Coins!"
                else -> "🥉 TOP 3! +${formatShortChip(gainedXp)} XP!"
            }
            showToast(toastSummary)

            repository.updateUserProfile(coins = updatedCoins, level = updatedLevel.toLong())
            repository.sendBoardMessage(
                boardId = activeDrop.boardId,
                senderName = "STAR Rocket",
                senderLevel = 1L,
                countryCode = state.user.countryCode,
                text = toastSummary.replace("TOP ", "${state.user.name} grabbed TOP "),
                kind = "SYSTEM",
            )
        }
    }

    fun emitReaction(label: String, color: Color) {
        val reaction = FloatingReaction(
            id = ++effectIdCounter,
            label = label,
            color = color,
            xFraction = Random.nextFloat() * 0.55f + 0.22f,
        )
        _uiState.update { it.copy(floatingReactions = it.floatingReactions + reaction) }
        // Also post the emoji in room chat for everyone in the board to see
        sendRoomMessage(label, ChatKind.CHAT)
        viewModelScope.launch {
            delay(2400)
            _uiState.update { cur ->
                cur.copy(floatingReactions = cur.floatingReactions.filterNot { it.id == reaction.id })
            }
        }
    }

    // --- Greedy Star Mini-Game (virtual entertainment coins only) ---
    fun selectGreedyChip(amount: Long) {
        _uiState.update { it.copy(greedyGame = it.greedyGame.copy(selectedChip = amount)) }
    }

    fun placeGreedyBet(treasureId: String) {
        val state = _uiState.value
        val g = state.greedyGame
        if (g.isSpinning) return
        val chip = g.selectedChip
        if (state.user.coins < chip) {
            showToast("Not enough virtual coins. Tap + to claim free coins!")
            return
        }
        val newCoins = state.user.coins - chip
        val updatedBets = g.betsByTreasureId.toMutableMap()
        updatedBets[treasureId] = (updatedBets[treasureId] ?: 0L) + chip
        _uiState.update {
            it.copy(
                user = it.user.copy(coins = newCoins),
                greedyGame = it.greedyGame.copy(betsByTreasureId = updatedBets),
            )
        }
        viewModelScope.launch { repository.updateUserProfile(coins = newCoins) }
    }

    fun spinGreedyNow() {
        val g = _uiState.value.greedyGame
        if (g.isSpinning) return
        viewModelScope.launch { executeGreedySpin() }
    }

    private fun startGreedyTicker() {
        if (greedyTickerJob?.isActive == true) return
        greedyTickerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val g = _uiState.value.greedyGame
                if (!g.isSpinning) {
                    if (g.secondsLeft > 1) {
                        _uiState.update { it.copy(greedyGame = it.greedyGame.copy(secondsLeft = g.secondsLeft - 1)) }
                    } else {
                        executeGreedySpin()
                    }
                }
            }
        }
    }

    private fun stopGreedyTicker() {
        greedyTickerJob?.cancel()
        greedyTickerJob = null
    }

    private suspend fun executeGreedySpin() {
        val treasures = StarPartySeedData.greedyTreasures
        val targetIndex = weightedTreasureIndex()
        _uiState.update {
            it.copy(greedyGame = it.greedyGame.copy(isSpinning = true, secondsLeft = 0, showWinBanner = false))
        }
        val totalSteps = treasures.size * 2 + targetIndex
        var currentIndex = _uiState.value.greedyGame.highlightIndex
        for (step in 1..totalSteps) {
            currentIndex = (currentIndex + 1) % treasures.size
            _uiState.update { it.copy(greedyGame = it.greedyGame.copy(highlightIndex = currentIndex)) }
            val stepDelay = when {
                totalSteps - step < 3 -> 240L
                totalSteps - step < 6 -> 150L
                else -> 75L
            }
            delay(stepDelay)
        }
        val winner = treasures[currentIndex]
        val betOnWinner = _uiState.value.greedyGame.betsByTreasureId[winner.id] ?: 0L
        val payout = betOnWinner * winner.multiplier
        val newCoins = _uiState.value.user.coins + payout
        val newToday = _uiState.value.user.todayAcquisition + payout
        val newHistory = (listOf(winner.id) + _uiState.value.greedyGame.historyIds).take(6)

        _uiState.update { cur ->
            cur.copy(
                user = cur.user.copy(coins = newCoins, todayAcquisition = newToday),
                greedyGame = cur.greedyGame.copy(
                    isSpinning = false,
                    highlightIndex = currentIndex,
                    lastWinAmount = payout,
                    lastWinningId = winner.id,
                    showWinBanner = true,
                    betsByTreasureId = emptyMap(),
                    historyIds = newHistory,
                    secondsLeft = GAME_ROUND_SECONDS,
                    roundCount = cur.greedyGame.roundCount + 1,
                ),
            )
        }
        if (payout > 0L) {
            repository.updateUserProfile(coins = newCoins)
            unlockMedal("m5")
            showToast("Won ${formatCoins(payout)} coins on ${winner.name}!")
            emitGameWinBanner("Greedy Star • ${winner.name}", payout)
        }
        delay(2200)
        _uiState.update { it.copy(greedyGame = it.greedyGame.copy(showWinBanner = false)) }
    }

    private fun weightedTreasureIndex(): Int {
        val roll = Random.nextInt(100)
        return when {
            roll < 34 -> 0
            roll < 48 -> 2
            roll < 62 -> 3
            roll < 76 -> 4
            roll < 86 -> 5
            roll < 93 -> 6
            roll < 98 -> 7
            else -> 1
        }
    }

    private fun startPkTicker() {
        if (pkTickerJob?.isActive == true) return
        pkTickerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _uiState.update { cur ->
                    if (!cur.isPkMode) cur
                    else cur.copy(pkSecondsLeft = if (cur.pkSecondsLeft > 0) cur.pkSecondsLeft - 1 else 180)
                }
            }
        }
    }

    private fun stopPkTicker() {
        pkTickerJob?.cancel()
        pkTickerJob = null
    }

    private fun startDragonEventTimer() {
        dragonTickerJob?.cancel()
        dragonTickerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _uiState.update { cur ->
                    cur.copy(dragonSecondsLeft = if (cur.dragonSecondsLeft > 0) cur.dragonSecondsLeft - 1 else 600)
                }
            }
        }
    }

    fun attackDragon(costCoins: Long = 10_000L) {
        val state = _uiState.value
        if (state.user.coins < costCoins) {
            showToast("Need ${formatCoins(costCoins)} coins to strike the Dragon.")
            return
        }
        val newCoins = state.user.coins - costCoins
        val nextProgress = (state.dragonProgress + 0.08f).coerceAtMost(1f)
        val nextDamage = state.dragonDamage + 8_000_000L
        _uiState.update {
            it.copy(
                user = it.user.copy(coins = newCoins),
                dragonProgress = nextProgress,
                dragonDamage = nextDamage,
            )
        }
        viewModelScope.launch { repository.updateUserProfile(coins = newCoins) }
        unlockMedal("m6")
        showToast("Dragon Raid hit! Event progress boosted.")
    }

    fun claimEventReward(rankLabel: String) {
        val state = _uiState.value
        val target = state.eventRewards.firstOrNull { it.rankLabel == rankLabel } ?: return
        if (target.claimed || state.dragonProgress < target.requiredProgress) return
        val newCoins = state.user.coins + 25_000L
        _uiState.update { cur ->
            cur.copy(
                user = cur.user.copy(coins = newCoins),
                eventRewards = cur.eventRewards.map {
                    if (it.rankLabel == rankLabel) it.copy(claimed = true) else it
                },
            )
        }
        viewModelScope.launch { repository.updateUserProfile(coins = newCoins) }
        showToast("Claimed ${target.title} + 25K bonus coins!")
    }

    fun setLeaderboardPeriod(period: LeaderboardPeriod) {
        _uiState.update { it.copy(leaderboardPeriod = period) }
    }

    fun claimDailyBonus() {
        val newCoins = _uiState.value.user.coins + 50_000L
        _uiState.update {
            it.copy(user = it.user.copy(coins = newCoins), dailyCheckInClaimed = true)
        }
        viewModelScope.launch { repository.updateUserProfile(coins = newCoins) }
        showToast("Daily Check-In claimed: +50,000 coins!")
    }

    fun addFreeCoins(amount: Long, label: String = "Bonus") {
        if (!_uiState.value.isAdmin) {
            showToast("Only admin can add coins.")
            return
        }
        val newCoins = _uiState.value.user.coins + amount
        val rec = WalletRecord(
            id = "rc_${System.currentTimeMillis()}_${++effectIdCounter}",
            type = WalletRecordType.RECHARGE,
            title = label,
            amountText = "+${formatCoins(amount)}",
            subtitle = "Admin Recharge",
        )
        _uiState.update {
            it.copy(
                user = it.user.copy(coins = newCoins),
                walletRecords = (listOf(rec) + it.walletRecords).take(60),
            )
        }
        viewModelScope.launch { repository.updateUserProfile(coins = newCoins) }
        showToast("$label: +${formatCoins(amount)} virtual coins!")
    }

    /**
     * Exchanges Diamonds into Coins at an exact 50% rate (e.g., 200,000 diamonds -> 100,000 coins)
     * AND automatically deducts matching salary dollars ($1.00 per 200,000 diamonds exchanged,
     * i.e., 1 cent per 2,000 diamonds).
     *
     * Example: 500K gift -> $2.50 weekly dollar.
     * Exchange 200K diamonds -> +100K coins, -$1.00 salary deducted -> $1.50 remaining!
     */
    fun exchangeDiamondsForCoins(diamondAmount: Long) {
        val state = _uiState.value
        val validAmount = diamondAmount.coerceAtLeast(0L)
        if (validAmount < 2L) {
            showToast("Minimum 2 diamonds required to exchange.")
            return
        }
        if (state.user.diamonds < validAmount) {
            showToast("Not enough diamonds! Need ${formatCoins(validAmount)} 💎")
            return
        }
        val evenAmount = if (validAmount % 2L == 0L) validAmount else validAmount - 1L
        val coinsGained = evenAmount / 2L // EXACT 50% exchange rate
        val newDiamonds = state.user.diamonds - evenAmount
        val newCoins = state.user.coins + coinsGained

        // Auto-deduct salary: $1.00 (100 cents) per 200,000 diamonds exchanged (1 cent per 2,000)
        val rawDeductionCents = evenAmount / 2_000L
        val deductFromPending = minOf(state.user.pendingWeeklyCents, rawDeductionCents)
        val newPendingWeeklyCents = state.user.pendingWeeklyCents - deductFromPending
        val remainingDeduction = rawDeductionCents - deductFromPending
        val deductFromSalary = minOf(state.user.salaryAccountCents, remainingDeduction)
        val newSalaryAccountCents = state.user.salaryAccountCents - deductFromSalary
        val totalDeductedCents = deductFromPending + deductFromSalary

        val exRec = WalletRecord(
            id = "ex_${System.currentTimeMillis()}_${++effectIdCounter}",
            type = WalletRecordType.EXCHANGE,
            title = "Diamond Exchange (50%)",
            amountText = "+${formatCoins(coinsGained)} Coins",
            subtitle = if (totalDeductedCents > 0L) {
                "-${formatCoins(evenAmount)} 💎 • -${formatDollars(totalDeductedCents)} salary"
            } else {
                "-${formatCoins(evenAmount)} 💎 exchanged"
            },
        )
        val newRecords = buildList {
            add(exRec)
            if (totalDeductedCents > 0L) {
                add(
                    WalletRecord(
                        id = "sal_ded_${System.currentTimeMillis()}_${++effectIdCounter}",
                        type = WalletRecordType.SALARY,
                        title = "Salary Deducted (Exchange)",
                        amountText = "-${formatDollars(totalDeductedCents)}",
                        subtitle = "Exchanged ${formatCoins(evenAmount)} 💎",
                    )
                )
            }
            addAll(state.walletRecords)
        }.take(60)

        _uiState.update { cur ->
            cur.copy(
                user = cur.user.copy(
                    diamonds = newDiamonds,
                    coins = newCoins,
                    pendingWeeklyCents = newPendingWeeklyCents,
                    salaryAccountCents = newSalaryAccountCents,
                ),
                walletRecords = newRecords,
            )
        }
        viewModelScope.launch {
            repository.updateUserProfile(
                coins = newCoins,
                diamonds = newDiamonds,
                pendingWeeklyCents = newPendingWeeklyCents,
                salaryAccountCents = newSalaryAccountCents,
            )
        }
        val deductionNote = if (totalDeductedCents > 0L) " • -${formatDollars(totalDeductedCents)} salary" else ""
        showToast("Exchanged ${formatCoins(evenAmount)} 💎 → +${formatCoins(coinsGained)} Coins (50%)$deductionNote")
    }

    fun spendGameCoins(amount: Long): Boolean {
        val state = _uiState.value
        if (amount <= 0L) return false
        if (state.user.coins < amount) {
            showToast(
                if (state.isAdmin) "Not enough coins. Tap + to refill."
                else "Not enough coins for this chip."
            )
            return false
        }
        val newCoins = state.user.coins - amount
        _uiState.update { it.copy(user = it.user.copy(coins = newCoins)) }
        viewModelScope.launch { repository.updateUserProfile(coins = newCoins) }
        return true
    }

    fun awardGameCoins(amount: Long, label: String) {
        if (amount <= 0L) return
        val newCoins = _uiState.value.user.coins + amount
        val newToday = _uiState.value.user.todayAcquisition + amount
        _uiState.update {
            it.copy(user = it.user.copy(coins = newCoins, todayAcquisition = newToday))
        }
        viewModelScope.launch { repository.updateUserProfile(coins = newCoins) }
        unlockMedal("m5")
        showToast("$label: +${formatCoins(amount)} virtual coins!")
        emitGameWinBanner(label, amount)
    }

    private fun emitGameWinBanner(gameName: String, amount: Long) {
        val state = _uiState.value
        val banner = GameWinBanner(
            id = ++effectIdCounter,
            playerName = state.user.name,
            gameName = gameName,
            winAmount = amount,
        )
        _uiState.update { it.copy(activeGameWinBanner = banner) }
        val roomId = state.currentRoomId
        viewModelScope.launch {
            if (roomId != null) {
                repository.sendBoardMessage(
                    boardId = roomId,
                    senderName = state.user.name,
                    senderLevel = state.user.level.toLong(),
                    countryCode = state.user.countryCode,
                    text = "won +${formatCoins(amount)} coins in $gameName!",
                    kind = "GIFT_WIN",
                )
            }
            delay(6500L)
            _uiState.update { cur ->
                if (cur.activeGameWinBanner?.id == banner.id) cur.copy(activeGameWinBanner = null) else cur
            }
        }
    }

    fun contributeFruitJackpot(betAmount: Long) {
        if (betAmount <= 0L) return
        val contribution = ((betAmount * 10L) / 100L).coerceAtLeast(1_000L)
        _uiState.update { cur ->
            cur.copy(fruitJackpotPool = cur.fruitJackpotPool + contribution)
        }
    }

    fun adminFundFruitJackpot(amount: Long = 50_000L) {
        val state = _uiState.value
        if (!state.isAdmin) return
        if (state.user.coins < amount) {
            showToast("Admin balance too low. Refill coins first.")
            return
        }
        val newCoins = state.user.coins - amount
        val newPool = state.fruitJackpotPool + amount
        _uiState.update {
            it.copy(
                user = it.user.copy(coins = newCoins),
                fruitJackpotPool = newPool,
            )
        }
        viewModelScope.launch { repository.updateUserProfile(coins = newCoins) }
        showToast("Admin added ${formatShortChip(amount)} to Jackpot Pool!")
    }

    fun awardFruitJackpotIfEligible(hadBet: Boolean): Long {
        if (!hadBet) return 0L
        val pool = _uiState.value.fruitJackpotPool
        val newCoins = _uiState.value.user.coins + pool
        val newToday = _uiState.value.user.todayAcquisition + pool
        _uiState.update { cur ->
            cur.copy(
                user = cur.user.copy(coins = newCoins, todayAcquisition = newToday),
                fruitJackpotPool = FRUIT_JACKPOT_BASE_POOL,
            )
        }
        viewModelScope.launch { repository.updateUserProfile(coins = newCoins) }
        unlockMedal("m5")
        showToast("JACKPOT! +${formatCoins(pool)} virtual coins!")
        return pool
    }

    fun advanceFruitBonusRound() {
        _uiState.update { cur ->
            if (cur.fruitRoundsUntilBonus <= 1) {
                val nextMult = if (Random.nextBoolean()) 2 else 3
                cur.copy(
                    fruitActiveBonusMult = nextMult,
                    fruitRoundsUntilBonus = Random.nextInt(6, 10),
                )
            } else {
                cur.copy(
                    fruitActiveBonusMult = 1,
                    fruitRoundsUntilBonus = cur.fruitRoundsUntilBonus - 1,
                )
            }
        }
    }

    fun redeemCdKey(rawCode: String): Boolean {
        val code = rawCode.trim().uppercase()
        val rewards = mapOf(
            "STAR2026" to 50_000L,
            "PARTY777" to 77_700L,
            "DRAGON99" to 99_000L,
        )
        if (_uiState.value.redeemedCodes.contains(code)) {
            showToast("Code $code was already redeemed.")
            return false
        }
        val reward = rewards[code]
        if (reward == null) {
            showToast("Try STAR2026, PARTY777, or DRAGON99!")
            return false
        }
        val newCoins = _uiState.value.user.coins + reward
        _uiState.update {
            it.copy(
                user = it.user.copy(coins = newCoins),
                redeemedCodes = it.redeemedCodes + code,
            )
        }
        viewModelScope.launch { repository.updateUserProfile(coins = newCoins) }
        showToast("Redeemed $code! +${formatCoins(reward)} coins added.")
        return true
    }

    fun purchaseStoreItem(item: StoreItem, days: Int = 15) {
        val state = _uiState.value
        val safeDays = days.coerceAtLeast(15)
        val multiplier = (safeDays / 15).coerceAtLeast(1)
        val totalPrice = item.priceCoins * multiplier
        val alreadyOwned = (item.frameStyle != null && state.ownedFrames.contains(item.frameStyle)) ||
            state.ownedStoreIds.contains(item.id)
        if (state.user.coins < totalPrice) {
            showToast("Need ${formatCoins(totalPrice)} coins for ${item.name} ($safeDays days).")
            return
        }
        val newCoins = state.user.coins - totalPrice
        _uiState.update { cur ->
            val frames = if (item.frameStyle != null) cur.ownedFrames + item.frameStyle else cur.ownedFrames
            val updatedDays = if (item.frameStyle != null) {
                val existingDays = cur.frameDaysByStyle[item.frameStyle] ?: 0
                cur.frameDaysByStyle + (item.frameStyle to (existingDays + safeDays))
            } else {
                cur.frameDaysByStyle
            }
            cur.copy(
                user = cur.user.copy(
                    coins = newCoins,
                    equippedFrame = item.frameStyle ?: cur.user.equippedFrame,
                ),
                ownedFrames = frames,
                frameDaysByStyle = updatedDays,
                ownedStoreIds = cur.ownedStoreIds + item.id,
                bagItems = cur.bagItems + BagItem(item.id, "${item.name} ($safeDays D)", item.category, 1, item.accent),
            )
        }
        viewModelScope.launch {
            repository.updateUserProfile(
                coins = newCoins,
                equippedFrame = item.frameStyle?.name,
            )
        }
        val actionText = if (alreadyOwned) "Extended ${item.name} by +$safeDays days!" else "Unlocked ${item.name} for $safeDays days!"
        showToast(actionText)
    }

    fun equipFrame(frame: FrameStyle) {
        _uiState.update { it.copy(user = it.user.copy(equippedFrame = frame)) }
        viewModelScope.launch { repository.updateUserProfile(equippedFrame = frame.name) }
        showToast("Equipped ${frame.label} frame!")
    }

    fun activateSvip(tier: SvipTier) {
        val state = _uiState.value
        if (state.ownedFrames.contains(tier.frame)) {
            equipFrame(tier.frame)
            _uiState.update { it.copy(user = it.user.copy(svipTier = tier.tier)) }
            showToast("Switched to SVIP ${tier.tier} · ${tier.title}!")
            return
        }
        if (state.user.coins < tier.unlockCost) {
            showToast("Need ${formatCoins(tier.unlockCost)} coins to activate ${tier.title}.")
            return
        }
        val newCoins = state.user.coins - tier.unlockCost
        _uiState.update {
            it.copy(
                user = it.user.copy(
                    coins = newCoins,
                    svipTier = maxOf(it.user.svipTier, tier.tier),
                    equippedFrame = tier.frame,
                ),
                ownedFrames = it.ownedFrames + tier.frame,
            )
        }
        viewModelScope.launch {
            repository.updateUserProfile(coins = newCoins, equippedFrame = tier.frame.name)
        }
        showToast("Activated ${tier.title}!")
    }

    fun updateUserName(name: String) {
        val clean = name.trim().take(24)
        if (clean.isEmpty()) return
        _uiState.update { it.copy(user = it.user.copy(name = clean)) }
        viewModelScope.launch {
            repository.updateUserProfile(displayName = clean)
            preferences?.saveProfileExtras(name = clean)
        }
        showToast("Profile name updated.")
    }

    fun updateFullProfile(
        name: String,
        announcement: String,
        avatarUri: String,
        bgImageUri: String,
    ) {
        val cleanName = name.trim().ifBlank { _uiState.value.user.name }.take(30)
        val cleanAnnouncement = announcement.trim().take(180)
        _uiState.update { cur ->
            cur.copy(
                user = cur.user.copy(
                    name = cleanName,
                    announcement = cleanAnnouncement,
                    avatarUri = avatarUri,
                    bgImageUri = bgImageUri,
                ),
                rooms = cur.rooms.map { r ->
                    if (r.hostUid == currentUserId) {
                        r.copy(
                            hostName = cleanName,
                            hostInitials = cleanName.take(2).uppercase(),
                            seats = r.seats.map { s ->
                                if (s.occupant?.id == currentUserId) {
                                    s.copy(
                                        occupant = s.occupant.copy(
                                            name = cleanName,
                                            initials = cleanName.take(2).uppercase(),
                                            avatarUri = avatarUri,
                                            announcement = cleanAnnouncement,
                                        )
                                    )
                                } else s
                            }
                        )
                    } else r
                }
            )
        }
        viewModelScope.launch {
            preferences?.saveProfileExtras(
                name = cleanName,
                announcement = cleanAnnouncement,
                avatarUri = avatarUri,
                bgImageUri = bgImageUri,
            )
            repository.updateUserProfile(
                displayName = cleanName,
                announcement = cleanAnnouncement,
                avatarUri = avatarUri,
                bgImageUri = bgImageUri,
            )
        }
        showToast("Profile updated successfully!")
    }

    private fun logRoomAction(boardId: String, targetUid: String, targetName: String, action: String) {
        val entry = RoomActionLogEntry(
            id = "log_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}",
            targetUid = targetUid,
            targetName = targetName,
            action = action,
        )
        _uiState.update { cur ->
            val prev = cur.roomActionLogsByBoard[boardId] ?: emptyList()
            cur.copy(roomActionLogsByBoard = cur.roomActionLogsByBoard + (boardId to (listOf(entry) + prev).take(60)))
        }
    }

    fun updateBoardSettings(
        title: String,
        announcement: String,
        coverImageUri: String,
        isLocked: Boolean,
        lockPin: String,
        allMicMuted: Boolean,
    ) {
        val room = _uiState.value.currentRoom ?: return
        val cleanTitle = title.trim().ifBlank { room.title }.take(60)
        val cleanAnnouncement = announcement.trim().take(240)
        val cleanPin = lockPin.filter { it.isDigit() }.take(6)

        val updatedSeats = (localSeatsByBoard[room.id] ?: room.seats).map { s ->
            if (s.occupant != null && s.index > 0) {
                s.copy(occupant = s.occupant.copy(isMuted = allMicMuted, isSpeaking = !allMicMuted))
            } else s
        }
        localSeatsByBoard[room.id] = updatedSeats

        _uiState.update { cur ->
            cur.copy(
                rooms = cur.rooms.map { r ->
                    if (r.id == room.id) {
                        r.copy(
                            title = cleanTitle,
                            announcement = cleanAnnouncement,
                            coverImageUri = coverImageUri,
                            isLocked = isLocked,
                            lockPin = cleanPin,
                            allMicMuted = allMicMuted,
                            seats = updatedSeats,
                        )
                    } else r
                },
                isMicMuted = if (allMicMuted && !isHostOf(room)) true else cur.isMicMuted,
            )
        }
        logRoomAction(room.id, room.id, cleanTitle, "SETTINGS")
        if (room.hostUid == currentUserId) {
            viewModelScope.launch {
                repository.updateBoardSettings(
                    boardId = room.id,
                    title = cleanTitle,
                    announcement = cleanAnnouncement,
                    coverImageUri = coverImageUri,
                    isLocked = isLocked,
                    lockPin = cleanPin,
                    allMicMuted = allMicMuted,
                )
            }
        }
        if (cleanAnnouncement.isNotBlank() && cleanAnnouncement != room.announcement) {
            sendRoomMessage("📢 Announcement: $cleanAnnouncement", ChatKind.SYSTEM)
        }
        showToast("Board settings saved!")
    }

    private fun isHostOf(room: VoiceRoom): Boolean = room.hostUid == currentUserId

    fun toggleRoomLock(pin: String = "") {
        val room = _uiState.value.currentRoom ?: return
        val nextLocked = !room.isLocked
        val cleanPin = if (nextLocked) pin.filter { it.isDigit() }.take(6) else ""
        _uiState.update { cur ->
            cur.copy(
                rooms = cur.rooms.map { r ->
                    if (r.id == room.id) r.copy(isLocked = nextLocked, lockPin = cleanPin) else r
                }
            )
        }
        logRoomAction(room.id, room.id, room.title, if (nextLocked) "LOCK" else "UNLOCK")
        if (room.hostUid == currentUserId) {
            viewModelScope.launch {
                repository.updateBoardSettings(boardId = room.id, isLocked = nextLocked, lockPin = cleanPin)
            }
        }
        showToast(if (nextLocked) "🔒 Room locked!" else "🔓 Room unlocked!")
    }

    fun toggleAllMicMute() {
        val room = _uiState.value.currentRoom ?: return
        val nextMuted = !room.allMicMuted
        val updatedSeats = (localSeatsByBoard[room.id] ?: room.seats).map { s ->
            if (s.occupant != null && s.index > 0) {
                s.copy(occupant = s.occupant.copy(isMuted = nextMuted, isSpeaking = !nextMuted))
            } else s
        }
        localSeatsByBoard[room.id] = updatedSeats
        _uiState.update { cur ->
            cur.copy(
                rooms = cur.rooms.map { r ->
                    if (r.id == room.id) r.copy(allMicMuted = nextMuted, seats = updatedSeats) else r
                },
                isMicMuted = if (nextMuted && !isHostOf(room)) true else cur.isMicMuted,
            )
        }
        logRoomAction(room.id, room.id, "All Mics", if (nextMuted) "MUTE" else "UNMUTE")
        if (room.hostUid == currentUserId) {
            viewModelScope.launch {
                repository.updateBoardSettings(boardId = room.id, allMicMuted = nextMuted)
            }
        }
        showToast(if (nextMuted) "🔇 All mics muted by host." else "🎙️ All mics unmuted.")
    }

    fun toggleParticipantMicMute(seatIndex: Int) {
        val room = _uiState.value.currentRoom ?: return
        val seats = localSeatsByBoard[room.id] ?: room.seats
        val target = seats.firstOrNull { it.index == seatIndex }?.occupant ?: return
        val nextMuted = !target.isMuted
        val updatedSeats = seats.map { s ->
            if (s.index == seatIndex && s.occupant != null) {
                s.copy(occupant = s.occupant.copy(isMuted = nextMuted, isSpeaking = !nextMuted))
            } else s
        }
        localSeatsByBoard[room.id] = updatedSeats
        _uiState.update { cur ->
            cur.copy(
                rooms = cur.rooms.map { r -> if (r.id == room.id) r.copy(seats = updatedSeats) else r },
                isMicMuted = if (target.id == currentUserId) nextMuted else cur.isMicMuted,
            )
        }
        logRoomAction(room.id, target.id, target.name, if (nextMuted) "MUTE" else "UNMUTE")
        showToast(if (nextMuted) "Muted ${target.name}" else "Unmuted ${target.name}")
    }

    fun grantRoomAdmin(targetUid: String, targetName: String) {
        val room = _uiState.value.currentRoom ?: return
        if (targetUid.isBlank() || room.adminUids.contains(targetUid)) return
        val updatedAdmins = (room.adminUids + targetUid).distinct()
        val updatedSeats = (localSeatsByBoard[room.id] ?: room.seats).map { s ->
            if (s.occupant?.id == targetUid) s.copy(occupant = s.occupant.copy(isAdmin = true)) else s
        }
        localSeatsByBoard[room.id] = updatedSeats
        _uiState.update { cur ->
            val names = (cur.roomAdminNamesByBoard[room.id] ?: emptyMap()) + (targetUid to targetName)
            cur.copy(
                rooms = cur.rooms.map { r ->
                    if (r.id == room.id) r.copy(adminUids = updatedAdmins, seats = updatedSeats) else r
                },
                roomAdminNamesByBoard = cur.roomAdminNamesByBoard + (room.id to names),
            )
        }
        logRoomAction(room.id, targetUid, targetName, "ADMIN")
        if (room.hostUid == currentUserId) {
            viewModelScope.launch { repository.updateBoardSettings(boardId = room.id, adminUids = updatedAdmins) }
        }
        sendRoomMessage("🛡️ $targetName is now a room admin!", ChatKind.SYSTEM)
        showToast("$targetName added as Admin!")
    }

    fun revokeRoomAdmin(targetUid: String, targetName: String) {
        val room = _uiState.value.currentRoom ?: return
        val updatedAdmins = room.adminUids.filterNot { it == targetUid }
        val updatedSeats = (localSeatsByBoard[room.id] ?: room.seats).map { s ->
            if (s.occupant?.id == targetUid) s.copy(occupant = s.occupant.copy(isAdmin = false)) else s
        }
        localSeatsByBoard[room.id] = updatedSeats
        _uiState.update { cur ->
            cur.copy(
                rooms = cur.rooms.map { r ->
                    if (r.id == room.id) r.copy(adminUids = updatedAdmins, seats = updatedSeats) else r
                },
            )
        }
        logRoomAction(room.id, targetUid, targetName, "UNADMIN")
        if (room.hostUid == currentUserId) {
            viewModelScope.launch { repository.updateBoardSettings(boardId = room.id, adminUids = updatedAdmins) }
        }
        showToast("Removed admin from $targetName.")
    }

    fun kickFromRoom(targetUid: String, targetName: String, seatIndex: Int? = null) {
        val room = _uiState.value.currentRoom ?: return
        if (targetUid.isBlank() || targetUid == room.hostUid) return
        val updatedKicked = (room.kickedUids + targetUid).distinct()
        val updatedSeats = (localSeatsByBoard[room.id] ?: room.seats).map { s ->
            if (s.occupant?.id == targetUid || (seatIndex != null && s.index == seatIndex)) {
                s.copy(occupant = null, isUserSeated = false)
            } else s
        }
        localSeatsByBoard[room.id] = updatedSeats
        _uiState.update { cur ->
            val names = (cur.roomKickedNamesByBoard[room.id] ?: emptyMap()) + (targetUid to targetName)
            cur.copy(
                rooms = cur.rooms.map { r ->
                    if (r.id == room.id) r.copy(kickedUids = updatedKicked, seats = updatedSeats) else r
                },
                roomKickedNamesByBoard = cur.roomKickedNamesByBoard + (room.id to names),
            )
        }
        logRoomAction(room.id, targetUid, targetName, "KICK")
        if (room.hostUid == currentUserId) {
            viewModelScope.launch { repository.updateBoardSettings(boardId = room.id, kickedUids = updatedKicked) }
        }
        sendRoomMessage("🚫 $targetName was removed from the board.", ChatKind.SYSTEM)
        showToast("$targetName kicked from room.")
    }

    fun unkickFromRoom(targetUid: String, targetName: String) {
        val room = _uiState.value.currentRoom ?: return
        val updatedKicked = room.kickedUids.filterNot { it == targetUid }
        _uiState.update { cur ->
            cur.copy(
                rooms = cur.rooms.map { r ->
                    if (r.id == room.id) r.copy(kickedUids = updatedKicked) else r
                }
            )
        }
        logRoomAction(room.id, targetUid, targetName, "UNKICK")
        if (room.hostUid == currentUserId) {
            viewModelScope.launch { repository.updateBoardSettings(boardId = room.id, kickedUids = updatedKicked) }
        }
        showToast("$targetName unblocked from room.")
    }

    fun openUserProfile(
        authUid: String,
        name: String,
        initials: String,
        avatarColor: Color,
        level: Int = 1,
        frame: FrameStyle = FrameStyle.GOLDEN_CROWN,
        countryCode: String = "BD",
        displayId: String = "",
        avatarUri: String = "",
        announcement: String = "",
        fromSeatIndex: Int? = null,
    ) {
        val isMe = authUid == currentUserId
        val me = _uiState.value.user
        val fallback = InspectedUserProfile(
            authUid = authUid,
            displayId = if (isMe) me.uid else displayId.ifBlank { "1000" },
            name = if (isMe) me.name else name,
            initials = if (isMe) me.name.take(2).uppercase() else initials,
            avatarColor = avatarColor,
            avatarUri = if (isMe) me.avatarUri else avatarUri,
            bgImageUri = if (isMe) me.bgImageUri else "",
            announcement = if (isMe) me.announcement else announcement,
            level = if (isMe) me.level else level,
            frame = if (isMe) me.equippedFrame else frame,
            countryCode = if (isMe) me.countryCode else countryCode,
            countryName = CountryUtils.infoForCode(if (isMe) me.countryCode else countryCode).name,
            svipLabel = if (isMe) "SVIP${me.svipTier}" else null,
            isCurrentUser = isMe,
            isLoading = !isMe && authUid.isNotBlank(),
            fromSeatIndex = fromSeatIndex,
            friendsCount = if (isMe) me.friendsCount else 0,
            followingCount = if (isMe) me.followingCount else 0,
            followersCount = if (isMe) me.followersCount else 0,
            visitorsCount = if (isMe) me.visitorsCount else 0,
        )
        _uiState.update { it.copy(inspectedUser = fallback) }

        if (!isMe && authUid.isNotBlank()) {
            viewModelScope.launch {
                val doc = repository.getUserProfile(authUid)
                if (doc != null) {
                    val f = FrameStyle.entries.firstOrNull { it.name == doc.equippedFrame } ?: frame
                    _uiState.update { cur ->
                        val active = cur.inspectedUser ?: return@update cur
                        if (active.authUid != authUid) return@update cur
                        cur.copy(
                            inspectedUser = active.copy(
                                displayId = if (doc.numericId >= 1000L) doc.numericId.toString() else active.displayId,
                                name = doc.displayName.ifBlank { active.name },
                                initials = doc.displayName.take(2).uppercase().ifBlank { active.initials },
                                avatarUri = doc.avatarUri.ifBlank { active.avatarUri },
                                bgImageUri = doc.bgImageUri,
                                announcement = doc.announcement,
                                level = doc.level.toInt().coerceAtLeast(1),
                                frame = f,
                                countryCode = doc.countryCode.ifBlank { active.countryCode },
                                countryName = doc.countryName.ifBlank { active.countryName },
                                isLoading = false,
                            )
                        )
                    }
                } else {
                    _uiState.update { cur ->
                        cur.copy(inspectedUser = cur.inspectedUser?.copy(isLoading = false))
                    }
                }
            }
        }
    }

    fun closeUserProfile() {
        _uiState.update { it.copy(inspectedUser = null) }
    }

    fun updateSettings(sound: Boolean, vibration: Boolean, notifications: Boolean, language: String) {
        val lang = AppLocalizer.findLanguage(language)
        _uiState.update {
            it.copy(
                user = it.user.copy(
                    soundEnabled = sound,
                    vibrationEnabled = vibration,
                    notificationsEnabled = notifications,
                    language = lang.nativeName,
                    languageCode = lang.code,
                )
            )
        }
        viewModelScope.launch {
            preferences?.saveSettings(sound, vibration, notifications, lang.nativeName, lang.code)
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        val u = _uiState.value.user
        _uiState.update {
            it.copy(
                user = it.user.copy(
                    language = language.nativeName,
                    languageCode = language.code,
                )
            )
        }
        viewModelScope.launch {
            preferences?.saveLanguage(language.nativeName, language.code)
            preferences?.saveSettings(
                sound = u.soundEnabled,
                vibration = u.vibrationEnabled,
                notifications = u.notificationsEnabled,
                language = language.nativeName,
                languageCode = language.code,
                roomAlerts = u.roomAlertsEnabled,
                giftAlerts = u.giftAlertsEnabled,
            )
        }
        showToast("${language.flag} ${language.nativeName}")
    }

    fun updateNotificationSettings(
        notifications: Boolean,
        sound: Boolean,
        vibration: Boolean,
        roomAlerts: Boolean,
        giftAlerts: Boolean,
    ) {
        val u = _uiState.value.user
        _uiState.update {
            it.copy(
                user = it.user.copy(
                    notificationsEnabled = notifications,
                    soundEnabled = sound,
                    vibrationEnabled = vibration,
                    roomAlertsEnabled = roomAlerts,
                    giftAlertsEnabled = giftAlerts,
                )
            )
        }
        viewModelScope.launch {
            preferences?.saveSettings(
                sound = sound,
                vibration = vibration,
                notifications = notifications,
                language = u.language,
                languageCode = u.languageCode,
                roomAlerts = roomAlerts,
                giftAlerts = giftAlerts,
            )
        }
    }

    fun updateBoundContact(contact: String) {
        val clean = contact.trim().take(60)
        _uiState.update { it.copy(user = it.user.copy(boundContact = clean)) }
        viewModelScope.launch { preferences?.saveBoundContact(clean) }
        showToast(if (clean.isNotEmpty()) "Account binding updated!" else "Backup contact cleared.")
    }

    fun blockUser(uid: String, name: String) {
        val cleanUid = uid.trim().take(40)
        if (cleanUid.isEmpty()) return
        val cleanName = name.trim().ifBlank { "Player $cleanUid" }.take(40)
        val current = _uiState.value.blockedUsers
        if (current.any { it.uid.equals(cleanUid, ignoreCase = true) }) {
            showToast("User is already in blacklist.")
            return
        }
        val updated = listOf(BlockedUserEntry(cleanUid, cleanName)) + current
        _uiState.update { it.copy(blockedUsers = updated) }
        viewModelScope.launch {
            preferences?.saveBlockedUsers(updated.map { "${it.uid}|${it.name}" }.toSet())
        }
        showToast("$cleanName added to blacklist.")
    }

    fun unblockUser(uid: String) {
        val updated = _uiState.value.blockedUsers.filterNot { it.uid == uid }
        _uiState.update { it.copy(blockedUsers = updated) }
        viewModelScope.launch {
            preferences?.saveBlockedUsers(updated.map { "${it.uid}|${it.name}" }.toSet())
        }
        showToast("User removed from blacklist.")
    }

    fun toggleEquipMedal(medalId: String) {
        val state = _uiState.value
        val medal = MedalCatalog.byId(medalId) ?: return
        if (!MedalCatalog.isUnlocked(medal, state.user, state.giftSendCounts)) {
            showToast("Unlock '${medal.title}' first!")
            return
        }
        val current = state.equippedMedalIds
        val updated = if (current.contains(medalId)) {
            current.filterNot { it == medalId }
        } else {
            if (current.size >= MedalCatalog.MAX_EQUIPPED_SLOTS) {
                showToast("All ${MedalCatalog.MAX_EQUIPPED_SLOTS} medal slots are full! Tap an equipped medal to remove it first.")
                return
            }
            current + medalId
        }
        _uiState.update { it.copy(equippedMedalIds = updated) }
        viewModelScope.launch { preferences?.saveEquippedMedals(updated) }
        showToast(if (current.contains(medalId)) "${medal.title} removed from profile." else "🏅 ${medal.title} equipped to profile!")
    }

    fun unlockMedalTierWithCoins(medal: HonorMedal) {
        val state = _uiState.value
        if (medal.tierCostCoins <= 0L) return
        if (state.user.coins < medal.tierCostCoins) {
            showToast("Need ${formatCoins(medal.tierCostCoins)} coins to unlock ${medal.title}!")
            return
        }
        val newCoins = state.user.coins - medal.tierCostCoins
        val newSvip = if (medal.category == MedalCategory.SVIP) maxOf(state.user.svipTier, medal.targetValue) else state.user.svipTier
        val newVip = if (medal.category == MedalCategory.VIP) maxOf(state.user.vipTier, medal.targetValue) else state.user.vipTier
        _uiState.update { cur ->
            cur.copy(
                user = cur.user.copy(
                    coins = newCoins,
                    svipTier = newSvip,
                    vipTier = newVip,
                )
            )
        }
        viewModelScope.launch {
            repository.updateUserProfile(coins = newCoins)
            preferences?.saveTiersAndGifts(newVip, newSvip, state.user.cpLevel, state.giftSendCounts)
        }
        showToast("🎉 Unlocked ${medal.title} medal!")
    }

    fun submitFeedback(category: String, message: String) {
        val clean = message.trim()
        if (clean.length < 4) {
            showToast("Please write a short description first.")
            return
        }
        _uiState.update { it.copy(feedbackSubmittedCount = it.feedbackSubmittedCount + 1) }
        showToast("Thank you! ($category) feedback submitted.")
    }

    fun markThreadRead(threadId: String) {
        _uiState.update { cur ->
            cur.copy(
                inboxThreads = cur.inboxThreads.map {
                    if (it.id == threadId) it.copy(unreadCount = 0) else it
                }
            )
        }
    }

    fun sendInboxReply(threadId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        _uiState.update { cur ->
            cur.copy(
                inboxThreads = cur.inboxThreads.map {
                    if (it.id == threadId) {
                        it.copy(
                            unreadCount = 0,
                            subtitle = clean,
                            timeLabel = "Now",
                            messages = it.messages + (true to clean),
                        )
                    } else it
                }
            )
        }
    }

    fun playLuckyDice(bet: Long): Pair<Int, Long> {
        val state = _uiState.value
        if (state.user.coins < bet) {
            showToast("Need ${formatCoins(bet)} virtual coins to roll.")
            return 1 to 0L
        }
        val roll = Random.nextInt(1, 7)
        val win = if (roll >= 4) bet * 2 else 0L
        val newCoins = state.user.coins - bet + win
        _uiState.update { it.copy(user = it.user.copy(coins = newCoins)) }
        viewModelScope.launch { repository.updateUserProfile(coins = newCoins) }
        return roll to win
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun unlockMedal(medalId: String) {
        _uiState.update { cur ->
            cur.copy(
                medals = cur.medals.map { if (it.id == medalId) it.copy(unlocked = true) else it }
            )
        }
    }

    override fun onCleared() {
        stopGreedyTicker()
        stopPkTicker()
        dragonTickerJob?.cancel()
        messageListenerJob?.cancel()
        super.onCleared()
    }
}

fun formatCoins(value: Long): String {
    return when {
        value >= 1_000_000_000L -> "${"%.1f".format(value / 1_000_000_000.0)}B"
        value >= 1_000_000L -> "${"%.1f".format(value / 1_000_000.0).removeSuffix(".0")}M"
        value >= 1_000L -> "%,d".format(value)
        else -> value.toString()
    }
}

fun formatShortChip(value: Long): String {
    return when {
        value >= 1_000_000L -> "${value / 1_000_000L}M"
        value >= 1_000L -> "${value / 1_000L}K"
        else -> value.toString()
    }
}

fun formatDollars(cents: Long): String {
    val safe = cents.coerceAtLeast(0L)
    val dollars = safe / 100L
    val remCents = safe % 100L
    return "$%d.%02d".format(dollars, remCents)
}
