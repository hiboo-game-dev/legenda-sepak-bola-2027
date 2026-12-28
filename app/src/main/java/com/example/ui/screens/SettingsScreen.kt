package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.GameSettingsEntity
import com.example.data.local.MatchHistoryEntity
import com.example.game.model.Difficulty
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumCard
import com.example.ui.theme.StadiumNavy
import com.example.ui.theme.StadiumVoid
import com.example.ui.theme.TekoFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    settings: GameSettingsEntity,
    history: List<MatchHistoryEntity>,
    onUpdateSettings: ((GameSettingsEntity) -> GameSettingsEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumVoid)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
                }
                Text("PENGATURAN & RIWAYAT", fontFamily = TekoFontFamily, fontSize = 34.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
            }

            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                // Left: Audio & Gameplay Toggles
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = StadiumNavy,
                    modifier = Modifier.weight(1f).border(1.dp, StadiumBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("AUDIO & GAMEPLAY", color = GoldBright, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        SettingSwitchRow("Efek Suara Stadion", settings.soundEnabled) { v -> onUpdateSettings { it.copy(soundEnabled = v) } }
                        SettingSwitchRow("Musik Latar Menu", settings.musicEnabled) { v -> onUpdateSettings { it.copy(musicEnabled = v) } }
                        SettingSwitchRow("Komentator Teks", settings.commentaryEnabled) { v -> onUpdateSettings { it.copy(commentaryEnabled = v) } }
                        SettingSwitchRow("Getaran Haptik", settings.vibrationEnabled) { v -> onUpdateSettings { it.copy(vibrationEnabled = v) } }
                        SettingSwitchRow("Tampilkan Radar Taktis", settings.showRadar) { v -> onUpdateSettings { it.copy(showRadar = v) } }

                        Text("Kesulitan Default AI", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Difficulty.entries.forEach { d ->
                                val active = settings.selectedDifficulty == d.name
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (active) GoldPrimary else StadiumCard,
                                    modifier = Modifier
                                        .clickable { onUpdateSettings { it.copy(selectedDifficulty = d.name) } }
                                ) {
                                    Text(
                                        d.displayName,
                                        color = if (active) StadiumVoid else TextPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Right: Offline Match History
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = StadiumNavy,
                    modifier = Modifier.weight(1f).border(1.dp, StadiumBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("RIWAYAT PERTANDINGAN (OFFLINE)", color = PitchEmerald, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        if (history.isEmpty()) {
                            Text("Belum ada pertandingan tercatat. Mainkan pertandingan pertamamu!", color = TextSecondary, fontSize = 12.sp)
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(history) { h ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(StadiumCard, RoundedCornerShape(10.dp))
                                            .padding(horizontal = 10.dp, vertical = 7.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("${h.homeClubName} vs ${h.awayClubName}", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text("${h.mode} • ${h.stadiumName} • ${h.difficulty}", color = TextSecondary, fontSize = 10.sp)
                                        }
                                        Text(
                                            "${h.homeScore} - ${h.awayScore}",
                                            color = GoldBright,
                                            fontFamily = TekoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 24.sp
                                        )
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

@Composable
private fun SettingSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TextPrimary, fontSize = 13.sp)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = StadiumVoid,
                checkedTrackColor = PitchEmerald,
                uncheckedTrackColor = StadiumCard
            )
        )
    }
}
