package com.example.model

import androidx.compose.ui.graphics.Color

enum class BottomTab {
    ROOMS, GAMES, INBOX, PROFILE
}

const val GAME_ROUND_SECONDS = 20
const val ADMIN_EMAIL = "jasimuddin200abc@gmail.com"
const val FRUIT_JACKPOT_BASE_POOL = 100_000L

enum class OverlayScreen {
    NONE,
    LIVE_ROOM,
    GREEDY_STAR,
    GREEDY_ELEPHANT,
    FRUIT_PARTY,
    DRAGON_TIGER,
    LUCKY_WHEEL,
    ROULETTE,
    LEADERBOARD,
    SVIP,
    EVENTS,
    WALLET,
    SETTINGS,
    MEDALS,
}

enum class LeaderboardPeriod(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
}

enum class FrameStyle(val label: String, val primary: Color, val secondary: Color, val priceCoins: Long) {
    GOLDEN_CROWN("Royal Gold", Color(0xFFFFC13B), Color(0xFFFF8F00), 0L),
    EMERALD_STAR("Emerald Star", Color(0xFF14E0A8), Color(0xFF009688), 25_000L),
    TIGER_CREST("Tiger Crest", Color(0xFFFF9800), Color(0xFFD84315), 80_000L),
    LION_SOVEREIGN("Lion Sovereign", Color(0xFFFFD54F), Color(0xFFE65100), 150_000L),
    PHOENIX_FLAME("Phoenix Flame", Color(0xFFFF4081), Color(0xFFFFAB40), 300_000L),
    DRAGON_EMPEROR("Dragon Emperor", Color(0xFFFFD700), Color(0xFF9C27B0), 600_000L),
    // 16 Paid Store Frames (10K - 100K base for 15 days)
    BD_HERITAGE("Bangladesh Pride", Color(0xFF00A859), Color(0xFFE53935), 15_000L),
    IN_HERITAGE("India Pride", Color(0xFFFF9933), Color(0xFF1E88E5), 15_000L),
    PK_HERITAGE("Pakistan Pride", Color(0xFF1B8A4E), Color(0xFFE8F5E9), 15_000L),
    COUPLE_LOVE("Couple Love", Color(0xFFFF4081), Color(0xFFFFD54F), 35_000L),
    CRIMSON_HEART("Crimson Heart", Color(0xFFD50000), Color(0xFFFF5252), 28_000L),
    LION_ROYAL_WINGS("Lion Royal Wings", Color(0xFFFFD54F), Color(0xFFC62828), 75_000L),
    PURPLE_ROYAL_WINGS("Royal Purple Wings", Color(0xFFE040FB), Color(0xFFFFD54F), 65_000L),
    GAMER_PLASMA("Pro Gamer Plasma", Color(0xFF2979FF), Color(0xFFAA00FF), 45_000L),
    DIAMOND_ICE("Diamond Ice", Color(0xFF80D8FF), Color(0xFF0288D1), 85_000L),
    FIRE_DRAGON("Inferno Dragon", Color(0xFFFF6D00), Color(0xFFD50000), 100_000L),
    ANGEL_HALO("Angel Halo Wings", Color(0xFFFFFFFF), Color(0xFFFFD740), 90_000L),
    AZURE_BANNER("Azure Sovereign", Color(0xFF2962FF), Color(0xFFFFD54F), 55_000L),
    CYBER_GAMER("Cyber Neon Gamer", Color(0xFF00E5FF), Color(0xFFFF00E5), 10_000L),
    GOLDEN_ROSE("Golden Rose", Color(0xFFFFCA28), Color(0xFFD32F2F), 40_000L),
    PURPLE_BUTTERFLY("Amethyst Butterfly", Color(0xFFBA68C8), Color(0xFF7B1FA2), 50_000L),
    SHADOW_PHOENIX("Shadow Phoenix", Color(0xFFFF6E40), Color(0xFF424242), 95_000L),
}

