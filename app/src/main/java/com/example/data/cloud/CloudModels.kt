package com.example.data.cloud

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val displayName: String = "",
    val age: Long = 18L,
    val headline: String = "",
    val bio: String = "",
    val genderIdentity: String = "",
    val sexualOrientation: String = "",
    val zipCode: String = "",
    val height: String = "",
    val bodyType: String = "",
    val eyeColor: String = "",
    val race: String = "",
    val interests: List<String> = emptyList(),
    val vipActive: Boolean = false,
    val vipTier: String = "NONE",
    val onlyVisibleToVip: Boolean = false,
    val termsAccepted: Boolean = false,
    val termsVersion: String = "1.0",
    val analyticsOptIn: Boolean = false,
    val crashDiagnosticsOptIn: Boolean = true,
    val locationOptIn: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudLiveDirectoryStream(
    @DocumentId val id: String = "",
    val hostUid: String = "",
    val hostName: String = "",
    val title: String = "",
    val category: String = "",
    val privateStream: Boolean = false,
    val allowedViewerIds: List<String> = emptyList(),
    val liveActive: Boolean = true,
    val viewerCount: Long = 1L,
    val peakViewers: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudPrivateMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val profileId: String = "",
    val fromUser: Boolean = true,
    val content: String = "",
    val imageUri: String? = null,
    val readFlag: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudHeartInteraction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val profileId: String = "",
    val interactionStatus: String = "LIKED",
    val reportReason: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudWallet(
    @DocumentId val id: String = "",
    val userId: String = "",
    val coinBalance: Long = 0L,
    val lifetimeCoinsPurchased: Long = 0L,
    val lifetimeCoinsSpent: Long = 0L,
    val pendingCreatorCents: Long = 0L,
    val lifetimeCreatorCents: Long = 0L,
    val totalPaidOutCents: Long = 0L,
    val giftEarningsCents: Long = 0L,
    val subscriptionEarningsCents: Long = 0L,
    val privateShowEarningsCents: Long = 0L,
    val referralInvitesCount: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudWalletTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val txType: String = "COIN_PURCHASE",
    val title: String = "",
    val counterpartyName: String = "",
    val targetId: String = "",
    val coinDelta: Long = 0L,
    val grossCents: Long = 0L,
    val creatorShareCents: Long = 0L,
    val platformShareCents: Long = 0L,
    val txStatus: String = "COMPLETED",
    val giftId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudCreatorSubscription(
    @DocumentId val id: String = "",
    val userId: String = "",
    val creatorId: String = "",
    val creatorName: String = "",
    val creatorHandle: String = "",
    val monthlyPriceCents: Long = 999L,
    val subActive: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudPayoutRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val amountCents: Long = 5000L,
    val destinationLabel: String = "",
    val payoutStatus: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudCreatorSettings(
    @DocumentId val id: String = "",
    val userId: String = "",
    val monthlySubPriceCents: Long = 999L,
    val privateShowRateCoins: Long = 500L,
    val privateShowsEnabled: Boolean = true,
    val subscriberOnlyLivesEnabled: Boolean = true,
    val referralCode: String = "",
    val payoutMethodLabel: String = "Bank Transfer (masked)",
    @ServerTimestamp val updatedAt: Timestamp? = null
)
