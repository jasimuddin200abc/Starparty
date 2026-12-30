package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.*

object StarPartySeedData {

    val gifts = listOf(
        // Tab 1: Real / Live Animated Gifts (small 1K, 2K, 5K + moving bikes & animals 10K - 1M)
        GiftItem("rose_bouquet", "Rose Bouquet", 1_000L, Color(0xFFFF4D7D), "1K", false, "SPARKLE", GiftCategory.NORMAL, "🌹", "PULSE"),
        GiftItem("golden_mic", "Golden Mic", 2_000L, Color(0xFFFFC13B), "2K", false, "SPARKLE", GiftCategory.NORMAL, "🎤", "PULSE"),
        GiftItem("diamond_ring", "Diamond Gem", 5_000L, Color(0xFF40C4FF), "5K", false, "CROWN", GiftCategory.NORMAL, "💎", "PULSE"),
        GiftItem("street_moto", "Street Moto", 10_000L, Color(0xFFFF6E40), "LIVE", true, "CAR", GiftCategory.NORMAL, "🏍️", "RIDE"),
        GiftItem("racing_bike", "Superbike X", 25_000L, Color(0xFF00E5FF), "LIVE", true, "CAR", GiftCategory.NORMAL, "🏍️", "RIDE"),
        GiftItem("royal_horse", "Royal Horse", 50_000L, Color(0xFFFFB74D), "LIVE", true, "CAR", GiftCategory.NORMAL, "🐎", "RIDE"),
        GiftItem("golden_eagle", "Golden Eagle", 80_000L, Color(0xFFFFD54F), "LIVE", true, "DRAGON", GiftCategory.NORMAL, "🦅", "SOAR"),
        GiftItem("white_tiger", "White Tiger", 120_000L, Color(0xFFE0E0E0), "LIVE", true, "DRAGON", GiftCategory.NORMAL, "🐅", "RIDE"),
        GiftItem("royal_lion", "Royal Lion", 200_000L, Color(0xFFFFAB40), "LIVE", true, "CROWN", GiftCategory.NORMAL, "🦁", "SOAR"),
        GiftItem("supercar", "Apex Coupe", 350_000L, Color(0xFF2979FF), "LIVE", true, "CAR", GiftCategory.NORMAL, "🏎️", "RIDE"),
        GiftItem("mystic_peacock", "Mystic Peacock", 500_000L, Color(0xFF14E0A8), "LIVE", true, "YACHT", GiftCategory.NORMAL, "🦚", "SOAR"),
        GiftItem("golden_dragon", "Golden Dragon", 1_000_000L, Color(0xFFE040FB), "MAX", true, "DRAGON", GiftCategory.NORMAL, "🐉", "SOAR"),

        // Tab 2: Lucky Gifts (10, 20, 50, 100, 500, 1000 coins with random coin-back!)
        GiftItem("lucky_clover", "Lucky Clover", 10L, Color(0xFF00E676), "LUCK", false, "SPARKLE", GiftCategory.LUCKY, "🍀", "LUCKY"),
        GiftItem("lucky_dice", "Lucky Dice", 20L, Color(0xFF40C4FF), "LUCK", false, "SPARKLE", GiftCategory.LUCKY, "🎲", "LUCKY"),
        GiftItem("lucky_balloon", "Lucky Balloon", 50L, Color(0xFFFF4081), "LUCK", false, "SPARKLE", GiftCategory.LUCKY, "🎈", "LUCKY"),
        GiftItem("lucky_heart", "Lucky Heart", 100L, Color(0xFFFF5252), "LUCK", false, "SPARKLE", GiftCategory.LUCKY, "💖", "LUCKY"),
        GiftItem("lucky_crown", "Lucky Crown", 500L, Color(0xFFFFD54F), "LUCK", false, "CROWN", GiftCategory.LUCKY, "👑", "LUCKY"),
        GiftItem("lucky_chest", "Lucky Chest", 1_000L, Color(0xFFFFAB40), "LUCK", true, "CROWN", GiftCategory.LUCKY, "🎁", "LUCKY"),

        // Tab 3: Couple Gifts (1L = 100K, 2L = 200K, 5L = 500K, 10L = 1M — pairs sender & recipient!)
        GiftItem("cp_ring", "Promise Ring", 100_000L, Color(0xFFFF80AB), "CP", true, "CROWN", GiftCategory.COUPLE, "💍", "HEART"),
        GiftItem("cp_castle", "Love Castle", 200_000L, Color(0xFFEA80FC), "CP", true, "YACHT", GiftCategory.COUPLE, "🏰", "HEART"),
        GiftItem("cp_wedding", "Royal Wedding", 500_000L, Color(0xFFFF4081), "CP", true, "CROWN", GiftCategory.COUPLE, "💐", "HEART"),
        GiftItem("cp_forever", "Forever Crown", 1_000_000L, Color(0xFFFFD54F), "CP MAX", true, "DRAGON", GiftCategory.COUPLE, "💞", "HEART"),
    )

