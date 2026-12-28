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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import com.example.data.local.TournamentStateEntity
import com.example.game.data.ClubCatalog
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
fun TournamentScreen(
    state: TournamentStateEntity,
    defaultClubId: String,
    onStartNew: (clubId: String) -> Unit,
    onPlayRound: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var pickedClubId by remember(defaultClubId) { mutableStateOf(defaultClubId) }
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_trophy_gold_1798459387713) else null
    val rounds = listOf("Perempat Final", "Semi Final", "FINAL")
    val bracketIds = remember(state.bracketClubIdsCsv) { state.bracketClubIdsCsv.split(",").filter { it.isNotBlank() } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumVoid)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("tournament_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
                    }
                    Text("TURNAMEN PIALA LEGEND", fontFamily = TekoFontFamily, fontSize = 34.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
                }
                Surface(shape = RoundedCornerShape(10.dp), color = GoldPrimary.copy(0.2f), modifier = Modifier.border(1.dp, GoldPrimary, RoundedCornerShape(10.dp))) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                        Text("Trofi Dimenangkan: ${state.championshipsWon}", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                // Trophy Visual
                AsyncImage(
                    model = R.drawable.img_trophy_gold_1798459387713,
                    contentDescription = stringResource(R.string.cd_trophy),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(210.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(2.dp, GoldPrimary.copy(0.6f), RoundedCornerShape(18.dp))
                )

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (state.lastResultSummary.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = StadiumCard,
                            modifier = Modifier.fillMaxWidth().border(1.dp, PitchEmerald.copy(0.5f), RoundedCornerShape(10.dp))
                        ) {
                            Text(state.lastResultSummary, color = PitchEmerald, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(10.dp))
                        }
                    }

                    if (state.active) {
                        val playerClub = ClubCatalog.getClub(state.playerClubId)
                        Text("BABAK SAAT INI: ${rounds.getOrElse(state.roundIndex) { "FINAL" }}", color = GoldBright, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)

                        // Bracket Progression Chips
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rounds.forEachIndexed { idx, label ->
                                val oppId = bracketIds.getOrNull(idx + 1)
                                val oppName = oppId?.let { ClubCatalog.getClub(it).shortName } ?: "TBD"
                                val active = idx == state.roundIndex
                                val done = idx < state.roundIndex
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        active -> GoldPrimary.copy(0.22f)
                                        done -> PitchEmerald.copy(0.18f)
                                        else -> StadiumNavy
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(1.5.dp, if (active) GoldPrimary else if (done) PitchEmerald else StadiumBorder, RoundedCornerShape(12.dp))
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(label, color = if (active) GoldBright else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(
                                            if (done) "LOLOS ✓" else "${playerClub.shortName} vs $oppName",
                                            color = if (done) PitchEmerald else TextPrimary,
                                            fontFamily = BarlowCondensedFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onPlayRound,
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = StadiumVoid),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("tournament_play_button")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("MAIN ${rounds.getOrElse(state.roundIndex) { "FINAL" }}", fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                            OutlinedButton(onClick = { onStartNew(pickedClubId) }, modifier = Modifier.height(48.dp)) {
                                Text("RESET", color = TextSecondary)
                            }
                        }
                    } else {
                        Text("PILIH KLUB UNTUK IKUT TURNAMEN", color = TextSecondary, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ClubCatalog.clubs) { c ->
                                val sel = c.id == pickedClubId
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (sel) GoldPrimary else StadiumNavy,
                                    modifier = Modifier
                                        .border(1.dp, if (sel) GoldBright else StadiumBorder, RoundedCornerShape(10.dp))
                                        .clickable { pickedClubId = c.id }
                                ) {
                                    Text(
                                        "${c.shortName} (${c.rating})",
                                        color = if (sel) StadiumVoid else TextPrimary,
                                        fontFamily = BarlowCondensedFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = { onStartNew(pickedClubId) },
                            colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = StadiumVoid),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("tournament_start_button")
                        ) {
                            Text("MULAI TURNAMEN BARU", fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp)
                        }
                    }
                }
            }
        }
    }
}
