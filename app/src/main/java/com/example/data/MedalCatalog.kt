package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.HonorMedal
import com.example.model.MedalCategory
import com.example.model.MedalRank
import com.example.model.UserProfile

object MedalCatalog {
    const val MAX_EQUIPPED_SLOTS = 10

    val levelMedals: List<HonorMedal> = listOf(10, 20, 30, 40, 50, 60, 70, 80, 90, 100).map { lvl ->
        val rank = when {
            lvl >= 80 -> MedalRank.S
            lvl >= 50 -> MedalRank.A
            lvl >= 30 -> MedalRank.B
            else -> MedalRank.C
        }
        val (p, s) = when {
            lvl >= 90 -> Color(0xFFFFD54F) to Color(0xFFD500F9)
            lvl >= 70 -> Color(0xFFFF6D00) to Color(0xFFFFD740)
            lvl >= 50 -> Color(0xFFFF4081) to Color(0xFFFFAB40)
            lvl >= 30 -> Color(0xFF00E5FF) to Color(0xFF2979FF)
            else -> Color(0xFF14E0A8) to Color(0xFF00897B)
        }
        HonorMedal(
            id = "lvl_$lvl",
            title = "Lv.$lvl Master",
            subtitle = "Reach Level $lvl by sending gifts",
            category = MedalCategory.LEVEL,
            rank = rank,
            primaryColor = p,
            secondaryColor = s,
            glyph = "Lv.$lvl",
            targetValue = lvl,
        )
    }

    val giftMedals: List<HonorMedal> = StarPartySeedData.gifts
        .take(12)
        .mapIndexed { idx, gift ->
            val rank = when {
                gift.costCoins >= 200_000L -> MedalRank.S
                gift.costCoins >= 50_000L -> MedalRank.A
                gift.costCoins >= 10_000L -> MedalRank.B
                else -> MedalRank.C
            }
            HonorMedal(
                id = "gift_${gift.id}",
                title = "${gift.name} Star",
                subtitle = "Send ${gift.name} 10 times",
                category = MedalCategory.GIFT,
                rank = rank,
                primaryColor = gift.accent,
                secondaryColor = if (idx % 2 == 0) Color(0xFFFFD54F) else Color(0xFF7C4DFF),
                glyph = gift.emoji,
                targetValue = 10,
                giftId = gift.id,
            )
        }

    val svipMedals: List<HonorMedal> = (1..10).map { tier ->
        val rank = when {
            tier >= 8 -> MedalRank.S
            tier >= 5 -> MedalRank.A
            tier >= 3 -> MedalRank.B
            else -> MedalRank.C
        }
        HonorMedal(
            id = "svip_$tier",
            title = "SVIP $tier",
            subtitle = "Unlock SVIP Tier $tier",
            category = MedalCategory.SVIP,
            rank = rank,
            primaryColor = Color(0xFFFFD54F),
            secondaryColor = when {
                tier >= 8 -> Color(0xFFD50000)
                tier >= 5 -> Color(0xFFAA00FF)
                tier >= 3 -> Color(0xFFFF6D00)
                else -> Color(0xFF00897B)
            },
            glyph = "S$tier",
            targetValue = tier,
            tierCostCoins = tier * 50_000L,
        )
    }

    val vipMedals: List<HonorMedal> = (1..10).map { tier ->
        val rank = when {
            tier >= 8 -> MedalRank.S
            tier >= 5 -> MedalRank.A
            tier >= 3 -> MedalRank.B
            else -> MedalRank.C
        }
        HonorMedal(
            id = "vip_$tier",
            title = "VIP $tier",
            subtitle = "Unlock VIP Tier $tier",
            category = MedalCategory.VIP,
            rank = rank,
            primaryColor = Color(0xFF40C4FF),
            secondaryColor = when {
                tier >= 8 -> Color(0xFFFFD54F)
                tier >= 5 -> Color(0xFFE040FB)
                tier >= 3 -> Color(0xFF2962FF)
                else -> Color(0xFF00BFA5)
            },
            glyph = "V$tier",
            targetValue = tier,
            tierCostCoins = tier * 25_000L,
        )
    }

    val cpMedals: List<HonorMedal> = (1..8).map { lvl ->
        val rank = when {
            lvl >= 7 -> MedalRank.S
            lvl >= 5 -> MedalRank.A
            lvl >= 3 -> MedalRank.B
            else -> MedalRank.C
        }
        HonorMedal(
            id = "cp_$lvl",
            title = "CP Lv.$lvl Love",
            subtitle = "Reach Couple Level $lvl",
            category = MedalCategory.CP,
            rank = rank,
            primaryColor = Color(0xFFFF4081),
            secondaryColor = Color(0xFFFFD54F),
            glyph = "💞$lvl",
            targetValue = lvl,
        )
    }

    val allMedals: List<HonorMedal> =
        levelMedals + giftMedals + svipMedals + vipMedals + cpMedals

    fun byId(id: String): HonorMedal? = allMedals.firstOrNull { it.id == id }

    fun byCategory(category: MedalCategory): List<HonorMedal> = when (category) {
        MedalCategory.LEVEL -> levelMedals
        MedalCategory.GIFT -> giftMedals
        MedalCategory.SVIP -> svipMedals
        MedalCategory.VIP -> vipMedals
        MedalCategory.CP -> cpMedals
    }

    fun progressOf(
        medal: HonorMedal,
        user: UserProfile,
        giftSendCounts: Map<String, Int>,
    ): Int = when (medal.category) {
        MedalCategory.LEVEL -> user.level.coerceAtMost(medal.targetValue)
        MedalCategory.GIFT -> (giftSendCounts[medal.giftId.orEmpty()] ?: 0).coerceAtMost(medal.targetValue)
        MedalCategory.SVIP -> user.svipTier.coerceAtMost(medal.targetValue)
        MedalCategory.VIP -> user.vipTier.coerceAtMost(medal.targetValue)
        MedalCategory.CP -> user.cpLevel.coerceAtMost(medal.targetValue)
    }

    fun isUnlocked(
        medal: HonorMedal,
        user: UserProfile,
        giftSendCounts: Map<String, Int>,
    ): Boolean = progressOf(medal, user, giftSendCounts) >= medal.targetValue
}
