package com.example.data.model

import androidx.compose.ui.graphics.Color

/**
 * Core integer-cent revenue sharing engine (zero floating-point rounding drift).
 * Base accounting peg: 1 coin = $0.01 USD (1 cent) gross creator valuation.
 */
object RevenueShareCalculator {
    const val GIFT_CREATOR_PCT = 70
    const val GIFT_PLATFORM_PCT = 30
    const val SUBSCRIPTION_CREATOR_PCT = 80
    const val SUBSCRIPTION_PLATFORM_PCT = 20
    const val PRIVATE_SHOW_CREATOR_PCT = 70
    const val PRIVATE_SHOW_PLATFORM_PCT = 30
    const val MIN_PAYOUT_CENTS = 5_000L // $50.00 USD minimum withdrawal threshold

    const val MIN_SUB_PRICE_CENTS = 499L  // $4.99 / mo
    const val MAX_SUB_PRICE_CENTS = 4_999L // $49.99 / mo

    data class SplitResult(
        val grossCents: Long,
        val creatorCents: Long,
        val platformCents: Long,
        val creatorPct: Int,
        val platformPct: Int
    )

    fun splitGift(coinAmount: Int): SplitResult {
        val gross = coinAmount.toLong().coerceAtLeast(0L)
        val creator = (gross * GIFT_CREATOR_PCT) / 100L
        return SplitResult(gross, creator, gross - creator, GIFT_CREATOR_PCT, GIFT_PLATFORM_PCT)
    }

    fun splitSubscription(priceCents: Long): SplitResult {
        val gross = priceCents.coerceAtLeast(0L)
        val creator = (gross * SUBSCRIPTION_CREATOR_PCT) / 100L
        return SplitResult(gross, creator, gross - creator, SUBSCRIPTION_CREATOR_PCT, SUBSCRIPTION_PLATFORM_PCT)
    }

    fun splitPrivateShow(coinAmount: Int): SplitResult {
        val gross = coinAmount.toLong().coerceAtLeast(0L)
        val creator = (gross * PRIVATE_SHOW_CREATOR_PCT) / 100L
        return SplitResult(gross, creator, gross - creator, PRIVATE_SHOW_CREATOR_PCT, PRIVATE_SHOW_PLATFORM_PCT)
    }

    fun formatUsd(cents: Long): String {
        val abs = kotlin.math.abs(cents)
        val sign = if (cents < 0) "-" else ""
        return "$sign$${abs / 100}.${(abs % 100).toString().padStart(2, '0')}"
    }
}

enum class GiftAnimationStyle {
    FLOAT_GLOW,
    PULSE_BURST,
    HEART_SHOWER,
    NEON_SPLASH,
    SPIN_GLOW,
    SOUND_WAVE,
    FIREWORKS,
    SPEED_STREAK,
    DIAMOND_RAIN,
    ROYAL_HALO,
    WARP_LAUNCH,
    SUPERNOVA
}

data class VirtualGift(
    val id: String,
    val name: String,
    val emoji: String,
    val coinPrice: Int,
    val animationStyle: GiftAnimationStyle,
    val accentColorHex: Long,
    val vipRecommended: Boolean = false,
    val vipOnly: Boolean = false,
    val tagline: String = ""
) {
    val accentColor: Color get() = Color(accentColorHex)
    val creatorShareCoins: Int get() = ((coinPrice.toLong() * RevenueShareCalculator.GIFT_CREATOR_PCT) / 100L).toInt()
}

data class CoinPack(
    val id: String,
    val label: String,
    val baseCoins: Int,
    val bonusCoins: Int,
    val priceCents: Long,
    val badge: String? = null
) {
    val totalCoins: Int get() = baseCoins + bonusCoins
    val priceLabel: String get() = RevenueShareCalculator.formatUsd(priceCents)
}

data class CreatorOffer(
    val creatorId: String,
    val displayName: String,
    val handle: String,
    val monthlyPriceCents: Long,
    val privateShowCoins: Int,
    val perks: String,
    val monthlySubscribers: Int
)

