package com.example.game.monetization

import androidx.compose.ui.graphics.Color
import com.example.game.model.KitColors

/**
 * Commercial monetization configuration using ONLY Google AdMob OFFICIAL TEST IDs.
 * Live production ads and Google Play Billing remain disabled until the owner
 * creates verified AdMob & Google Play Console accounts and completes review.
 */
object AdConfig {
    const val IS_TEST_MODE: Boolean = true

    // Official Google AdMob Sample / Test IDs (Safe for development & emulator testing)
    const val TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"
    const val TEST_BANNER_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
    const val TEST_INTERSTITIAL_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    const val TEST_REWARDED_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

    // Non-intrusive frequency cap: never interrupt live matches!
    const val INTERSTITIAL_COOLDOWN_MS = 180_000L // max 1 per 3 minutes after completed matches
    const val REWARDED_COIN_BONUS = 180
    const val REWARDED_TP_BONUS = 2
}

enum class CosmeticType { BALL, KIT }

data class CosmeticItem(
    val id: String,
    val name: String,
    val description: String,
    val type: CosmeticType,
    val priceCoins: Int,
    val ballBaseColor: Color = Color.White,
    val ballAccentColor: Color = Color(0xFF1E293B),
    val kitOverride: KitColors? = null
)

data class PlayBillingSku(
    val skuId: String,
    val title: String,
    val subtitle: String,
    val displayPriceEstimate: String,
    val badge: String
)

object ShopCatalog {
    val cosmetics: List<CosmeticItem> = listOf(
        // Balls
        CosmeticItem(
            id = "ball_classic",
            name = "Bola Klasik Turnamen",
            description = "Desain panel heksagonal klasik putih-hitam standar.",
            type = CosmeticType.BALL,
            priceCoins = 0,
            ballBaseColor = Color.White,
            ballAccentColor = Color(0xFF1E293B)
        ),
        CosmeticItem(
            id = "ball_gold",
            name = "Bola Emas Juara",
            description = "Bola metalik emas berkilau edisi kolektor 2027.",
            type = CosmeticType.BALL,
            priceCoins = 300,
            ballBaseColor = Color(0xFFF6C344),
            ballAccentColor = Color(0xFF78350F)
        ),
        CosmeticItem(
            id = "ball_neon",
            name = "Bola Neon Elektrik",
            description = "Visibilitas tinggi sian-emerald untuk laga malam.",
            type = CosmeticType.BALL,
            priceCoins = 420,
            ballBaseColor = Color(0xFF38BDF8),
            ballAccentColor = Color(0xFF064E3B)
        ),
        CosmeticItem(
            id = "ball_crimson",
            name = "Bola Nova Merah",
            description = "Bola merah menyala dengan aksen obsidian tajam.",
            type = CosmeticType.BALL,
            priceCoins = 480,
            ballBaseColor = Color(0xFFFF4757),
            ballAccentColor = Color(0xFF0F172A)
        ),
        // Kits
        CosmeticItem(
            id = "kit_default",
            name = "Kostum Klub Asli",
            description = "Gunakan seragam kandang/tandang bawaan klub.",
            type = CosmeticType.KIT,
            priceCoins = 0,
            kitOverride = null
        ),
        CosmeticItem(
            id = "kit_royal_gold",
            name = "Kostum Emas Legenda",
            description = "Jersey hitam obsidian dengan garis emas eksklusif.",
            type = CosmeticType.KIT,
            priceCoins = 500,
            kitOverride = KitColors(
                primary = Color(0xFF111827),
                secondary = Color(0xFFF6C344),
                shorts = Color(0xFF0B1220),
                gkPrimary = Color(0xFF10B981),
                gkSecondary = Color(0xFF064E3B),
                numberColor = Color(0xFFF6C344),
                striped = true
            )
        ),
        CosmeticItem(
            id = "kit_cyber_emerald",
            name = "Kostum Zamrud Neon",
            description = "Desain modern emerald cerah beraksen putih.",
            type = CosmeticType.KIT,
            priceCoins = 450,
            kitOverride = KitColors(
                primary = Color(0xFF059669),
                secondary = Color(0xFFA7F3D0),
                shorts = Color(0xFF064E3B),
                gkPrimary = Color(0xFFF59E0B),
                gkSecondary = Color(0xFF78350F),
                numberColor = Color.White
            )
        ),
        CosmeticItem(
            id = "kit_sunset_fire",
            name = "Kostum Api Nusantara",
            description = "Kombinasi oranye senja & merah menyala.",
            type = CosmeticType.KIT,
            priceCoins = 600,
            kitOverride = KitColors(
                primary = Color(0xFFEA580C),
                secondary = Color(0xFFFACC15),
                shorts = Color(0xFF7C2D12),
                gkPrimary = Color(0xFF38BDF8),
                gkSecondary = Color(0xFF0C4A6E),
                numberColor = Color.White,
                striped = true
            )
        )
    )

    // Ready-to-configure Google Play Billing products (NOT live until Play Console setup!)
    val playBillingProducts: List<PlayBillingSku> = listOf(
        PlayBillingSku(
            skuId = "remove_ads_forever",
            title = "Bebas Iklan Permanen",
            subtitle = "Menghilangkan banner & interstitial (rewarded tetap opsional)",
            displayPriceEstimate = "SKU Play Billing",
            badge = "POPULER"
        ),
        PlayBillingSku(
            skuId = "starter_coins_1000",
            title = "Paket 1.000 Koin",
            subtitle = "Percepat upgrade pemain & buka kostum kosmetik",
            displayPriceEstimate = "SKU Play Billing",
            badge = "OPSIONAL"
        ),
        PlayBillingSku(
            skuId = "legend_bundle_pro",
            title = "Bundel Juara 2027",
            subtitle = "Bebas Iklan + 2.500 Koin + 10 Poin Latihan",
            displayPriceEstimate = "SKU Play Billing",
            badge = "HEMAT"
        )
    )

    fun getBall(id: String): CosmeticItem =
        cosmetics.firstOrNull { it.id == id && it.type == CosmeticType.BALL } ?: cosmetics.first()

    fun getKit(id: String): CosmeticItem =
        cosmetics.firstOrNull { it.id == id && it.type == CosmeticType.KIT } ?: cosmetics.first { it.id == "kit_default" }
}
