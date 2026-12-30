package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class StarPartyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in before accessing Firestore.")
    }

    fun observeUserProfile(userId: String): Flow<UserDoc?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun allocateNextUserId(): Long {
        return try {
            requireUserId()
            val counterRef = db.collection("app_meta").document("user_counter")
            db.runTransaction { tx ->
                val snap = tx.get(counterRef)
                if (!snap.exists()) {
                    tx.set(
                        counterRef,
                        mapOf(
                            "nextId" to 1001L,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                    1000L
                } else {
                    val current = snap.getLong("nextId") ?: 1001L
                    tx.update(
                        counterRef,
                        mapOf(
                            "nextId" to current + 1L,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                    current
                }
            }.await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "app_meta/user_counter")
            1000L
        }
    }

    suspend fun getUserProfile(targetUserId: String): UserDoc? {
        if (targetUserId.isBlank()) return null
        return try {
            requireUserId()
            val snap = db.collection("users").document(targetUserId).get().await()
            if (snap.exists()) {
                snap.toObject(UserDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "users/$targetUserId")
            null
        }
    }

    suspend fun ensureUserProfile(
        displayName: String,
        countryCode: String,
        countryName: String,
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = displayName.trim().ifBlank { "Star Player" }.take(40)
                val safeCode = countryCode.trim().uppercase().take(2).ifBlank { "BD" }
                val safeCountry = countryName.trim().ifBlank { "Bangladesh" }.take(60)
                val seqId = allocateNextUserId()
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "numericId" to seqId,
                        "displayName" to safeName,
                        "announcement" to "",
                        "avatarUri" to "",
                        "bgImageUri" to "",
                        "countryCode" to safeCode,
                        "countryName" to safeCountry,
                        "level" to 1L,
                        "coins" to 285_600L,
                        "diamonds" to 0L,
                        "pendingWeeklyCents" to 0L,
                        "salaryAccountCents" to 0L,
                        "lastSalarySettlementMs" to System.currentTimeMillis(),
                        "totalGiftCoinsSent" to 0L,
                        "equippedFrame" to "GOLDEN_CROWN",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else if ((snap.getLong("numericId") ?: 0L) < 1000L) {
                val seqId = allocateNextUserId()
                docRef.update(
                    mapOf(
                        "numericId" to seqId,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        displayName: String? = null,
        numericId: Long? = null,
        announcement: String? = null,
        avatarUri: String? = null,
        bgImageUri: String? = null,
        countryCode: String? = null,
        countryName: String? = null,
        coins: Long? = null,
        diamonds: Long? = null,
        pendingWeeklyCents: Long? = null,
        salaryAccountCents: Long? = null,
        lastSalarySettlementMs: Long? = null,
        totalGiftCoinsSent: Long? = null,
        level: Long? = null,
        equippedFrame: String? = null,
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            displayName?.let { updates["displayName"] = it.trim().ifBlank { "Star Player" }.take(40) }
            numericId?.let { if (it >= 1000L) updates["numericId"] = it }
            announcement?.let { updates["announcement"] = it.trim().take(200) }
            avatarUri?.let { updates["avatarUri"] = it.trim().take(500) }
            bgImageUri?.let { updates["bgImageUri"] = it.trim().take(500) }
            countryCode?.let { updates["countryCode"] = it.trim().uppercase().take(2) }
            countryName?.let { updates["countryName"] = it.trim().take(60) }
            coins?.let { updates["coins"] = it.coerceAtLeast(0L) }
            diamonds?.let { updates["diamonds"] = it.coerceAtLeast(0L) }
            pendingWeeklyCents?.let { updates["pendingWeeklyCents"] = it.coerceAtLeast(0L) }
            salaryAccountCents?.let { updates["salaryAccountCents"] = it.coerceAtLeast(0L) }
            lastSalarySettlementMs?.let { updates["lastSalarySettlementMs"] = it.coerceAtLeast(0L) }
            totalGiftCoinsSent?.let { updates["totalGiftCoinsSent"] = it.coerceAtLeast(0L) }
            level?.let { updates["level"] = it.coerceIn(1L, 500L) }
            equippedFrame?.let { updates["equippedFrame"] = it.take(40) }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Real-time stream of ALL real user-opened active boards worldwide.
     * Matches `allow list: if isSignedIn() && existing().active == true;`
     */
    fun observeActiveBoards(countryFilter: String? = null): Flow<List<BoardDoc>> = flow {
        val uid = requireUserId()
        val baseQuery = db.collection("boards").whereEqualTo("active", true)
        val query = if (!countryFilter.isNullOrBlank()) {
            baseQuery.whereEqualTo("countryCode", countryFilter.uppercase())
        } else {
            baseQuery
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(BoardDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, "boards")
                    }
                    throw error
                }
        )
    }

    suspend fun createBoard(
        title: String,
        category: String,
        hostName: String,
        hostLevel: Long,
        hostColorHex: String,
        countryCode: String,
        countryName: String,
    ): Result<String> {
        var docPath = "boards"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().ifBlank { "$hostName Board" }.take(60)
            require(cleanTitle.length >= 2) { "Board title must be at least 2 characters." }
            val allowedCategories = setOf("Party", "PK", "CP", "Music", "Chill", "Official")
            val safeCategory = if (category in allowedCategories) category else "Party"
            val safeCountryCode = countryCode.trim().uppercase().take(2).ifBlank { "BD" }
            val safeCountryName = countryName.trim().ifBlank { "Bangladesh" }.take(60)
            val safeHostName = hostName.trim().ifBlank { "Host" }.take(40)
            val initials = safeHostName.take(2).uppercase().ifBlank { "ST" }
            val roomCode = Random.nextInt(100_000, 999_999).toString()
            val docRef = db.collection("boards").document()
            docPath = docRef.path

            val payload = mapOf(
                "hostUid" to uid,
                "hostName" to safeHostName,
                "hostInitials" to initials,
                "hostLevel" to hostLevel.coerceIn(1L, 500L),
                "hostColorHex" to hostColorHex,
                "roomCode" to roomCode,
                "title" to cleanTitle,
                "category" to safeCategory,
                "countryCode" to safeCountryCode,
                "countryName" to safeCountryName,
                "active" to true,
                "pkActive" to (safeCategory == "PK"),
                "viewerCount" to 1L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateBoardPk(boardId: String, pkActive: Boolean): Result<Unit> {
        val docPath = "boards/$boardId"
        return try {
            requireUserId()
            db.collection("boards").document(boardId).update(
                mapOf("pkActive" to pkActive, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateBoardSettings(
        boardId: String,
        title: String? = null,
        announcement: String? = null,
        coverImageUri: String? = null,
        isLocked: Boolean? = null,
        lockPin: String? = null,
        allMicMuted: Boolean? = null,
        adminUids: List<String>? = null,
        kickedUids: List<String>? = null,
    ): Result<Unit> {
        val docPath = "boards/$boardId"
        return try {
            requireUserId()
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            title?.let { clean ->
                val trimmed = clean.trim().take(60)
                if (trimmed.length >= 2) updates["title"] = trimmed
            }
            announcement?.let { updates["announcement"] = it.trim().take(240) }
            coverImageUri?.let { updates["coverImageUri"] = it.trim().take(500) }
            isLocked?.let { updates["isLocked"] = it }
            lockPin?.let { updates["lockPin"] = it.trim().take(12) }
            allMicMuted?.let { updates["allMicMuted"] = it }
            adminUids?.let { updates["adminUids"] = it.distinct().take(50) }
            kickedUids?.let { updates["kickedUids"] = it.distinct().take(200) }
            db.collection("boards").document(boardId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adjustBoardViewers(boardId: String, delta: Long): Result<Unit> {
        val docPath = "boards/$boardId"
        return try {
            requireUserId()
            val docRef = db.collection("boards").document(boardId)
            val snap = docRef.get().await()
            if (!snap.exists()) return Result.success(Unit)
            val current = snap.getLong("viewerCount") ?: 1L
            val next = (current + delta).coerceIn(0L, 100_000L)
            docRef.update(
                mapOf("viewerCount" to next, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun closeBoard(boardId: String): Result<Unit> {
        val docPath = "boards/$boardId"
        return try {
            requireUserId()
            db.collection("boards").document(boardId).update(
                mapOf("active" to false, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeBoardMessages(boardId: String): Flow<List<BoardMessageDoc>> = flow {
        val uid = requireUserId()
        val path = "boards/$boardId/messages"
        emitAll(
            db.collection("boards").document(boardId).collection("messages")
                .whereEqualTo("boardActive", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(BoardMessageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun sendBoardMessage(
        boardId: String,
        senderName: String,
        senderLevel: Long,
        countryCode: String,
        text: String,
        kind: String = "CHAT",
    ): Result<Unit> {
        val path = "boards/$boardId/messages"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(300)
            if (cleanText.isEmpty()) return Result.success(Unit)
            val safeKind = if (kind in setOf("CHAT", "SYSTEM", "GIFT_WIN")) kind else "CHAT"
            val docRef = db.collection("boards").document(boardId).collection("messages").document()
            docRef.set(
                mapOf(
                    "boardId" to boardId,
                    "boardActive" to true,
                    "senderUid" to uid,
                    "senderName" to senderName.trim().ifBlank { "Player" }.take(40),
                    "senderInitials" to senderName.trim().take(2).uppercase().ifBlank { "ST" },
                    "senderLevel" to senderLevel.coerceIn(1L, 500L),
                    "countryCode" to countryCode.trim().uppercase().take(2).ifBlank { "BD" },
                    "text" to cleanText,
                    "kind" to safeKind,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    /**
     * Real-time stream of recent global Rocket Launches across ALL live boards.
     */
    fun observeRecentRocketLaunches(): Flow<List<RocketLaunchDoc>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rocketLaunches")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(RocketLaunchDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                        .take(10)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, "rocketLaunches")
                    }
                    throw error
                }
        )
    }

    suspend fun publishRocketLaunch(
        boardId: String,
        boardTitle: String,
        hostName: String,
        launcherName: String,
        rocketLevel: Int,
        targetCoins: Long,
        xpReward: Long,
    ): Result<String> {
        var docPath = "rocketLaunches"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("rocketLaunches").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "boardId" to boardId,
                    "boardTitle" to boardTitle.trim().ifBlank { "Live Board" }.take(60),
                    "hostName" to hostName.trim().ifBlank { "Host" }.take(40),
                    "launcherUid" to uid,
                    "launcherName" to launcherName.trim().ifBlank { "Player" }.take(40),
                    "rocketLevel" to rocketLevel.coerceIn(1, 5).toLong(),
                    "targetCoins" to targetCoins.coerceIn(2_000_000L, 10_000_000L),
                    "xpReward" to xpReward.coerceIn(4_000_000L, 64_000_000L),
                    "catcherUids" to emptyList<String>(),
                    "catcherNames" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Atomically claims one of the 3 XP catcher slots (rank 1, 2, or 3) for a rocket launch.
     * Returns the assigned rank (1..3) on success, or null if full or already claimed.
     */
    suspend fun claimRocketXpSlot(launchId: String, catcherName: String): Result<Int?> {
        val docPath = "rocketLaunches/$launchId"
        return try {
            val uid = requireUserId()
            val cleanName = catcherName.trim().ifBlank { "Player" }.take(40)
            val docRef = db.collection("rocketLaunches").document(launchId)
            val rank = db.runTransaction { tx ->
                val snap = tx.get(docRef)
                if (!snap.exists()) return@runTransaction null
                @Suppress("UNCHECKED_CAST")
                val uids = (snap.get("catcherUids") as? List<String>)?.toMutableList() ?: mutableListOf()
                @Suppress("UNCHECKED_CAST")
                val names = (snap.get("catcherNames") as? List<String>)?.toMutableList() ?: mutableListOf()
                if (uid in uids || uids.size >= 3) return@runTransaction null
                uids.add(uid)
                names.add(cleanName)
                tx.update(
                    docRef,
                    mapOf(
                        "catcherUids" to uids,
                        "catcherNames" to names,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                uids.size // 1, 2, or 3
            }.await()
            Result.success(rank)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