object MonetizationCatalog {
    val giftCatalog: List<VirtualGift> = listOf(
        VirtualGift("rose", "Neon Rose", "🌹", 10, GiftAnimationStyle.FLOAT_GLOW, 0xFFFF4D8D, tagline = "Classic spark"),
        VirtualGift("spark", "Volt Spark", "⚡", 25, GiftAnimationStyle.PULSE_BURST, 0xFF00F0FF, tagline = "Quick hype"),
        VirtualGift("heart", "Cyber Heart", "💜", 50, GiftAnimationStyle.HEART_SHOWER, 0xFFD946EF, tagline = "Heart shower"),
        VirtualGift("cocktail", "Synth Drink", "🍸", 100, GiftAnimationStyle.NEON_SPLASH, 0xFF22D3EE, tagline = "Buy a round"),
        VirtualGift("vinyl", "Night Vinyl", "💿", 200, GiftAnimationStyle.SPIN_GLOW, 0xFFA78BFA, tagline = "Set the vibe"),
        VirtualGift("mic", "Gold Mic", "🎤", 350, GiftAnimationStyle.SOUND_WAVE, 0xFFFFC857, tagline = "Encore energy"),
        VirtualGift("fireworks", "Neon Burst", "🎆", 500, GiftAnimationStyle.FIREWORKS, 0xFFFF2E93, tagline = "Full screen pop"),
        VirtualGift("drift", "Cyber Drift", "🏎️", 1000, GiftAnimationStyle.SPEED_STREAK, 0xFF00F0FF, vipRecommended = true, tagline = "High roller"),
        VirtualGift("diamond", "Holo Gem", "💎", 1500, GiftAnimationStyle.DIAMOND_RAIN, 0xFF67E8F9, vipRecommended = true, tagline = "Ice cold"),
        VirtualGift("crown", "Apex Crown", "👑", 2500, GiftAnimationStyle.ROYAL_HALO, 0xFFFFC857, vipRecommended = true, tagline = "Top supporter"),
        VirtualGift("rocket", "Star Rocket", "🚀", 5000, GiftAnimationStyle.WARP_LAUNCH, 0xFFFF6B35, vipOnly = true, tagline = "VIP warp blast"),
        VirtualGift("supernova", "Supernova", "🌌", 10000, GiftAnimationStyle.SUPERNOVA, 0xFFE879F9, vipOnly = true, tagline = "VIP legendary")
    )

    val coinPacks: List<CoinPack> = listOf(
        CoinPack("coins_100", "Starter", 100, 0, 99L),
        CoinPack("coins_550", "Neon", 500, 50, 499L, badge = "+10%"),
        CoinPack("coins_1200", "Cyber", 1000, 200, 999L, badge = "POPULAR"),
        CoinPack("coins_3200", "Studio", 2500, 700, 2499L, badge = "+28%"),
        CoinPack("coins_6800", "Vault", 5000, 1800, 4999L, badge = "BEST VALUE"),
        CoinPack("coins_15000", "Legend", 10000, 5000, 9999L, badge = "+50%")
    )

    val creatorOffersById: Map<String, CreatorOffer> = listOf(
        CreatorOffer("demo_maya", "Maya", "@maya_clay", 999L, 500, "Exclusive studio drops, private live Q&As & unlocked gallery sets", 148),
        CreatorOffer("demo_devon", "Devon", "@devon35mm", 1299L, 650, "After-hours neon shoots, behind-the-scenes VODs & private chats", 96),
        CreatorOffer("demo_sam", "Sam", "@sam_flora", 799L, 400, "Cozy late-night private hangs, early photo vault drops & polls", 74),
        CreatorOffer("demo_priya", "Priya", "@priya_synth", 1499L, 750, "VIP live synth sessions, private 1-on-1 request shows & stems", 112),
        CreatorOffer("demo_elena", "Elena", "@elena_moss", 1999L, 900, "Full unlocked glasshouse archive, priority DMs & private streams", 63),
        CreatorOffer("demo_mateo", "Mateo", "@mateo_music", 699L, 350, "Unreleased tracks, private acoustic streams & subscriber badges", 51)
    ).associateBy { it.creatorId }

    fun offerForCreator(creatorId: String, name: String = "Creator", handle: String = "@creator"): CreatorOffer {
        return creatorOffersById[creatorId] ?: CreatorOffer(
            creatorId = creatorId,
            displayName = name,
            handle = handle,
            monthlyPriceCents = 999L,
            privateShowCoins = 500,
            perks = "Unlocked subscriber media, exclusive posts & private lives",
            monthlySubscribers = 0
        )
    }

    fun giftById(id: String): VirtualGift = giftCatalog.find { it.id == id } ?: giftCatalog.first()
}
