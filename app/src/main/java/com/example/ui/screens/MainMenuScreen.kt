package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.model.Club
import com.example.game.monetization.AdConfig
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LobAmber
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.ShootCrimson
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumCyan
import com.example.ui.theme.StadiumNavy
import com.example.ui.theme.StadiumVoid
import com.example.ui.theme.TekoFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MainMenuScreen(
    selectedClub: Club,
    developerName: String,
    coins: Int,
    adsRemoved: Boolean,
    musicEnabled: Boolean,
    onToggleMusic: () -> Unit,
    onPlayMatch: () -> Unit,
    onCareer: () -> Unit,
    onTournament: () -> Unit,
    onPenalty: () -> Unit,
    onTraining: () -> Unit,
    onShop: () -> Unit,
    onDashboard: () -> Unit,
    onDeveloperInfo: () -> Unit,
    onSettings: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_stadium_hero_1798459387569)
    } else null

    val infinite = rememberInfiniteTransition(label = "stadium_glow")
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Reverse),
        label = "glow_alpha"
    )

    Box(modifier = Modifier.fillMaxSize().background(StadiumVoid)) {
        AsyncImage(
            model = R.drawable.img_stadium_hero_1798459387569,
            contentDescription = stringResource(R.string.cd_stadium_hero),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(StadiumVoid.copy(alpha = 0.90f), StadiumVoid.copy(alpha = 0.65f), StadiumVoid.copy(alpha = 0.40f))
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(StadiumVoid.copy(alpha = 0.25f), Color.Transparent, StadiumVoid.copy(alpha = 0.92f)))
                )
        )
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.TopEnd)
                .alpha(glowAlpha)
                .background(Brush.radialGradient(listOf(StadiumCyan.copy(alpha = 0.42f), Color.Transparent)))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = StadiumNavy.copy(alpha = 0.84f),
                    modifier = Modifier.border(1.dp, StadiumBorder, RoundedCornerShape(24.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(Modifier.size(13.dp).clip(CircleShape).background(selectedClub.homeKit.primary).border(1.dp, Color.White, CircleShape))
                        Text(selectedClub.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("OVR ${selectedClub.rating}", color = GoldPrimary, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = StadiumNavy.copy(alpha = 0.84f),
                        modifier = Modifier
                            .border(1.dp, GoldPrimary.copy(0.6f), RoundedCornerShape(20.dp))
                            .clickable(onClick = onShop)
                            .testTag("top_coins_shop")
                    ) {
                        Text("🪙 $coins", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                    }
                    IconButton(
                        onClick = onDashboard,
                        modifier = Modifier.clip(CircleShape).background(StadiumNavy.copy(0.8f)).border(1.dp, StadiumBorder, CircleShape).testTag("menu_dashboard_button")
                    ) {
                        Icon(Icons.Default.Analytics, contentDescription = "Dashboard Penghasilan", tint = StadiumCyan)
                    }
                    IconButton(
                        onClick = onDeveloperInfo,
                        modifier = Modifier.clip(CircleShape).background(StadiumNavy.copy(0.8f)).border(1.dp, StadiumBorder, CircleShape).testTag("menu_developer_button")
                    ) {
                        Icon(Icons.Default.Info, contentDescription = "Info Pengembang & Privasi", tint = GoldPrimary)
                    }
                    IconButton(
                        onClick = onToggleMusic,
                        modifier = Modifier.clip(CircleShape).background(StadiumNavy.copy(0.8f)).border(1.dp, StadiumBorder, CircleShape).testTag("toggle_music_button")
                    ) {
                        Icon(if (musicEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff, contentDescription = "Musik Latar", tint = if (musicEnabled) PitchEmerald else TextSecondary)
                    }
                }
            }

            // Center hero + Mode tiles
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(0.95f), verticalArrangement = Arrangement.Center) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.height(4.dp).width(32.dp).background(GoldPrimary, RoundedCornerShape(2.dp)))
                        Text("GAME RESMI INDEPENDEN • 11 VS 11", color = PitchEmerald, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.6.sp)
                    }
                    Text("LEGENDA", fontFamily = TekoFontFamily, fontWeight = FontWeight.Bold, fontSize = 54.sp, lineHeight = 46.sp, color = TextPrimary, letterSpacing = 1.5.sp)
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("SEPAK BOLA", fontFamily = TekoFontFamily, fontWeight = FontWeight.Bold, fontSize = 50.sp, lineHeight = 44.sp, color = GoldBright, letterSpacing = 1.2.sp)
                        Surface(shape = RoundedCornerShape(7.dp), color = GoldPrimary, modifier = Modifier.padding(bottom = 10.dp)) {
                            Text("2027", fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp, color = StadiumVoid, modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = GoldPrimary,
                            shadowElevation = 10.dp,
                            modifier = Modifier
                                .clickable(onClick = onPlayMatch)
                                .border(2.dp, GoldBright, RoundedCornerShape(14.dp))
                                .testTag("menu_play_match")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = StadiumVoid, modifier = Modifier.size(26.dp))
                                Text("PLAY MATCH", fontFamily = TekoFontFamily, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = StadiumVoid, letterSpacing = 1.2.sp)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = PitchEmerald.copy(0.22f),
                            modifier = Modifier
                                .border(1.5.dp, PitchEmerald, RoundedCornerShape(14.dp))
                                .clickable(onClick = onShop)
                                .testTag("menu_shop_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = PitchEmerald, modifier = Modifier.size(20.dp))
                                Text("TOKO", fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = PitchEmerald)
                            }
                        }
                    }
                }

                Column(modifier = Modifier.weight(1.05f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MenuModeTile("CAREER MODE", "Bangun & latih tim", Icons.Default.TrendingUp, PitchEmerald, "menu_career", Modifier.weight(1f), onCareer)
                        MenuModeTile("TOURNAMENT", "Piala sistem gugur", Icons.Default.EmojiEvents, GoldPrimary, "menu_tournament", Modifier.weight(1f), onTournament)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MenuModeTile("PENALTY", "Adu penalti seru", Icons.Default.SportsSoccer, ShootCrimson, "menu_penalty", Modifier.weight(1f), onPenalty)
                        MenuModeTile("TRAINING", "Dribble, pass, shoot", Icons.Default.FitnessCenter, StadiumCyan, "menu_training", Modifier.weight(1f), onTraining)
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StadiumNavy.copy(alpha = 0.85f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, StadiumBorder, RoundedCornerShape(12.dp))
                            .clickable(onClick = onSettings)
                            .testTag("menu_settings")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Settings, contentDescription = null, tint = LobAmber, modifier = Modifier.size(18.dp))
                                Text("SETTINGS & RIWAYAT", fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                            }
                            Text("© 2027 $developerName", color = TextSecondary, fontSize = 10.sp)
                        }
                    }
                }
            }

            // Bottom Non-Intrusive Google AdMob TEST BANNER Strip (Only on Main Menu!)
            if (!adsRemoved) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xCC0D182B))
                        .border(1.dp, LobAmber.copy(0.5f), RoundedCornerShape(8.dp))
                        .clickable(onClick = onShop)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(shape = RoundedCornerShape(4.dp), color = LobAmber) {
                            Text("TEST AD", color = StadiumVoid, fontSize = 9.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                        }
                        Text(
                            "Google AdMob Banner • Unit Uji: ${AdConfig.TEST_BANNER_UNIT_ID.takeLast(10)} (Hanya Mode Pengujian)",
                            color = TextSecondary,
                            fontSize = 10.sp
                        )
                    }
                    Text("Buka Toko →", color = GoldPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun MenuModeTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = StadiumNavy.copy(alpha = 0.85f),
        modifier = modifier
            .height(74.dp)
            .border(1.2.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxHeight().width(5.dp).background(accent))
            Column(
                modifier = Modifier.fillMaxSize().padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(title, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextPrimary)
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                }
                Text(subtitle, color = TextSecondary, fontSize = 10.sp, maxLines = 1)
            }
        }
    }
}