enum class RoomTheme(val palette: List<Color>, val tag: String) {
    FESTIVE_GOLD(listOf(Color(0xFF7B1F3A), Color(0xFF2B124C), Color(0xFFC98A1A)), "Official"),
    OCEAN_NEON(listOf(Color(0xFF0D47A1), Color(0xFF006064), Color(0xFF1DE9B6)), "Party"),
    COUPLE_ROSE(listOf(Color(0xFF880E4F), Color(0xFFC2185B), Color(0xFFFF7043)), "CP Party"),
    SUNSET_VIBE(listOf(Color(0xFF311B92), Color(0xFF512DA8), Color(0xFF00BCD4)), "Music"),
    DRAGON_EMBER(listOf(Color(0xFF4A0E0E), Color(0xFF9E1B1B), Color(0xFFFFA000)), "Event"),
    MINT_CHILL(listOf(Color(0xFF004D40), Color(0xFF00796B), Color(0xFF64FFDA)), "Chill"),
}

data class UserProfile(
    val name: String = "Dabil",
    val uid: String = "1000",
    val numericId: Long = 1000L,
    val announcement: String = "",
    val avatarUri: String = "",
    val bgImageUri: String = "",
    val age: Int = 24,
    val gender: String = "M",
    val level: Int = 44,
    val xpProgress: Float = 0.68f,
    val xpTotal: Long = 0L,
    val coins: Long = 285_600L,
    val diamonds: Long = 0L,
    val pendingWeeklyCents: Long = 0L,
    val salaryAccountCents: Long = 0L,
    val lastSalarySettlementMs: Long = 0L,
    val totalGiftCoinsSent: Long = 0L,
    val friendsCount: Int = 5,
    val followingCount: Int = 15,
    val followersCount: Int = 19,
    val visitorsCount: Int = 34,
    val unreadVisitors: Int = 4,
    val equippedFrame: FrameStyle = FrameStyle.GOLDEN_CROWN,
    val svipTier: Int = 2,
    val vipTier: Int = 1,
    val cpPartnerName: String = "Nova",
    val cpDays: Int = 48,
    val cpLevel: Int = 1,
    val todayAcquisition: Long = 0L,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val roomAlertsEnabled: Boolean = true,
    val giftAlertsEnabled: Boolean = true,
    val boundContact: String = "",
    val language: String = "English",
    val languageCode: String = "en",
    val countryCode: String = "BD",
    val countryName: String = "Bangladesh",
)

data class RoomActionLogEntry(
    val id: String,
    val targetUid: String,
    val targetName: String,
    val action: String, // ADMIN, UNADMIN, KICK, UNKICK, MUTE, UNMUTE, LOCK, UNLOCK, SETTINGS
    val timestampMs: Long = System.currentTimeMillis(),
)

data class InspectedUserProfile(
    val authUid: String,
    val displayId: String,
    val name: String,
    val initials: String,
    val avatarColor: Color,
    val avatarUri: String = "",
    val bgImageUri: String = "",
    val announcement: String = "",
    val level: Int = 1,
    val frame: FrameStyle = FrameStyle.GOLDEN_CROWN,
    val countryCode: String = "BD",
    val countryName: String = "Bangladesh",
    val svipLabel: String? = null,
    val isCurrentUser: Boolean = false,
    val isLoading: Boolean = false,
    val fromSeatIndex: Int? = null,
    val friendsCount: Int = 0,
    val followingCount: Int = 0,
    val followersCount: Int = 0,
    val visitorsCount: Int = 0,
)

data class BlockedUserEntry(
    val uid: String,
    val name: String,
    val blockedAtMs: Long = System.currentTimeMillis(),
)

enum class WalletRecordType {
    RECHARGE, DIAMOND, EXCHANGE, SALARY
}

data class WalletRecord(
    val id: String,
    val type: WalletRecordType,
    val title: String,
    val amountText: String,
    val subtitle: String,
    val timestampMs: Long = System.currentTimeMillis(),
)

