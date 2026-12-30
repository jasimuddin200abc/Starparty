package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.FrameStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.starPartyDataStore by preferencesDataStore(name = "star_party_prefs")

data class PersistedProfile(
    val name: String,
    val coins: Long,
    val level: Int,
    val equippedFrame: FrameStyle,
    val ownedFrames: Set<String>,
    val redeemedCodes: Set<String>,
    val soundEnabled: Boolean,
    val vibrationEnabled: Boolean,
    val notificationsEnabled: Boolean,
    val roomAlertsEnabled: Boolean,
    val giftAlertsEnabled: Boolean,
    val boundContact: String,
    val blockedUsersRaw: Set<String>,
    val language: String,
    val languageCode: String,
    val dailyCheckInClaimed: Boolean,
    val equippedMedalIds: List<String>,
    val vipTier: Int,
    val svipTier: Int,
    val cpLevel: Int,
    val giftSendCountsRaw: Set<String>,
    val announcement: String,
    val avatarUri: String,
    val bgImageUri: String,
    val numericId: Long,
)

class StarPartyPreferences(private val context: Context) {
    private object Keys {
        val NAME = stringPreferencesKey("user_name")
        val COINS = longPreferencesKey("user_coins")
        val LEVEL = intPreferencesKey("user_level")
        val EQUIPPED_FRAME = stringPreferencesKey("equipped_frame")
        val OWNED_FRAMES = stringSetPreferencesKey("owned_frames")
        val REDEEMED_CODES = stringSetPreferencesKey("redeemed_codes")
        val SOUND = booleanPreferencesKey("sound_enabled")
        val VIBRATION = booleanPreferencesKey("vibration_enabled")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val ROOM_ALERTS = booleanPreferencesKey("room_alerts_enabled")
        val GIFT_ALERTS = booleanPreferencesKey("gift_alerts_enabled")
        val BOUND_CONTACT = stringPreferencesKey("bound_contact")
        val BLOCKED_USERS = stringSetPreferencesKey("blocked_users")
        val LANGUAGE = stringPreferencesKey("language")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val DAILY_CLAIMED = booleanPreferencesKey("daily_claimed")
        val EQUIPPED_MEDALS = stringPreferencesKey("equipped_medals_csv")
        val VIP_TIER = intPreferencesKey("vip_tier")
        val SVIP_TIER = intPreferencesKey("svip_tier")
        val CP_LEVEL = intPreferencesKey("cp_level")
        val GIFT_SEND_COUNTS = stringSetPreferencesKey("gift_send_counts")
        val ANNOUNCEMENT = stringPreferencesKey("user_announcement")
        val AVATAR_URI = stringPreferencesKey("user_avatar_uri")
        val BG_IMAGE_URI = stringPreferencesKey("user_bg_image_uri")
        val NUMERIC_ID = longPreferencesKey("user_numeric_id")
    }