    val rocketTiers = listOf(
        RocketTier(
            level = 1,
            title = "Bronze Spark",
            targetCoins = 2_000_000L,
            xpReward = 4_000_000L, // 40 Lakh XP
            topFrame = FrameStyle.LION_ROYAL_WINGS,
            bodyColor = Color(0xFFD7A078),
            finColor = Color(0xFF8D5524),
            gemColor = Color(0xFFFF5252),
            accent = Color(0xFFFFB74D),
            rewards = listOf(
                RocketReward("Top 1: 1M Gift", "Free Gift", "🎁", Color(0xFFFF4081)),
                RocketReward("Top 1: Frame", "15 Days", "🛡️", Color(0xFFFFB74D)),
                RocketReward("Rocket Entry", "Top 1 Ride", "🚀", Color(0xFFFFCA28)),
                RocketReward("Top 1 & 2", "500K Coins", "🪙", Color(0xFFFFD54F)),
                RocketReward("4M XP Drop", "Top 1–3", "⚡", Color(0xFF40C4FF)),
                RocketReward("Visitor Drop", "Up to 100K", "💎", Color(0xFF14E0A8)),
            ),
        ),
        RocketTier(
            level = 2,
            title = "Emerald Nova",
            targetCoins = 4_000_000L,
            xpReward = 8_000_000L, // 80 Lakh XP
            topFrame = FrameStyle.PURPLE_ROYAL_WINGS,
            bodyColor = Color(0xFFB0C4DE),
            finColor = Color(0xFF00BFA5),
            gemColor = Color(0xFF14E0A8),
            accent = Color(0xFF14E0A8),
            rewards = listOf(
                RocketReward("Top 1: 1M Gift", "Free Gift", "🎁", Color(0xFFFF4081)),
                RocketReward("Top 1: Frame", "15 Days", "💠", Color(0xFF14E0A8)),
                RocketReward("Rocket Entry", "Top 1 Ride", "🚀", Color(0xFF69F0AE)),
                RocketReward("Top 1 & 2", "500K Coins", "🪙", Color(0xFFFFD54F)),
                RocketReward("8M XP Drop", "Top 1–3", "⚡", Color(0xFF40C4FF)),
                RocketReward("Visitor Drop", "Up to 100K", "💎", Color(0xFF64FFDA)),
            ),
        ),
        RocketTier(
            level = 3,
            title = "Sapphire Storm",
            targetCoins = 6_000_000L,
            xpReward = 16_000_000L, // 1.6 Cr XP
            topFrame = FrameStyle.DIAMOND_ICE,
            bodyColor = Color(0xFFFFD54F),
            finColor = Color(0xFF2979FF),
            gemColor = Color(0xFF448AFF),
            accent = Color(0xFF40C4FF),
            rewards = listOf(
                RocketReward("Top 1: 1M Gift", "Free Gift", "🎁", Color(0xFFFF4081)),
                RocketReward("Top 1: Frame", "15 Days", "🔷", Color(0xFF448AFF)),
                RocketReward("Rocket Entry", "Top 1 Ride", "🚀", Color(0xFF82B1FF)),
                RocketReward("Top 1 & 2", "500K Coins", "🪙", Color(0xFFFFD54F)),
                RocketReward("16M XP Drop", "Top 1–3", "⚡", Color(0xFF40C4FF)),
                RocketReward("Visitor Drop", "Up to 100K", "💎", Color(0xFF536DFE)),
            ),
        ),
        RocketTier(
            level = 4,
            title = "Amethyst Lord",
            targetCoins = 8_000_000L,
            xpReward = 32_000_000L, // 3.2 Cr XP
            topFrame = FrameStyle.ANGEL_HALO,
            bodyColor = Color(0xFFFFD740),
            finColor = Color(0xFFAA00FF),
            gemColor = Color(0xFFE040FB),
            accent = Color(0xFFE040FB),
            rewards = listOf(
                RocketReward("Top 1: 1M Gift", "Free Gift", "🎁", Color(0xFFFF4081)),
                RocketReward("Top 1: Frame", "15 Days", "🔮", Color(0xFFE040FB)),
                RocketReward("Rocket Entry", "Top 1 Ride", "🚀", Color(0xFFEA80FC)),
                RocketReward("Top 1 & 2", "500K Coins", "🪙", Color(0xFFFFD54F)),
                RocketReward("32M XP Drop", "Top 1–3", "⚡", Color(0xFF40C4FF)),
                RocketReward("Visitor Drop", "Up to 100K", "💎", Color(0xFFB388FF)),
            ),
        ),
        RocketTier(
            level = 5,
            title = "Imperial Gold",
            targetCoins = 10_000_000L,
            xpReward = 64_000_000L, // 6.4 Cr XP
            topFrame = FrameStyle.FIRE_DRAGON,
            bodyColor = Color(0xFFFFC400),
            finColor = Color(0xFFD50000),
            gemColor = Color(0xFFFF1744),
            accent = Color(0xFFFFD54F),
            rewards = listOf(
                RocketReward("Top 1: 1M Gift", "Free Gift", "🎁", Color(0xFFFF4081)),
                RocketReward("Top 1: Frame", "15 Days", "👑", Color(0xFFFFD54F)),
                RocketReward("Rocket Entry", "Top 1 Ride", "🚀", Color(0xFFFFAB40)),
                RocketReward("Top 1 & 2", "500K Coins", "🪙", Color(0xFFFFD54F)),
                RocketReward("64M XP Drop", "Top 1–3", "⚡", Color(0xFF40C4FF)),
                RocketReward("Visitor Drop", "Up to 100K", "💎", Color(0xFFFF6E40)),
            ),
        ),
    )