data class RoomParticipant(
    val id: String,
    val displayId: String = "",
    val name: String,
    val initials: String,
    val avatarColor: Color,
    val avatarUri: String = "",
    val announcement: String = "",
    val level: Int,
    val frame: FrameStyle,
    val svipLabel: String? = null,
    val isSpeaking: Boolean = false,
    val isMuted: Boolean = false,
    val isAdmin: Boolean = false,
    val hearts: Int = 0,
    val countryCode: String = "GL",
)

data class MicSeat(
    val index: Int, // 0 = host, 1..8 = party seats
    val occupant: RoomParticipant? = null,
    val isLocked: Boolean = false,
    val isUserSeated: Boolean = false,
)

data class VoiceRoom(
    val id: String,
    val uid: String,
    val hostUid: String = "",
    val title: String,
    val hostName: String,
    val hostLevel: Int,
    val hostInitials: String,
    val hostColor: Color,
    val countryCode: String,
    val countryName: String = "Bangladesh",
    val viewerCount: Int,
    val trophyPoints: String,
    val badgeTop: String? = null, // TOP1, TOP2, PK, LIVE
    val isPkActive: Boolean = false,
    val isFollowed: Boolean = false,
    val theme: RoomTheme,
    val useBannerImage: Boolean = false,
    val useDragonImage: Boolean = false,
    val seats: List<MicSeat> = emptyList(),
    val category: String = "Party",
    val announcement: String = "",
    val coverImageUri: String = "",
    val isLocked: Boolean = false,
    val lockPin: String = "",
    val allMicMuted: Boolean = false,
    val adminUids: List<String> = emptyList(),
    val kickedUids: List<String> = emptyList(),
)

enum class ChatKind {
    CHAT, SYSTEM, GIFT_WIN
}

data class RoomMessage(
    val id: String,
    val senderUid: String = "",
    val senderDisplayId: String = "",
    val senderName: String,
    val senderInitials: String,
    val senderColor: Color,
    val senderAvatarUri: String = "",
    val text: String,
    val kind: ChatKind = ChatKind.CHAT,
    val level: Int = 18,
    val highlightMultiplier: String? = null,
    val coinAmount: String? = null,
    val isHighest: Boolean = false,
)

enum class GiftCategory(val label: String) {
    NORMAL("Gifts"),
    LUCKY("Lucky"),
    COUPLE("Couple"),
}

data class GiftItem(
    val id: String,
    val name: String,
    val costCoins: Long,
    val accent: Color,
    val badge: String,
    val isLuxury: Boolean = false,
    val effectTag: String = "SPARKLE", // YACHT, CAR, ROCKET, DRAGON, CROWN, SPARKLE
    val category: GiftCategory = GiftCategory.NORMAL,
    val emoji: String = "🎁",
    val motionType: String = "PULSE", // RIDE, SOAR, HEART, LUCKY, PULSE
)

data class ActiveGiftEffect(
    val id: Long,
    val senderName: String,
    val recipientName: String,
    val gift: GiftItem,
    val quantity: Int,
    val totalCoins: Long,
    val luckyWinCoins: Long = 0L,
    val luckyMultiplier: Int = 0,
    val isCouplePair: Boolean = false,
)

data class FloatingReaction(
    val id: Long,
    val label: String,
    val color: Color,
    val xFraction: Float,
)

data class GreedyTreasure(
    val id: String,
    val name: String,
    val multiplier: Int,
    val accent: Color,
    val bgTint: Color,
    val iconKey: String, // LAMP, CRYSTAL, SCROLL, CARPET, POTION, NECKLACE, RING, KEY
)

