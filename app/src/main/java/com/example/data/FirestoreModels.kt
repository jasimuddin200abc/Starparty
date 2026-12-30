package com.example.data

import android.util.Log
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

@Keep
@IgnoreExtraProperties
data class UserDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val numericId: Long = 0L,
    val displayName: String = "",
    val announcement: String = "",
    val avatarUri: String = "",
    val bgImageUri: String = "",
    val countryCode: String = "BD",
    val countryName: String = "Bangladesh",
    val level: Long = 1L,
    val coins: Long = 285_600L,
    val diamonds: Long = 0L,
    val pendingWeeklyCents: Long = 0L,
    val salaryAccountCents: Long = 0L,
    val lastSalarySettlementMs: Long = 0L,
    val totalGiftCoinsSent: Long = 0L,
    val equippedFrame: String = "GOLDEN_CROWN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BoardDoc(
    @DocumentId val id: String = "",
    val hostUid: String = "",
    val hostName: String = "",
    val hostInitials: String = "ST",
    val hostLevel: Long = 1L,
    val hostColorHex: String = "#14C99E",
    val roomCode: String = "",
    val title: String = "",
    val category: String = "Party",
    val countryCode: String = "BD",
    val countryName: String = "Bangladesh",
    val active: Boolean = true,
    val pkActive: Boolean = false,
    val viewerCount: Long = 1L,
    val announcement: String = "",
    val coverImageUri: String = "",
    val isLocked: Boolean = false,
    val lockPin: String = "",
    val allMicMuted: Boolean = false,
    val adminUids: List<String> = emptyList(),
    val kickedUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BoardMessageDoc(
    @DocumentId val id: String = "",
    val boardId: String = "",
    val boardActive: Boolean = true,
    val senderUid: String = "",
    val senderName: String = "",
    val senderInitials: String = "ST",
    val senderLevel: Long = 1L,
    val countryCode: String = "BD",
    val text: String = "",
    val kind: String = "CHAT",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RocketLaunchDoc(
    @DocumentId val id: String = "",
    val boardId: String = "",
    val boardTitle: String = "",
    val hostName: String = "",
    val launcherUid: String = "",
    val launcherName: String = "",
    val rocketLevel: Long = 1L,
    val targetCoins: Long = 2_000_000L,
    val xpReward: Long = 4_000_000L,
    val catcherUids: List<String> = emptyList(),
    val catcherNames: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = try {
        FirebaseAuth.getInstance().currentUser
    } catch (_: Exception) {
        null
    }

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}