    val greedyChips = listOf(10_000L, 50_000L, 500_000L, 1_000_000L, 5_000_000L)

    // Arranged clockwise around the central mascot wheel (8 items)
    val greedyTreasures = listOf(
        GreedyTreasure("carpet", "Magic Carpet", 2, Color(0xFFFF4D7D), Color(0xFF421A3B), "CARPET"),
        GreedyTreasure("lamp", "Golden Lamp", 45, Color(0xFFFFD54F), Color(0xFF443114), "LAMP"),
        GreedyTreasure("potion", "Star Potion", 5, Color(0xFFB388FF), Color(0xFF2E1A4D), "POTION"),
        GreedyTreasure("key", "Royal Key", 5, Color(0xFF40C4FF), Color(0xFF12324A), "KEY"),
        GreedyTreasure("ring", "Ruby Ring", 5, Color(0xFFFF5252), Color(0xFF451624), "RING"),
        GreedyTreasure("necklace", "Gem Collar", 5, Color(0xFFFFAB40), Color(0xFF422714), "NECKLACE"),
        GreedyTreasure("scroll", "Oracle Scroll", 10, Color(0xFFFFD180), Color(0xFF3E2B19), "SCROLL"),
        GreedyTreasure("crystal", "Galaxy Orb", 15, Color(0xFF64FFDA), Color(0xFF123842), "CRYSTAL"),
    )

