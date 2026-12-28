package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Upgrade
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.CareerStateEntity
import com.example.game.data.ClubCatalog
import com.example.game.model.Club
import com.example.game.model.PlayerProfile
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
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
fun CareerScreen(
    career: CareerStateEntity,
    club: Club,
    onUpgradeStat: (playerId: String, statKey: String) -> Unit,
    onPlayNextMatch: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val opponents = remember(career.clubId) { ClubCatalog.clubs.filter { it.id != career.clubId } }
    val nextOpponent = opponents[(career.matchDay - 1) % opponents.size]
    var selectedPlayer by remember(club) { mutableStateOf(club.squad.firstOrNull { it.position.label == "FWD" } ?: club.squad.first()) }
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_stadium_dusk_1798459387874) else null

    Box(modifier = Modifier.fillMaxSize().background(StadiumVoid)) {
        AsyncImage(
            model = R.drawable.img_stadium_dusk_1798459387874,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(StadiumVoid.copy(0.86f), StadiumVoid.copy(0.95f)))))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("career_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
                    }
                    Column {
                        Text("MODE KARIER • MUSIM ${career.season}", fontFamily = TekoFontFamily, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = GoldPrimary, lineHeight = 28.sp)
                        Text("${club.name} • OVR ${club.rating} • Trofi: ${career.trophies}", color = TextSecondary, fontSize = 11.sp)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(10.dp), color = StadiumCard) {
                        Text("🪙 ${career.coins}", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = PitchEmerald.copy(0.18f), modifier = Modifier.border(1.dp, PitchEmerald, RoundedCornerShape(10.dp))) {
                        Text("TP ${career.trainingPoints}", color = PitchEmerald, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                    Button(
                        onClick = onPlayNextMatch,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = StadiumVoid),
                        modifier = Modifier.height(48.dp).testTag("career_play_match_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("LAWAN ${nextOpponent.shortName}", fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }

            // Main Split: Squad list | Player Development & Season Record
            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Squad List
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StadiumNavy.copy(0.92f),
                    modifier = Modifier.weight(1.05f).border(1.dp, StadiumBorder, RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("SKUAD TIM (Pilih untuk Latih)", color = GoldBright, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            items(club.squad) { p ->
                                val active = p.id == selectedPlayer.id
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) GoldPrimary.copy(0.2f) else StadiumCard)
                                        .border(1.dp, if (active) GoldPrimary else StadiumBorder, RoundedCornerShape(8.dp))
                                        .clickable { selectedPlayer = p }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("#${p.number}", color = GoldPrimary, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.width(24.dp))
                                        Text(p.name, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        Text(p.position.label, color = StadiumCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text("OVR ${p.overall}", color = PitchEmerald, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // Selected Player Stats Upgrade + Season Progress
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val liveSelected = club.squad.firstOrNull { it.id == selectedPlayer.id } ?: selectedPlayer
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = StadiumNavy.copy(0.92f),
                        modifier = Modifier.fillMaxWidth().border(1.dp, StadiumBorder, RoundedCornerShape(14.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("${liveSelected.name} (#${liveSelected.number})", color = TextPrimary, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                Text("Biaya: 120🪙 + 1 TP", color = GoldBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            val canAfford = career.coins >= 120 && career.trainingPoints >= 1
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatUpgradeChip("SPD", liveSelected.speed, canAfford, Modifier.weight(1f)) { onUpgradeStat(liveSelected.id, "SPD") }
                                StatUpgradeChip("SHO", liveSelected.shooting, canAfford, Modifier.weight(1f)) { onUpgradeStat(liveSelected.id, "SHO") }
                                StatUpgradeChip("PAS", liveSelected.passing, canAfford, Modifier.weight(1f)) { onUpgradeStat(liveSelected.id, "PAS") }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatUpgradeChip("DRI", liveSelected.dribbling, canAfford, Modifier.weight(1f)) { onUpgradeStat(liveSelected.id, "DRI") }
                                StatUpgradeChip("STA", liveSelected.stamina, canAfford, Modifier.weight(1f)) { onUpgradeStat(liveSelected.id, "STA") }
                                StatUpgradeChip("DEF", liveSelected.defending, canAfford, Modifier.weight(1f)) { onUpgradeStat(liveSelected.id, "DEF") }
                            }
                        }
                    }

                    // Season Summary Card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = StadiumNavy.copy(0.92f),
                        modifier = Modifier.fillMaxWidth().border(1.dp, StadiumBorder, RoundedCornerShape(14.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("REKOR MUSIM ${career.season} • PEKAN ${career.matchDay}/7", color = PitchEmerald, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                RecordMiniBox("MENANG", "${career.wins}", PitchEmerald)
                                RecordMiniBox("SERI", "${career.draws}", GoldPrimary)
                                RecordMiniBox("KALAH", "${career.losses}", ShootCrimson)
                                RecordMiniBox("GOL", "${career.goalsFor}:${career.goalsAgainst}", StadiumCyan)
                                RecordMiniBox("POIN", "${career.points}", GoldBright)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatUpgradeChip(
    label: String,
    value: Int,
    canAfford: Boolean,
    modifier: Modifier = Modifier,
    onUpgrade: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = StadiumCard,
        modifier = modifier
            .border(1.dp, if (canAfford && value < 99) PitchEmerald.copy(0.6f) else StadiumBorder, RoundedCornerShape(10.dp))
            .clickable(enabled = canAfford && value < 99, onClick = onUpgrade)
    ) {
        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text("$value", color = GoldBright, fontFamily = TekoFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Icon(Icons.Default.Upgrade, contentDescription = null, tint = if (canAfford) PitchEmerald else TextSecondary, modifier = Modifier.size(13.dp))
                Text("+2", color = if (canAfford) PitchEmerald else TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun RecordMiniBox(label: String, valText: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(valText, color = color, fontFamily = TekoFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp)
        Text(label, color = TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}
