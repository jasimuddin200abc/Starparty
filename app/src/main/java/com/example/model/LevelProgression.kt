package com.example.model

/**
 * Gift-based Level progression from Lv.1 up to Lv.100.
 *
 * Base requirement:
 * - Lv.1 -> Lv.2: 20,000 gift coins (20K)
 * - Lv.2 -> Lv.3: 40,000 gift coins (40K — exact 2x of Lv.1)
 * - Each subsequent level up to Lv.100 increases by +20,000 coins per level (level * 20,000L),
 *   keeping Lv.100 cleanly reachable without integer overflow.
 */
object LevelProgression {
    const val MIN_LEVEL = 1
    const val MAX_LEVEL = 100
    const val BASE_LEVEL_COINS = 20_000L

    fun coinsRequiredForNextLevel(level: Int): Long {
        if (level >= MAX_LEVEL) return 0L
        return level.coerceIn(MIN_LEVEL, MAX_LEVEL - 1) * BASE_LEVEL_COINS
    }

    data class LevelStatus(
        val level: Int,
        val currentLevelCoins: Long,
        val nextLevelCoinsRequired: Long,
        val progress: Float,
    )

    fun fromTotalGiftCoins(totalGiftCoins: Long): LevelStatus {
        var remaining = totalGiftCoins.coerceAtLeast(0L)
        var level = MIN_LEVEL
        while (level < MAX_LEVEL) {
            val need = coinsRequiredForNextLevel(level)
            if (remaining >= need) {
                remaining -= need
                level += 1
            } else {
                val pct = (remaining.toFloat() / need.toFloat()).coerceIn(0f, 1f)
                return LevelStatus(
                    level = level,
                    currentLevelCoins = remaining,
                    nextLevelCoinsRequired = need,
                    progress = pct,
                )
            }
        }
        return LevelStatus(
            level = MAX_LEVEL,
            currentLevelCoins = 0L,
            nextLevelCoinsRequired = 0L,
            progress = 1f,
        )
    }
}