    // No pre-populated boards: only real boards opened by authenticated users appear.
    val rooms: List<VoiceRoom> = emptyList()

    val initialRoomMessages: List<RoomMessage> = emptyList()

    fun leaderboardFor(period: LeaderboardPeriod): List<LeaderboardEntry> {
        val multiplier = when (period) {
            LeaderboardPeriod.DAILY -> 1.0
            LeaderboardPeriod.WEEKLY -> 4.6
            LeaderboardPeriod.MONTHLY -> 16.4
        }
        val base = listOf(
            Triple("NINA", 19.4, 121) to Pair(Color(0xFFE040FB), "SVIP6"),
            Triple("ZAYN", 9.8, 79) to Pair(Color(0xFF2979FF), "SVIP4"),
            Triple("SORA", 7.5, 80) to Pair(Color(0xFFFF4081), "SVIP3"),
            Triple("VOID Nova", 7.1, 104) to Pair(Color(0xFF00BFA5), "SVIP4"),
            Triple("VOID Rafi", 6.3, 76) to Pair(Color(0xFFFFAB40), "SVIP2"),
            Triple("Echo King", 5.2, 73) to Pair(Color(0xFF536DFE), "SVIP3"),
            Triple("Clara Star", 4.7, 63) to Pair(Color(0xFF26A69A), "SVIP2"),
            Triple("Ahmed BMN", 3.9, 42) to Pair(Color(0xFFFF7043), "SVIP2"),
            Triple("Dabil", 3.4, 44) to Pair(Color(0xFF14C99E), "SVIP2"),
            Triple("Hera Moni", 2.8, 51) to Pair(Color(0xFFEC407A), "SVIP1"),
        )
        return base.mapIndexed { idx, (info, style) ->
            val score = info.second * multiplier
            val label = if (score >= 100) "${"%.0f".format(score)}B" else "${"%.1f".format(score)}B"
            LeaderboardEntry(
                rank = idx + 1,
                name = info.first,
                initials = info.first.take(2).uppercase(),
                avatarColor = style.first,
                level = info.third,
                svipLabel = style.second,
                scoreText = label,
                scoreValue = (score * 1000).toLong(),
                badgeTitle = when (idx) {
                    0 -> "PRINCE"
                    1 -> "KNIGHT"
                    2 -> "DUCHESS"
                    else -> null
                },
            )
        }
    }

    val svipTiers = listOf(
        SvipTier(
            tier = 1,
            title = "Tiger Vanguard",
            subtitle = "Fierce entrance presence & amber halo",
            frame = FrameStyle.TIGER_CREST,
            rideName = "Amber Striker Bike",
            unlockCost = 80_000L,
            perks = listOf("Tiger Avatar Frame", "VIP Chat Bubble", "+10% Room XP", "Priority Mic Queue"),
        ),
        SvipTier(
            tier = 2,
            title = "Lion Sovereign",
            subtitle = "Golden roar banner across every room",
            frame = FrameStyle.LION_SOVEREIGN,
            rideName = "Solar Apex Coupe",
            unlockCost = 150_000L,
            perks = listOf("Lion Crest Frame", "Room Entry Spotlight", "+25% Room XP", "Anti-Kick Shield"),
        ),
        SvipTier(
            tier = 3,
            title = "Phoenix Ascendant",
            subtitle = "Blazing feathered wings & sparkle trail",
            frame = FrameStyle.PHOENIX_FLAME,
            rideName = "Crimson Sky Yacht",
            unlockCost = 300_000L,
            perks = listOf("Winged Phoenix Frame", "Global Gift Shoutout", "+40% Room XP", "Exclusive Sticker Pack"),
        ),
        SvipTier(
            tier = 4,
            title = "Dragon Emperor",
            subtitle = "Supreme obsidian-gold throne status",
            frame = FrameStyle.DRAGON_EMPEROR,
            rideName = "Mythic Dragon Chariot",
            unlockCost = 600_000L,
            perks = listOf("Dragon Emperor Frame", "Full-Room Entrance Show", "+65% Room XP", "Custom 6-Digit ID"),
        ),
    )

