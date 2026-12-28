package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.monetization.AdConfig
import com.example.game.monetization.CosmeticItem
import com.example.game.monetization.CosmeticType
import com.example.game.monetization.ShopCatalog
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LobAmber
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.ShootCrimson
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumCard
import com.example.ui.theme.StadiumCyan
import com.example.ui.theme.StadiumNavy
import com.example.ui.theme.StadiumVoid
import com.example.ui.theme.TekoFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ShopScreen(
    coins: Int,
    ownedIds: Set<String>,
    equippedBallId: String,
    equippedKitId: String,
    onBuyOrEquipCosmetic: (CosmeticItem) -> Unit,
    onWatchRewardedTestAd: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var billingNotice by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumVoid)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("shop_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
                    }
                    Text("TOKO & MONETISASI", fontFamily = TekoFontFamily, fontSize = 34.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
                    Surface(shape = RoundedCornerShape(6.dp), color = LobAmber.copy(0.2f), modifier = Modifier.border(1.dp, LobAmber, RoundedCornerShape(6.dp))) {
                        Text("TEST ADS MODE", color = LobAmber, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
                Surface(shape = RoundedCornerShape(20.dp), color = StadiumCard, modifier = Modifier.border(1.dp, GoldPrimary.copy(0.6f), RoundedCornerShape(20.dp))) {
                    Text("🪙 $coins Koin", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
            }

            if (billingNotice != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = StadiumCyan.copy(0.18f),
                    modifier = Modifier.fillMaxWidth().border(1.dp, StadiumCyan, RoundedCornerShape(10.dp))
                        .clickable { billingNotice = null }
                ) {
                    Text(billingNotice ?: "", color = TextPrimary, fontSize = 12.sp, modifier = Modifier.padding(10.dp))
                }
            }

            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Left: Cosmetic Balls & Kits purchasable with in-game coins
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StadiumNavy,
                    modifier = Modifier.weight(1.2f).border(1.dp, StadiumBorder, RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("KOSTUM & BOLA KOSMETIK (Langsung Dipakai di Laga)", color = GoldBright, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ShopCatalog.cosmetics) { item ->
                                val owned = item.priceCoins == 0 || item.id in ownedIds
                                val equipped = (item.type == CosmeticType.BALL && item.id == equippedBallId) ||
                                    (item.type == CosmeticType.KIT && item.id == equippedKitId)
                                val canAfford = coins >= item.priceCoins

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (equipped) PitchEmerald.copy(0.14f) else StadiumCard)
                                        .border(1.dp, if (equipped) PitchEmerald else StadiumBorder, RoundedCornerShape(10.dp))
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        if (item.type == CosmeticType.BALL) {
                                            Canvas(modifier = Modifier.size(34.dp)) {
                                                drawCircle(item.ballBaseColor, size.minDimension / 2f)
                                                drawCircle(item.ballAccentColor, size.minDimension * 0.2f)
                                            }
                                        } else {
                                            val primary = item.kitOverride?.primary ?: Color(0xFFD92638)
                                            val secondary = item.kitOverride?.secondary ?: Color.White
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(primary)
                                                    .border(2.dp, secondary, RoundedCornerShape(8.dp))
                                            )
                                        }
                                        Column {
                                            Text(item.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(item.description, color = TextSecondary, fontSize = 10.sp)
                                        }
                                    }

                                    Button(
                                        onClick = { onBuyOrEquipCosmetic(item) },
                                        enabled = owned || canAfford,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = when {
                                                equipped -> PitchEmerald
                                                owned -> StadiumCyan
                                                else -> GoldPrimary
                                            },
                                            contentColor = StadiumVoid
                                        ),
                                        modifier = Modifier.height(42.dp).testTag("shop_item_${item.id}")
                                    ) {
                                        Text(
                                            when {
                                                equipped -> "DIPAKAI"
                                                owned -> "PAKAI"
                                                else -> "${item.priceCoins} 🪙"
                                            },
                                            fontFamily = BarlowCondensedFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Right: Voluntary Rewarded Test Ad + Google Play Billing SKUs
                Column(modifier = Modifier.weight(0.9f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = PitchEmerald.copy(0.14f),
                        modifier = Modifier.fillMaxWidth().border(1.2.dp, PitchEmerald, RoundedCornerShape(14.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.PlayCircle, contentDescription = null, tint = PitchEmerald)
                                Text("REWARDED AD (SUKARELA)", color = PitchEmerald, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                            Text(
                                "Tonton iklan uji AdMob untuk mendapatkan +${AdConfig.REWARDED_COIN_BONUS} Koin & +${AdConfig.REWARDED_TP_BONUS} Poin Latihan.",
                                color = TextPrimary,
                                fontSize = 11.sp
                            )
                            Button(
                                onClick = onWatchRewardedTestAd,
                                colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = StadiumVoid),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("watch_rewarded_ad_button")
                            ) {
                                Text("TONTON TEST AD (+${AdConfig.REWARDED_COIN_BONUS} 🪙)", fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp)
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = StadiumNavy,
                        modifier = Modifier.fillMaxWidth().border(1.dp, StadiumBorder, RoundedCornerShape(14.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                                Text("GOOGLE PLAY BILLING (SIAP RILIS)", color = GoldBright, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                            ShopCatalog.playBillingProducts.forEach { sku ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(StadiumCard)
                                        .clickable {
                                            billingNotice = "SKU '${sku.skuId}' belum dapat ditransaksikan. Hubungkan Google Play Console & BillingClient produksi terlebih dahulu (tidak ada penagihan palsu)."
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(sku.title, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text(sku.subtitle, color = TextSecondary, fontSize = 10.sp)
                                    }
                                    Surface(shape = RoundedCornerShape(6.dp), color = ShootCrimson.copy(0.2f)) {
                                        Text("PLAY CONSOLE", color = ShootCrimson, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
