package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LocalTelemetryEntity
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

/**
 * Honest Developer Revenue & Analytics Dashboard.
 * Displays real local device telemetry from Room DB, and explicitly marks
 * external commercial metrics (Play Console / AdMob API / Firebase) as
 * "Belum Terhubung" with zero fabricated revenue numbers.
 */
@Composable
fun RevenueDashboardScreen(
    telemetry: LocalTelemetryEntity,
    ownedCosmeticCount: Int,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumVoid)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("dashboard_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
                    }
                    Text("DASHBOARD PENGHASILAN & ANALITIK", fontFamily = TekoFontFamily, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
                }
                Surface(shape = RoundedCornerShape(8.dp), color = LobAmber.copy(0.2f), modifier = Modifier.border(1.dp, LobAmber, RoundedCornerShape(8.dp))) {
                    Text("DATA ASLI • TANPA ANGKA PALSU", color = LobAmber, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                }
            }

            // Section 1: Real External Production Metrics (Honest Status)
            Text("METRIK PRODUKSI (GOOGLE PLAY & ADMOB)", color = TextSecondary, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Total Pengguna", "—", "Play Console belum terhubung", ShootCrimson, Modifier.weight(1f))
                MetricCard("Total Download", "—", "Play Console belum terhubung", ShootCrimson, Modifier.weight(1f))
                MetricCard("Pemain Aktif", "—", "Firebase Analytics off", LobAmber, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Tayangan Iklan Live", "0", "AdMob produksi belum aktif", LobAmber, Modifier.weight(1f))
                MetricCard("Estimasi Pendapatan Iklan", "Rp 0", "Menunggu akun AdMob resmi", ShootCrimson, Modifier.weight(1f))
                MetricCard("Pendapatan IAP", "Rp 0", "Play Billing belum live", ShootCrimson, Modifier.weight(1f))
            }

            // Section 2: Real Local Device Telemetry from Room DB
            Text("DATA LOKAL NYATA DI PERANGKAT INI (ROOM DATABASE)", color = PitchEmerald, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Sesi Aplikasi", "${telemetry.totalSessions}", "Tercatat lokal", PitchEmerald, Modifier.weight(1f))
                MetricCard("Pertandingan Dimainkan", "${telemetry.totalMatchesPlayed}", "Semua mode 11v11", StadiumCyan, Modifier.weight(1f))
                MetricCard("Test Banner / Interstitial", "${telemetry.testBannerViews} / ${telemetry.testInterstitialViews}", "Mode Uji AdMob", GoldPrimary, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Test Rewarded Ditonton", "${telemetry.testRewardedViews}", "+${telemetry.coinsEarnedFromRewards} Koin uji", PitchEmerald, Modifier.weight(1f))
                MetricCard("Item Kosmetik Dimiliki", "$ownedCosmeticCount", "Bola & Kostum terbuka", GoldBright, Modifier.weight(1f))
                MetricCard("Koin Dibelanjakan", "${telemetry.coinsSpentInShop}", "Transaksi koin lokal", StadiumCyan, Modifier.weight(1f))
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = StadiumNavy,
                modifier = Modifier.fillMaxWidth().border(1.dp, StadiumBorder, RoundedCornerShape(12.dp))
            ) {
                Text(
                    "Catatan Transparansi: Untuk melihat penghasilan nyata dan jumlah unduhan global, hubungkan aplikasi setelah terbit ke Google Play Console (Statistik Unduhan & Pendapatan), Google AdMob Reporting Console, dan Google Play Billing. Panduan lengkap tersedia di folder docs/PLAY_STORE_LISTING.md.",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    status: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = StadiumCard,
        modifier = modifier.border(1.dp, accent.copy(0.45f), RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(value, color = accent, fontFamily = TekoFontFamily, fontWeight = FontWeight.Bold, fontSize = 28.sp)
            Text(status, color = TextSecondary.copy(0.85f), fontSize = 9.sp, maxLines = 1)
        }
    }
}