data class GreedyGameState(
    val secondsLeft: Int = GAME_ROUND_SECONDS,
    val isSpinning: Boolean = false,
    val highlightIndex: Int = 0,
    val selectedChip: Long = 10_000L,
    val betsByTreasureId: Map<String, Long> = emptyMap(),
    val lastWinAmount: Long = 0L,
    val lastWinningId: String? = null,
    val showWinBanner: Boolean = false,
    val historyIds: List<String> = listOf("crystal", "ring", "ring", "key", "carpet", "scroll"),
    val roundCount: Int = 1,
)

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val initials: String,
    val avatarColor: Color,
    val level: Int,
    val svipLabel: String,
    val scoreText: String,
    val scoreValue: Long,
    val badgeTitle: String? = null,
)

data class SvipTier(
    val tier: Int,
    val title: String,
    val subtitle: String,
    val frame: FrameStyle,
    val rideName: String,
    val unlockCost: Long,
    val perks: List<String>,
)

data class StoreItem(
    val id: String,
    val name: String,
    val category: String, // Frame, Ride, Bubble
    val priceCoins: Long,
    val accent: Color,
    val frameStyle: FrameStyle? = null,
    val durationLabel: String = "30 Days",
)

data class BagItem(
    val id: String,
    val name: String,
    val category: String,
    val count: Int,
    val accent: Color,
)

data class EventRewardItem(
    val rankLabel: String,
    val title: String,
    val duration: String,
    val requiredProgress: Float,
    val accent: Color,
    val claimed: Boolean = false,
)

data class InboxThread(
    val id: String,
    val title: String,
    val subtitle: String,
    val initials: String,
    val color: Color,
    val timeLabel: String,
    val unreadCount: Int,
    val isOfficial: Boolean = false,
    val linkedRoomId: String? = null,
    val messages: List<Pair<Boolean, String>> = emptyList(), // (isFromMe, text)
)

data class MedalItem(
    val id: String,
    val title: String,
    val description: String,
    val accent: Color,
    val unlocked: Boolean,
)

enum class MedalCategory(val label: String) {
    LEVEL("Level"),
    GIFT("Gift"),
    SVIP("SVIP"),
    VIP("VIP"),
    CP("CP"),
}

enum class MedalRank(val label: String, val primary: Color, val secondary: Color) {
    S("S", Color(0xFFFFD54F), Color(0xFFE65100)),
    A("A", Color(0xFFFF5252), Color(0xFFD81B60)),
    B("B", Color(0xFF40C4FF), Color(0xFF1565C0)),
    C("C", Color(0xFFFFB74D), Color(0xFF8D6E63)),
}

data class HonorMedal(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: MedalCategory,
    val rank: MedalRank,
    val primaryColor: Color,
    val secondaryColor: Color,
    val glyph: String,
    val targetValue: Int,
    val giftId: String? = null,
    val tierCostCoins: Long = 0L,
)

data class RocketReward(
    val title: String,
    val subtitle: String,
    val emoji: String,
    val accent: Color,
)

data class RocketTier(
    val level: Int,
    val title: String,
    val targetCoins: Long,
    val xpReward: Long,
    val topFrame: FrameStyle,
    val bodyColor: Color,
    val finColor: Color,
    val gemColor: Color,
    val accent: Color,
    val rewards: List<RocketReward>,
)

data class RoomRocketState(
    val activeLevel: Int = 1,
    val currentCoins: Long = 0L,
    val launchedCount: Int = 0,
    val lastLaunchedLevel: Int? = null,
    val showLaunchBanner: Boolean = false,
)

data class RocketCatcher(
    val uid: String,
    val name: String,
    val rank: Int, // 1, 2, or 3
)

data class GlobalRocketLaunch(
    val id: String,
    val boardId: String,
    val boardTitle: String,
    val hostName: String,
    val launcherName: String,
    val rocketLevel: Int,
    val targetCoins: Long,
    val xpReward: Long,
    val catchers: List<RocketCatcher> = emptyList(),
    val createdAtMillis: Long = System.currentTimeMillis(),
)

data class GameWinBanner(
    val id: Long,
    val playerName: String,
    val gameName: String,
    val winAmount: Long,
)