    val storeItems = listOf(
        // 16 Paid Custom Avatar Frames (base duration: 15 Days, rates 10K to 100K)
        StoreItem("f_bd_heritage", "Bangladesh Pride", "Frame", 15_000L, Color(0xFF00A859), FrameStyle.BD_HERITAGE, "15 Days"),
        StoreItem("f_in_heritage", "India Pride", "Frame", 15_000L, Color(0xFFFF9933), FrameStyle.IN_HERITAGE, "15 Days"),
        StoreItem("f_pk_heritage", "Pakistan Pride", "Frame", 15_000L, Color(0xFF1B8A4E), FrameStyle.PK_HERITAGE, "15 Days"),
        StoreItem("f_couple_love", "Couple Love", "Frame", 35_000L, Color(0xFFFF4081), FrameStyle.COUPLE_LOVE, "15 Days"),
        StoreItem("f_crimson_heart", "Crimson Heart", "Frame", 28_000L, Color(0xFFD50000), FrameStyle.CRIMSON_HEART, "15 Days"),
        StoreItem("f_lion_wings", "Lion Royal Wings", "Frame", 75_000L, Color(0xFFFFD54F), FrameStyle.LION_ROYAL_WINGS, "15 Days"),
        StoreItem("f_purple_wings", "Royal Purple Wings", "Frame", 65_000L, Color(0xFFE040FB), FrameStyle.PURPLE_ROYAL_WINGS, "15 Days"),
        StoreItem("f_gamer_plasma", "Pro Gamer Plasma", "Frame", 45_000L, Color(0xFF2979FF), FrameStyle.GAMER_PLASMA, "15 Days"),
        StoreItem("f_diamond_ice", "Diamond Ice", "Frame", 85_000L, Color(0xFF80D8FF), FrameStyle.DIAMOND_ICE, "15 Days"),
        StoreItem("f_fire_dragon", "Inferno Dragon", "Frame", 100_000L, Color(0xFFFF6D00), FrameStyle.FIRE_DRAGON, "15 Days"),
        StoreItem("f_angel_halo", "Angel Halo Wings", "Frame", 90_000L, Color(0xFFFFFFFF), FrameStyle.ANGEL_HALO, "15 Days"),
        StoreItem("f_azure_banner", "Azure Sovereign", "Frame", 55_000L, Color(0xFF2962FF), FrameStyle.AZURE_BANNER, "15 Days"),
        StoreItem("f_cyber_gamer", "Cyber Neon Gamer", "Frame", 10_000L, Color(0xFF00E5FF), FrameStyle.CYBER_GAMER, "15 Days"),
        StoreItem("f_golden_rose", "Golden Rose", "Frame", 40_000L, Color(0xFFFFCA28), FrameStyle.GOLDEN_ROSE, "15 Days"),
        StoreItem("f_butterfly", "Amethyst Butterfly", "Frame", 50_000L, Color(0xFFBA68C8), FrameStyle.PURPLE_BUTTERFLY, "15 Days"),
        StoreItem("f_shadow_phoenix", "Shadow Phoenix", "Frame", 95_000L, Color(0xFFFF6E40), FrameStyle.SHADOW_PHOENIX, "15 Days"),
        // Rides & Chat Bubbles
        StoreItem("r_coupe", "Apex Coupe Ride", "Ride", 45_000L, Color(0xFF2E9CFF), durationLabel = "15 Days"),
        StoreItem("r_yacht", "Golden Yacht Entry", "Ride", 100_000L, Color(0xFFFFC13B), durationLabel = "15 Days"),
        StoreItem("b_aurora", "Aurora Chat Bubble", "Bubble", 18_000L, Color(0xFF26E6D2), durationLabel = "15 Days"),
    )