    val profileFlow: Flow<PersistedProfile> = context.starPartyDataStore.data.map { prefs ->
        val frameName = prefs[Keys.EQUIPPED_FRAME] ?: FrameStyle.GOLDEN_CROWN.name
        val frame = FrameStyle.entries.firstOrNull { it.name == frameName } ?: FrameStyle.GOLDEN_CROWN
        PersistedProfile(
            name = prefs[Keys.NAME] ?: "Dabil",
            coins = prefs[Keys.COINS] ?: 285_600L,
            level = prefs[Keys.LEVEL] ?: 44,
            equippedFrame = frame,
            ownedFrames = prefs[Keys.OWNED_FRAMES] ?: setOf(FrameStyle.GOLDEN_CROWN.name),
            redeemedCodes = prefs[Keys.REDEEMED_CODES] ?: emptySet(),
            soundEnabled = prefs[Keys.SOUND] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION] ?: true,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            roomAlertsEnabled = prefs[Keys.ROOM_ALERTS] ?: true,
            giftAlertsEnabled = prefs[Keys.GIFT_ALERTS] ?: true,
            boundContact = prefs[Keys.BOUND_CONTACT] ?: "",
            blockedUsersRaw = prefs[Keys.BLOCKED_USERS] ?: emptySet(),
            language = prefs[Keys.LANGUAGE] ?: "English",
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "en",
            dailyCheckInClaimed = prefs[Keys.DAILY_CLAIMED] ?: false,
            equippedMedalIds = (prefs[Keys.EQUIPPED_MEDALS] ?: "svip_1,vip_1,cp_1")
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .take(MedalCatalog.MAX_EQUIPPED_SLOTS),
            vipTier = prefs[Keys.VIP_TIER] ?: 1,
            svipTier = prefs[Keys.SVIP_TIER] ?: 2,
            cpLevel = prefs[Keys.CP_LEVEL] ?: 1,
            giftSendCountsRaw = prefs[Keys.GIFT_SEND_COUNTS] ?: emptySet(),
            announcement = prefs[Keys.ANNOUNCEMENT] ?: "",
            avatarUri = prefs[Keys.AVATAR_URI] ?: "",
            bgImageUri = prefs[Keys.BG_IMAGE_URI] ?: "",
            numericId = prefs[Keys.NUMERIC_ID] ?: 0L,
        )
    }

    suspend fun saveCoins(coins: Long) {
        context.starPartyDataStore.edit { it[Keys.COINS] = coins }
    }

    suspend fun saveName(name: String) {
        context.starPartyDataStore.edit { it[Keys.NAME] = name }
    }

    suspend fun saveLevel(level: Int) {
        context.starPartyDataStore.edit { it[Keys.LEVEL] = level }
    }

    suspend fun saveEquippedFrame(frame: FrameStyle) {
        context.starPartyDataStore.edit { it[Keys.EQUIPPED_FRAME] = frame.name }
    }

    suspend fun addOwnedFrame(frame: FrameStyle) {
        context.starPartyDataStore.edit {
            val current = it[Keys.OWNED_FRAMES] ?: setOf(FrameStyle.GOLDEN_CROWN.name)
            it[Keys.OWNED_FRAMES] = current + frame.name
        }
    }

    suspend fun addRedeemedCode(code: String) {
        context.starPartyDataStore.edit {
            val current = it[Keys.REDEEMED_CODES] ?: emptySet()
            it[Keys.REDEEMED_CODES] = current + code
        }
    }

    suspend fun saveSettings(
        sound: Boolean,
        vibration: Boolean,
        notifications: Boolean,
        language: String,
        languageCode: String? = null,
        roomAlerts: Boolean? = null,
        giftAlerts: Boolean? = null,
    ) {
        context.starPartyDataStore.edit {
            it[Keys.SOUND] = sound
            it[Keys.VIBRATION] = vibration
            it[Keys.NOTIFICATIONS] = notifications
            it[Keys.LANGUAGE] = language
            languageCode?.let { code -> it[Keys.LANGUAGE_CODE] = code }
            roomAlerts?.let { r -> it[Keys.ROOM_ALERTS] = r }
            giftAlerts?.let { g -> it[Keys.GIFT_ALERTS] = g }
        }
    }

    suspend fun saveBoundContact(contact: String) {
        context.starPartyDataStore.edit { it[Keys.BOUND_CONTACT] = contact.trim() }
    }

    suspend fun saveBlockedUsers(rawEntries: Set<String>) {
        context.starPartyDataStore.edit { it[Keys.BLOCKED_USERS] = rawEntries }
    }

    suspend fun saveLanguage(name: String, code: String) {
        context.starPartyDataStore.edit {
            it[Keys.LANGUAGE] = name
            it[Keys.LANGUAGE_CODE] = code
        }
    }

    suspend fun saveDailyClaimed(claimed: Boolean) {
        context.starPartyDataStore.edit { it[Keys.DAILY_CLAIMED] = claimed }
    }

    suspend fun saveEquippedMedals(ids: List<String>) {
        context.starPartyDataStore.edit {
            it[Keys.EQUIPPED_MEDALS] = ids.distinct().take(MedalCatalog.MAX_EQUIPPED_SLOTS).joinToString(",")
        }
    }

    suspend fun saveTiersAndGifts(vipTier: Int, svipTier: Int, cpLevel: Int, giftCounts: Map<String, Int>) {
        context.starPartyDataStore.edit {
            it[Keys.VIP_TIER] = vipTier
            it[Keys.SVIP_TIER] = svipTier
            it[Keys.CP_LEVEL] = cpLevel
            it[Keys.GIFT_SEND_COUNTS] = giftCounts.entries.map { (k, v) -> "$k:$v" }.toSet()
        }
    }

    suspend fun saveProfileExtras(
        name: String? = null,
        announcement: String? = null,
        avatarUri: String? = null,
        bgImageUri: String? = null,
        numericId: Long? = null,
    ) {
        context.starPartyDataStore.edit {
            name?.let { v -> it[Keys.NAME] = v }
            announcement?.let { v -> it[Keys.ANNOUNCEMENT] = v }
            avatarUri?.let { v -> it[Keys.AVATAR_URI] = v }
            bgImageUri?.let { v -> it[Keys.BG_IMAGE_URI] = v }
            numericId?.let { v -> if (v >= 1000L) it[Keys.NUMERIC_ID] = v }
        }
    }
}
