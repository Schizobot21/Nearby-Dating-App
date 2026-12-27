package com.example.data.cloud

import android.content.Context
import com.example.R
import com.example.data.local.AppSessionEntity
import com.example.data.local.CreatorSettingsEntity
import com.example.data.local.CreatorSubscriptionEntity
import com.example.data.local.PayoutRequestEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.UserWalletEntity
import com.example.data.local.WalletTransactionEntity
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
import java.util.UUID

class CloudRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before syncing to cloud.")

    fun currentUidOrNull(): String? = auth.currentUser?.uid

    fun observeUserProfile(userId: String): Flow<CloudUserProfile?> = flow {
        require(userId.isNotBlank()) { "userId required" }
        val docRef = db.collection("users").document(userId)
        emitAll(
            docRef.snapshots()
                .map { snap ->
                    snap.toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun syncUserProfile(
        profile: UserProfileEntity,
        session: AppSessionEntity,
        username: String,
        locationOptIn: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("users").document(uid)
        return try {
            val safeUsername = username.ifBlank { "nearby_member" }.take(40).let {
                if (it.length < 2) "${it}_u" else it
            }
            val safeDisplay = profile.displayName.ifBlank { safeUsername }.take(60)
            val safeAge = profile.age.coerceIn(18, 99).toLong()
            val safeTier = session.membershipTier.takeIf { it in listOf("NONE", "MONTHLY", "ANNUAL") } ?: "NONE"
            val vipActive = safeTier != "NONE"
            val safeTermsVersion = session.termsVersion.ifBlank { "1.0" }.take(20)
            val interests = profile.interestList().take(30)

            val existing = docRef.get().await()
            if (existing.exists()) {
                val updates = mapOf(
                    "username" to safeUsername,
                    "displayName" to safeDisplay,
                    "age" to safeAge,
                    "headline" to profile.headline.take(140),
                    "bio" to profile.bio.take(600),
                    "genderIdentity" to profile.genderIdentity.take(40),
                    "sexualOrientation" to profile.sexualOrientation.take(40),
                    "zipCode" to profile.zipCode.take(20),
                    "height" to profile.height.take(20),
                    "bodyType" to profile.bodyType.take(40),
                    "eyeColor" to profile.eyeColor.take(30),
                    "race" to profile.race.take(60),
                    "interests" to interests,
                    "vipActive" to vipActive,
                    "vipTier" to safeTier,
                    "onlyVisibleToVip" to (vipActive && session.onlyVisibleToPaidMembers),
                    "termsAccepted" to session.termsAccepted,
                    "termsVersion" to safeTermsVersion,
                    "analyticsOptIn" to session.analyticsOptIn,
                    "crashDiagnosticsOptIn" to session.crashDiagnosticsOptIn,
                    "locationOptIn" to locationOptIn,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "username" to safeUsername,
                    "displayName" to safeDisplay,
                    "age" to safeAge,
                    "headline" to profile.headline.take(140),
                    "bio" to profile.bio.take(600),
                    "genderIdentity" to profile.genderIdentity.take(40),
                    "sexualOrientation" to profile.sexualOrientation.take(40),
                    "zipCode" to profile.zipCode.take(20),
                    "height" to profile.height.take(20),
                    "bodyType" to profile.bodyType.take(40),
                    "eyeColor" to profile.eyeColor.take(30),
                    "race" to profile.race.take(60),
                    "interests" to interests,
                    "vipActive" to vipActive,
                    "vipTier" to safeTier,
                    "onlyVisibleToVip" to (vipActive && session.onlyVisibleToPaidMembers),
                    "termsAccepted" to session.termsAccepted,
                    "termsVersion" to safeTermsVersion,
                    "analyticsOptIn" to session.analyticsOptIn,
                    "crashDiagnosticsOptIn" to session.crashDiagnosticsOptIn,
                    "locationOptIn" to locationOptIn,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun recordConsent(
        termsVersion: String,
        privacyVersion: String,
        acceptedAdult: Boolean,
        analyticsOptIn: Boolean,
        crashDiagnosticsOptIn: Boolean
    ): Result<Unit> {
        var docPath = "users/unauthenticated/consents"
        return try {
            val uid = requireUserId()
            val consentId = "consent_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val docRef = db.collection("users").document(uid).collection("consents").document(consentId)
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "termsVersion" to termsVersion.take(20),
                "privacyVersion" to privacyVersion.take(20),
                "acceptedAdult" to acceptedAdult,
                "acceptedTerms" to true,
                "analyticsOptIn" to analyticsOptIn,
                "crashDiagnosticsOptIn" to crashDiagnosticsOptIn,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun savePrivateMessage(
        profileId: String,
        fromUser: Boolean,
        content: String,
        imageUri: String?,
        readFlag: Boolean
    ): Result<Unit> {
        var docPath = "users/unauthenticated/messages"
        return try {
            val uid = requireUserId()
            val msgId = "msg_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val docRef = db.collection("users").document(uid).collection("messages").document(msgId)
            docPath = docRef.path
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("profileId", profileId.take(100))
                put("fromUser", fromUser)
                put("content", content.take(1500))
                if (!imageUri.isNullOrBlank()) put("imageUri", imageUri.take(500))
                put("readFlag", readFlag)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveHeartInteraction(
        profileId: String,
        status: String,
        reportReason: String? = null
    ): Result<Unit> {
        val safeProfileId = profileId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
        var docPath = "users/unauthenticated/interactions/$safeProfileId"
        return try {
            val uid = requireUserId()
            val safeStatus = status.takeIf { it in listOf("LIKED", "PASSED", "MATCHED", "BLOCKED", "REPORTED") } ?: "LIKED"
            val docRef = db.collection("users").document(uid).collection("interactions").document(safeProfileId)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                val updates = buildMap<String, Any> {
                    put("interactionStatus", safeStatus)
                    if (!reportReason.isNullOrBlank()) put("reportReason", reportReason.take(240))
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(updates).await()
            } else {
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("profileId", safeProfileId)
                    put("interactionStatus", safeStatus)
                    if (!reportReason.isNullOrBlank()) put("reportReason", reportReason.take(240))
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertDirectoryStream(
        streamId: String,
        hostName: String,
        title: String,
        category: String,
        isPrivate: Boolean,
        allowedViewerIds: List<String>,
        isLive: Boolean,
        viewerCount: Int,
        peakViewers: Int
    ): Result<Unit> {
        val safeId = streamId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
        val docRef = db.collection("live_directory").document(safeId)
        return try {
            val uid = requireUserId()
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "title" to title.ifBlank { "Live Stream" }.take(80),
                        "category" to category.ifBlank { "Chill Chat" }.take(30),
                        "privateStream" to isPrivate,
                        "allowedViewerIds" to allowedViewerIds.take(50),
                        "liveActive" to isLive,
                        "viewerCount" to viewerCount.coerceIn(0, 100000).toLong(),
                        "peakViewers" to peakViewers.coerceIn(0, 100000).toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "hostUid" to uid,
                        "hostName" to hostName.ifBlank { "Host" }.take(60),
                        "title" to title.ifBlank { "Live Stream" }.take(80),
                        "category" to category.ifBlank { "Chill Chat" }.take(30),
                        "privateStream" to isPrivate,
                        "allowedViewerIds" to allowedViewerIds.take(50),
                        "liveActive" to isLive,
                        "viewerCount" to viewerCount.coerceIn(0, 100000).toLong(),
                        "peakViewers" to peakViewers.coerceIn(0, 100000).toLong(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun submitSafetyReport(targetProfileId: String, reason: String): Result<Unit> {
        var docPath = "safety_reports"
        return try {
            val uid = requireUserId()
            val reportId = "rep_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val docRef = db.collection("safety_reports").document(reportId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "reporterUid" to uid,
                    "targetProfileId" to targetProfileId.take(100),
                    "reason" to reason.ifBlank { "Safety concern" }.take(300),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observePublicLiveStreams(): Flow<List<CloudLiveDirectoryStream>> = flow {
        requireUserId()
        emitAll(
            db.collection("live_directory")
                .whereEqualTo("privateStream", false)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudLiveDirectoryStream::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, "live_directory")
                    }
                    throw error
                }
        )
    }

    // ---- Monetization Cloud Sync (Best-Effort Owner-Only Subcollections) ----
    suspend fun syncWallet(wallet: UserWalletEntity): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        val docRef = db.collection("users").document(uid).collection("wallet").document("primary")
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "coinBalance" to wallet.coinBalance.toLong().coerceAtLeast(0L),
                    "lifetimeCoinsPurchased" to wallet.lifetimeCoinsPurchased.toLong().coerceAtLeast(0L),
                    "lifetimeCoinsSpent" to wallet.lifetimeCoinsSpent.toLong().coerceAtLeast(0L),
                    "pendingCreatorCents" to wallet.pendingCreatorCents.coerceAtLeast(0L),
                    "lifetimeCreatorCents" to wallet.lifetimeCreatorCents.coerceAtLeast(0L),
                    "totalPaidOutCents" to wallet.totalPaidOutCents.coerceAtLeast(0L),
                    "giftEarningsCents" to wallet.giftEarningsCents.coerceAtLeast(0L),
                    "subscriptionEarningsCents" to wallet.subscriptionEarningsCents.coerceAtLeast(0L),
                    "privateShowEarningsCents" to wallet.privateShowEarningsCents.coerceAtLeast(0L),
                    "referralInvitesCount" to wallet.referralInvitesCount.toLong().coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun recordWalletTransaction(tx: WalletTransactionEntity): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        val safeId = tx.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
        val docRef = db.collection("users").document(uid).collection("transactions").document(safeId)
        return try {
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("txType", tx.type.take(40))
                put("title", tx.title.ifBlank { "Transaction" }.take(120))
                put("counterpartyName", tx.counterpartyName.take(80))
                put("targetId", tx.targetId.take(120))
                put("coinDelta", tx.coinDelta.toLong())
                put("grossCents", tx.grossCents.coerceAtLeast(0L))
                put("creatorShareCents", tx.creatorShareCents.coerceAtLeast(0L))
                put("platformShareCents", tx.platformShareCents.coerceAtLeast(0L))
                put("txStatus", tx.status.takeIf { it in listOf("COMPLETED", "PENDING", "REVERSED") } ?: "COMPLETED")
                if (!tx.giftId.isNullOrBlank()) put("giftId", tx.giftId.take(40))
                put("createdAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun syncSubscription(sub: CreatorSubscriptionEntity): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        val safeId = sub.creatorId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
        val docRef = db.collection("users").document(uid).collection("subscriptions").document(safeId)
        return try {
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "subActive" to sub.active,
                        "monthlyPriceCents" to sub.monthlyPriceCents.coerceIn(499L, 4999L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "creatorId" to safeId,
                        "creatorName" to sub.creatorName.ifBlank { "Creator" }.take(60),
                        "creatorHandle" to sub.creatorHandle.ifBlank { "@creator" }.take(40),
                        "monthlyPriceCents" to sub.monthlyPriceCents.coerceIn(499L, 4999L),
                        "subActive" to sub.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun removeSubscription(creatorId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        val safeId = creatorId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
        val docRef = db.collection("users").document(uid).collection("subscriptions").document(safeId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun recordPayoutRequest(req: PayoutRequestEntity): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        val safeId = req.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
        val docRef = db.collection("users").document(uid).collection("payouts").document(safeId)
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "amountCents" to req.amountCents.coerceAtLeast(5000L),
                    "destinationLabel" to req.destinationLabel.ifBlank { "Bank Transfer (masked)" }.take(80),
                    "payoutStatus" to (req.status.takeIf { it in listOf("PENDING", "PROCESSING", "COMPLETED", "REJECTED") } ?: "PENDING"),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun syncCreatorSettings(settings: CreatorSettingsEntity): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        val docRef = db.collection("users").document(uid).collection("creator_settings").document("primary")
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "monthlySubPriceCents" to settings.monthlySubPriceCents.coerceIn(499L, 4999L),
                    "privateShowRateCoins" to settings.privateShowRateCoins.toLong().coerceIn(50L, 50000L),
                    "privateShowsEnabled" to settings.privateShowsEnabled,
                    "subscriberOnlyLivesEnabled" to settings.subscriberOnlyLivesEnabled,
                    "referralCode" to settings.referralCode.take(40),
                    "payoutMethodLabel" to settings.payoutMethodLabel.take(80),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteAllUserCloudData(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        return try {
            val userRef = db.collection("users").document(uid)
            // Delete subcollections owned by the user before deleting root doc
            listOf("messages", "interactions", "consents", "wallet", "transactions", "subscriptions", "payouts", "creator_settings").forEach { sub ->
                val docs = userRef.collection(sub).get().await()
                docs.documents.forEach { it.reference.delete().await() }
            }
            val streams = db.collection("live_directory").whereEqualTo("hostUid", uid).get().await()
            streams.documents.forEach { it.reference.delete().await() }
            userRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid")
            Result.failure(e)
        }
    }
}