    val initialBag = listOf(
        BagItem("b1", "Star Rose", "Gift", 12, Color(0xFFFF4D7D)),
        BagItem("b2", "Golden Mic", "Gift", 5, Color(0xFFFFC13B)),
        BagItem("b3", "Royal Gold Frame", "Frame", 1, Color(0xFFFFC13B)),
        BagItem("b4", "Double XP Ticket", "Boost", 3, Color(0xFF14C99E)),
    )

    val eventRewards = listOf(
        EventRewardItem("Top 1", "4-Digit Golden ID", "7Day", 0.25f, Color(0xFFFFC13B)),
        EventRewardItem("Top 2", "Neon Starlight Frame", "7Day", 0.45f, Color(0xFF26E6D2)),
        EventRewardItem("Top 3", "Dragon Fire Frame", "7Day", 0.65f, Color(0xFFFF5252)),
        EventRewardItem("Milestone", "Grand Prix Ride", "7Day", 0.85f, Color(0xFF2E9CFF)),
    )

    val inboxThreads = listOf(
        InboxThread(
            id = "t_official",
            title = "STAR Party Official",
            subtitle = "Dragon Raid bonus chest is live now!",
            initials = "SP",
            color = Color(0xFF14C99E),
            timeLabel = "Now",
            unreadCount = 2,
            isOfficial = true,
            linkedRoomId = null,
            messages = listOf(
                false to "Welcome to STAR Party! Redeem code STAR2026 in CD-KEY for +50,000 bonus coins.",
                false to "Tap the + button on the Rooms screen to open your own live board from any country!",
            ),
        ),
        InboxThread(
            id = "t_nova",
            title = "Nova",
            subtitle = "See you on the mic at 9 PM!",
            initials = "NV",
            color = Color(0xFFE040FB),
            timeLabel = "4m",
            unreadCount = 1,
            linkedRoomId = null,
            messages = listOf(
                false to "Hey! Open a live board anytime and invite friends to join!",
                true to "Sure thing, going live soon!",
                false to "See you on the mic at 9 PM!",
            ),
        ),
        InboxThread(
            id = "t_joy",
            title = "Joy Star",
            subtitle = "Ready for a 4v4 PK battle?",
            initials = "JS",
            color = Color(0xFFFF5252),
            timeLabel = "18m",
            unreadCount = 2,
            linkedRoomId = null,
            messages = listOf(
                false to "Open a PK board whenever you're ready!",
            ),
        ),
        InboxThread(
            id = "t_clara",
            title = "Clara",
            subtitle = "Welcome to STAR Party!",
            initials = "CL",
            color = Color(0xFF00897B),
            timeLabel = "1h",
            unreadCount = 1,
            linkedRoomId = null,
            messages = listOf(
                false to "Welcome to STAR Party! Share your board from any country worldwide.",
            ),
        ),
    )

    val initialMedals = listOf(
        MedalItem("m1", "Party Starter", "Join your first live voice room", Color(0xFF14C99E), true),
        MedalItem("m2", "Golden Host", "Take the microphone in a room", Color(0xFFFFC13B), true),
        MedalItem("m3", "Gift Legend", "Send a luxury yacht or dragon gift", Color(0xFFFF4D7D), false),
        MedalItem("m4", "PK Champion", "Score points in a 4v4 PK battle", Color(0xFF2E9CFF), false),
        MedalItem("m5", "Lucky Star", "Win a round in Greedy Star", Color(0xFF8C52FF), false),
        MedalItem("m6", "Dragon Slayer", "Contribute to a Dragon Raid event", Color(0xFFFF6E40), false),
    )
}
