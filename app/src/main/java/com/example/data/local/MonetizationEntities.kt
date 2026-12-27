package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_wallet")
data class UserWalletEntity(
    @PrimaryKey val id: Int = 1,
    val coinBalance: Int = 0,
    val lifetimeCoinsPurchased: Int = 0,
    val lifetimeCoinsSpent: Int = 0,
    val pendingCreatorCents: Long = 0L,   // Earned but eligible for payout once >= 5000 ($50.00)
    val lifetimeCreatorCents: Long = 0L,  // All-time gross creator net share in cents
    val totalPaidOutCents: Long = 0L,
    val giftEarningsCents: Long = 0L,
    val subscriptionEarningsCents: Long = 0L,
    val privateShowEarningsCents: Long = 0L,
    val referralInvitesCount: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallet_transactions")
data class WalletTransactionEntity(
    @PrimaryKey val id: String,
    val type: String, // "COIN_PURCHASE", "GIFT_SENT", "GIFT_RECEIVED", "SUB_PURCHASE", "SUB_EARNED", "PRIVATE_SHOW_SENT", "PRIVATE_SHOW_EARNED", "PAYOUT_REQUEST", "PAYOUT_COMPLETED", "REFUND"
    val title: String,
    val counterpartyName: String = "",
    val targetId: String = "", // streamId / postId / photoId / creatorId
    val coinDelta: Int = 0,
    val grossCents: Long = 0L,
    val creatorShareCents: Long = 0L,
    val platformShareCents: Long = 0L,
    val status: String = "COMPLETED", // "COMPLETED", "PENDING", "REVERSED"
    val giftId: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "creator_subscriptions")
data class CreatorSubscriptionEntity(
    @PrimaryKey val creatorId: String,
    val creatorName: String,
    val creatorHandle: String,
    val monthlyPriceCents: Long,
    val active: Boolean = true,
    val startedAt: Long = System.currentTimeMillis(),
    val nextRenewalAt: Long = System.currentTimeMillis() + 30L * 24L * 60L * 60L * 1000L
)

@Entity(tableName = "payout_requests")
data class PayoutRequestEntity(
    @PrimaryKey val id: String,
    val amountCents: Long,
    val destinationLabel: String, // Masked label e.g. "Bank •••• 4821" (never raw account/card numbers)
    val status: String = "PENDING", // "PENDING", "PROCESSING", "COMPLETED", "REJECTED"
    val requestedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)

@Entity(tableName = "creator_monetization_settings")
data class CreatorSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val monthlySubPriceCents: Long = 999L, // $4.99 - $49.99
    val privateShowRateCoins: Int = 500,   // Default coins per private 1-on-1 show
    val privateShowsEnabled: Boolean = true,
    val subscriberOnlyLivesEnabled: Boolean = true,
    val referralCode: String = "",
    val payoutMethodLabel: String = "Bank Transfer (masked)"
)
