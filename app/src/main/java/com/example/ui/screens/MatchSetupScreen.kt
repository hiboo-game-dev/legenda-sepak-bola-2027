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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.data.ClubCatalog
import com.example.game.model.Club
import com.example.game.model.Difficulty
import com.example.game.model.Formation
import com.example.game.model.MatchConfig
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumCard
import com.example.ui.theme.StadiumCyan
import com.example.ui.theme.StadiumNavy
import com.example.ui.theme.StadiumVoid
import com.example.ui.theme.TekoFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MatchSetupScreen(
    config: MatchConfig,
    onUpdateConfig: ((MatchConfig) -> MatchConfig) -> Unit,
    onStartMatch: (MatchConfig) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val homeClub = ClubCatalog.getClub(config.homeClubId)
    val awayClub = ClubCatalog.getClub(config.awayClubId)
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(StadiumVoid.copy(0.84f), StadiumVoid.copy(0.92f))))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("setup_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
                    }
                    Text(
                        "PERSIAPAN PERTANDINGAN",
                        fontFamily = TekoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 34.sp,
                        color = GoldPrimary
                    )
                }
                Button(
                    onClick = { onStartMatch(config) },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = StadiumVoid),
                    modifier = Modifier.height(48.dp).testTag("setup_kickoff_button")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("KICK OFF!", fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp)
                }
            }

            // Home vs Away Face-off Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ClubSelectorPanel(
                    label = "TIM ANDA (${if (config.useAwayKit) "AWAY" else "HOME"} KIT)",
                    selected = homeClub,
                    useAwayKit = config.useAwayKit,
                    onToggleKit = { onUpdateConfig { it.copy(useAwayKit = !it.useAwayKit) } },
                    onSelect = { c ->
                        onUpdateConfig {
                            val nextAway = if (it.awayClubId == c.id) ClubCatalog.clubs.first { x -> x.id != c.id }.id else it.awayClubId
                            it.copy(homeClubId = c.id, awayClubId = nextAway)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                Text("VS", fontFamily = TekoFontFamily, fontSize = 38.sp, fontWeight = FontWeight.Bold, color = GoldBright)

                ClubSelectorPanel(
                    label = "TIM LAWAN (AI)",
                    selected = awayClub,
                    useAwayKit = false,
                    onToggleKit = null,
                    onSelect = { c ->
                        onUpdateConfig {
                            if (c.id == it.homeClubId) it else it.copy(awayClubId = c.id)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Options row: Formation + Difficulty + Duration
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("FORMASI TIM", color = TextSecondary, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Formation.entries.forEach { f ->
                            OptionChip(
                                label = f.code,
                                active = config.formation == f,
                                accent = PitchEmerald,
                                onClick = { onUpdateConfig { it.copy(formation = f) } }
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1.4f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("TINGKAT KESULITAN", color = TextSecondary, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Difficulty.entries.forEach { d ->
                            OptionChip(
                                label = d.displayName,
                                active = config.difficulty == d,
                                accent = GoldPrimary,
                                onClick = { onUpdateConfig { it.copy(difficulty = d) } }
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(0.9f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("DURASI BABAK", color = TextSecondary, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(60 to "1m", 90 to "1.5m", 120 to "2m").forEach { (sec, lbl) ->
                            OptionChip(
                                label = lbl,
                                active = config.halfDurationSeconds == sec,
                                accent = StadiumCyan,
                                onClick = { onUpdateConfig { it.copy(halfDurationSeconds = sec) } }
                            )
                        }
                    }
                }
            }

            // Stadium selector
            Text("PILIH STADION", color = TextSecondary, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(ClubCatalog.stadiums) { st ->
                    val active = st.id == config.stadiumId
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) StadiumCard else StadiumNavy.copy(alpha = 0.85f),
                        modifier = Modifier
                            .width(190.dp)
                            .border(1.5.dp, if (active) GoldPrimary else StadiumBorder, RoundedCornerShape(12.dp))
                            .clickable { onUpdateConfig { it.copy(stadiumId = st.id) } }
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(Modifier.size(12.dp).clip(CircleShape).background(st.grassLight).border(1.dp, st.ledPrimary, CircleShape))
                                Text(st.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                            }
                            Text("${st.city} • ${st.timeLabel}", color = TextSecondary, fontSize = 11.sp)
                            Text("Kapasitas ${st.capacity}", color = if (active) GoldBright else PitchEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClubSelectorPanel(
    label: String,
    selected: Club,
    useAwayKit: Boolean,
    onToggleKit: (() -> Unit)?,
    onSelect: (Club) -> Unit,
    modifier: Modifier = Modifier
) {
    val kit = if (useAwayKit) selected.awayKit else selected.homeKit
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = StadiumNavy.copy(alpha = 0.88f),
        modifier = modifier.border(1.dp, StadiumBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(label, color = TextSecondary, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                if (onToggleKit != null) {
                    Text(
                        "Ganti Kostum",
                        color = GoldPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(GoldPrimary.copy(0.15f))
                            .clickable(onClick = onToggleKit)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // Jersey badge swatch
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(kit.primary)
                        .border(2.dp, kit.secondary, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(selected.shortName, color = kit.numberColor, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp)
                }
                Column {
                    Text(selected.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("${selected.country} • OVR ${selected.rating}", color = GoldBright, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ClubCatalog.clubs) { c ->
                    val isSel = c.id == selected.id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSel) GoldPrimary.copy(0.22f) else StadiumCard)
                            .border(1.dp, if (isSel) GoldPrimary else StadiumBorder, RoundedCornerShape(8.dp))
                            .clickable { onSelect(c) }
                            .padding(horizontal = 9.dp, vertical = 5.dp)
                    ) {
                        Text(c.shortName, color = if (isSel) GoldBright else TextPrimary, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionChip(
    label: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (active) accent else StadiumNavy,
        modifier = Modifier
            .border(1.dp, if (active) accent else StadiumBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (active) StadiumVoid else TextPrimary,
            fontFamily = BarlowCondensedFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}
