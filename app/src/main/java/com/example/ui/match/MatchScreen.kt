package com.example.ui.match

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.engine.ControlInput
import com.example.game.engine.MatchEngine
import com.example.game.engine.MatchHudSnapshot
import com.example.game.engine.MatchPhase
import com.example.game.engine.PITCH_H
import com.example.game.engine.PITCH_W
import com.example.game.model.Formation
import com.example.game.model.MatchStats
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
import com.example.ui.theme.StadiumSlate
import com.example.ui.theme.StadiumVoid
import com.example.ui.theme.TekoFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MatchScreen(
    engine: MatchEngine,
    showRadar: Boolean,
    onMatchFinished: (homeScore: Int, awayScore: Int, stats: MatchStats) -> Unit,
    onExitToMenu: () -> Unit
) {
    var snapshot by remember(engine) { mutableStateOf(engine.snapshot()) }
    var moveX by remember { mutableStateOf(0f) }
    var moveY by remember { mutableStateOf(0f) }
    var sprinting by remember { mutableStateOf(false) }
    var shootCharging by remember { mutableStateOf(false) }
    var recordedResult by remember(engine) { mutableStateOf(false) }

    BackHandler {
        if (snapshot.phase == MatchPhase.PAUSED) {
            engine.resume()
        } else if (snapshot.phase == MatchPhase.FULL_TIME) {
            onExitToMenu()
        } else {
            engine.pause()
        }
        snapshot = engine.snapshot()
    }

    // Smooth 60fps simulation loop tied to Compose frame clock
    LaunchedEffect(engine) {
        var lastNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastNanos = now
            engine.step(dt, ControlInput(moveX, moveY, sprinting, shootCharging))
            val next = engine.snapshot()
            snapshot = next
            if (next.phase == MatchPhase.FULL_TIME && !recordedResult) {
                recordedResult = true
                onMatchFinished(next.homeScore, next.awayScore, next.stats)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumVoid)
    ) {
        // 1. Live HD 11v11 Stadium Pitch Canvas
        MatchPitchCanvas(
            snapshot = snapshot,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Top Broadcast Scoreboard + Pause + Replay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            ScoreboardPill(snapshot = snapshot)

            // Center mini commentary ribbon
            if (snapshot.commentary.isNotBlank() && snapshot.phase == MatchPhase.PLAYING) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = StadiumVoid.copy(alpha = 0.72f),
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .border(1.dp, StadiumBorder.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                ) {
                    Text(
                        text = snapshot.commentary,
                        color = TextPrimary,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (snapshot.canReplayGoal && snapshot.phase == MatchPhase.PLAYING) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StadiumCyan.copy(alpha = 0.25f),
                        modifier = Modifier
                            .border(1.dp, StadiumCyan, RoundedCornerShape(12.dp))
                            .clickable { engine.startGoalReplay() }
                            .testTag("replay_goal_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Replay, contentDescription = "Replay Gol", tint = StadiumCyan, modifier = Modifier.size(16.dp))
                            Text("REPLAY", color = StadiumCyan, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
                IconButton(
                    onClick = { engine.pause() },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(StadiumVoid.copy(alpha = 0.78f))
                        .border(1.dp, StadiumBorder, CircleShape)
                        .testTag("pause_match_button")
                ) {
                    Icon(Icons.Default.Pause, contentDescription = "Pause", tint = GoldPrimary)
                }
            }
        }

        // 3. Replay Broadcast Indicator
        if (snapshot.phase == MatchPhase.REPLAY) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 60.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ShootCrimson)
                    .clickable { engine.skipReplayOrCelebration() }
                    .padding(horizontal = 14.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("● REPLAY GOL 0.5x", color = Color.White, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Ketuk untuk Lewati", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
            }
        }

        // 4. Center Dramatic Event Banner (GOAL! / YELLOW CARD / KICK OFF)
        AnimatedVisibility(
            visible = snapshot.bannerTitle.isNotBlank() &&
                (snapshot.phase == MatchPhase.GOAL_CELEBRATION || snapshot.phase == MatchPhase.KICKOFF || snapshot.phase == MatchPhase.PLAYING),
            enter = fadeIn() + scaleIn(initialScale = 0.75f),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(StadiumVoid.copy(alpha = 0.2f), StadiumVoid.copy(alpha = 0.92f), StadiumVoid.copy(alpha = 0.2f))
                        )
                    )
                    .border(1.5.dp, GoldPrimary.copy(alpha = 0.85f), RoundedCornerShape(16.dp))
                    .clickable {
                        if (snapshot.phase == MatchPhase.GOAL_CELEBRATION) engine.skipReplayOrCelebration()
                    }
                    .padding(horizontal = 36.dp, vertical = 10.dp)
            ) {
                Text(
                    text = snapshot.bannerTitle,
                    fontFamily = TekoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 44.sp,
                    color = GoldBright,
                    letterSpacing = 2.sp
                )
                if (snapshot.bannerSubtitle.isNotBlank()) {
                    Text(
                        text = snapshot.bannerSubtitle,
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = Color.White
                    )
                }
            }
        }

        // 5. Bottom Controls + Mini Tactical Radar
        if (snapshot.phase == MatchPhase.PLAYING || snapshot.phase == MatchPhase.KICKOFF) {
            // Active controlled player name + stamina chip above joystick
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .navigationBarsPadding()
                    .padding(start = 18.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = StadiumVoid.copy(alpha = 0.72f),
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(GoldPrimary)
                        )
                        Text(
                            text = snapshot.controlledPlayerName,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .width(34.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.White.copy(alpha = 0.25f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth((snapshot.controlledPlayerStamina / 100f).coerceIn(0f, 1f))
                                    .background(if (snapshot.controlledPlayerStamina > 30f) PitchEmerald else ShootCrimson)
                            )
                        }
                    }
                }
                VirtualJoystick(
                    onMoveChanged = { x, y ->
                        moveX = x
                        moveY = y
                    }
                )
            }

            if (showRadar) {
                TacticalRadar(
                    snapshot = snapshot,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 12.dp)
                )
            }

            RightActionCluster(
                hasBall = snapshot.hasBall,
                shootCharge = snapshot.shootCharge,
                sprinting = sprinting,
                onPass = { engine.onPassPressed(moveX, moveY) },
                onThrough = { engine.onThroughPressed(moveX, moveY) },
                onLob = { engine.onLobPressed(moveX, moveY) },
                onShootHoldChanged = { shootCharging = it },
                onSprintHoldChanged = { sprinting = it },
                onTackle = { engine.onTacklePressed() },
                onSwitch = { engine.onSwitchPressed() },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 10.dp, bottom = 10.dp)
            )
        }

        // 6. Pause / Formation / Substitutions Overlay
        if (snapshot.phase == MatchPhase.PAUSED) {
            PauseTacticsOverlay(
                snapshot = snapshot,
                onResume = { engine.resume() },
                onChangeFormation = { engine.setFormation(it) },
                onSub = { outId, inPlayer -> engine.substitutePlayer(outId, inPlayer) },
                onExit = onExitToMenu
            )
        }

        // 7. Half-Time & Full-Time Stats Overlay
        if (snapshot.phase == MatchPhase.HALF_TIME || snapshot.phase == MatchPhase.FULL_TIME) {
            MatchReportOverlay(
                snapshot = snapshot,
                isFullTime = snapshot.phase == MatchPhase.FULL_TIME,
                onContinueSecondHalf = { engine.startSecondHalf() },
                onWatchReplay = { engine.startGoalReplay() },
                onExit = onExitToMenu
            )
        }
    }
}

@Composable
private fun ScoreboardPill(snapshot: MatchHudSnapshot) {
    val homeColor = if (snapshot.useAwayKit) snapshot.homeClub.awayKit.primary else snapshot.homeClub.homeKit.primary
    val awayColor = snapshot.awayClub.homeKit.primary

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(StadiumVoid.copy(alpha = 0.88f))
            .border(1.dp, StadiumBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Home side
        Box(modifier = Modifier.size(6.dp, 20.dp).clip(RoundedCornerShape(3.dp)).background(homeColor))
        Text(snapshot.homeClub.shortName, color = TextPrimary, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)

        // Score box
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(StadiumCard)
                .padding(horizontal = 10.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("${snapshot.homeScore}", color = GoldBright, fontFamily = TekoFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp)
            Text("-", color = TextSecondary, fontWeight = FontWeight.Bold)
            Text("${snapshot.awayScore}", color = GoldBright, fontFamily = TekoFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp)
        }

        // Away side
        Text(snapshot.awayClub.shortName, color = TextPrimary, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Box(modifier = Modifier.size(6.dp, 20.dp).clip(RoundedCornerShape(3.dp)).background(awayColor))

        // Match clock
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(PitchEmerald.copy(alpha = 0.2f))
                .padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${snapshot.matchClockMinutes}'",
                color = PitchEmerald,
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            if (snapshot.showStoppage) {
                Text(
                    text = "+${snapshot.stoppageMinutes}",
                    color = ShootCrimson,
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun TacticalRadar(snapshot: MatchHudSnapshot, modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .size(width = 128.dp, height = 82.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xBB0B2A1A))
            .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
    ) {
        val sx = size.width / PITCH_W
        val sy = size.height / PITCH_H
        drawLine(Color.White.copy(0.35f), Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), 1f)
        drawCircle(Color.White.copy(0.35f), 9.15f * sx, Offset(size.width / 2f, size.height / 2f), style = Stroke(1f))
        snapshot.players.forEach { p ->
            val col = when {
                p.id == snapshot.controlledPlayerId -> GoldBright
                p.isHome -> Color(0xFFEF4444)
                else -> Color(0xFF38BDF8)
            }
            drawCircle(col, if (p.id == snapshot.controlledPlayerId) 3.4f else 2.4f, Offset(p.x * sx, p.y * sy))
        }
        drawCircle(Color.White, 2.5f, Offset(snapshot.ball.x * sx, snapshot.ball.y * sy))
    }
}

@Composable
private fun PauseTacticsOverlay(
    snapshot: MatchHudSnapshot,
    onResume: () -> Unit,
    onChangeFormation: (Formation) -> Unit,
    onSub: (String, PlayerProfile) -> Unit,
    onExit: () -> Unit
) {
    var selectedOutId by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumVoid.copy(alpha = 0.84f))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = StadiumNavy,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.88f)
                .border(1.dp, StadiumBorder, RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "JEDA & TAKTIK TIM",
                        fontFamily = TekoFontFamily,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                    Text(
                        "Pergantian: ${snapshot.subsUsed}/3",
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                // Formation Selector
                Text("Formasi", color = TextSecondary, style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Formation.entries.forEach { form ->
                        val active = form == snapshot.formation
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) GoldPrimary else StadiumCard,
                            modifier = Modifier
                                .border(1.dp, if (active) GoldBright else StadiumBorder, RoundedCornerShape(10.dp))
                                .clickable { onChangeFormation(form) }
                                .testTag("pause_formation_${form.code}")
                        ) {
                            Text(
                                form.code,
                                color = if (active) StadiumVoid else TextPrimary,
                                fontFamily = BarlowCondensedFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                // Substitutions
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Pemain Lapangan (Pilih untuk diganti)", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                        snapshot.players.filter { it.isHome && !it.isGk }.take(6).forEach { p ->
                            val selected = p.id == selectedOutId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) GoldPrimary.copy(alpha = 0.22f) else StadiumCard)
                                    .border(1.dp, if (selected) GoldPrimary else StadiumBorder, RoundedCornerShape(8.dp))
                                    .clickable { selectedOutId = p.id }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("#${p.profile.number} ${p.profile.name}", color = TextPrimary, fontSize = 12.sp)
                                Text("STM ${p.stamina.toInt()}%", color = if (p.stamina > 40f) PitchEmerald else ShootCrimson, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Bangku Cadangan (Ketuk untuk masuk)", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                        snapshot.benchHome.forEach { benchP ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(StadiumSlate)
                                    .border(1.dp, if (selectedOutId != null && snapshot.subsUsed < 3) PitchEmerald else StadiumBorder, RoundedCornerShape(8.dp))
                                    .clickable(enabled = selectedOutId != null && snapshot.subsUsed < 3) {
                                        selectedOutId?.let { outId ->
                                            if (onSub(outId, benchP).let { true }) selectedOutId = null
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = PitchEmerald, modifier = Modifier.size(16.dp))
                                    Text("#${benchP.number} ${benchP.name} (${benchP.position.label})", color = TextPrimary, fontSize = 12.sp)
                                }
                                Text("OVR ${benchP.overall}", color = GoldPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = onResume,
                        colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = StadiumVoid),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("resume_match_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("LANJUTKAN", fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                    OutlinedButton(
                        onClick = onExit,
                        modifier = Modifier.height(48.dp).testTag("exit_match_button")
                    ) {
                        Text("KELUAR KE MENU", color = ShootCrimson, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchReportOverlay(
    snapshot: MatchHudSnapshot,
    isFullTime: Boolean,
    onContinueSecondHalf: () -> Unit,
    onWatchReplay: () -> Unit,
    onExit: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumVoid.copy(alpha = 0.88f))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = StadiumNavy,
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .border(1.5.dp, GoldPrimary.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isFullTime) "HASIL AKHIR PERTANDINGAN" else "TURUN MINUM (BABAK 1)",
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = GoldPrimary,
                    fontSize = 18.sp,
                    letterSpacing = 1.5.sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Text(snapshot.homeClub.name, color = TextPrimary, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text(
                        "${snapshot.homeScore}  -  ${snapshot.awayScore}",
                        color = GoldBright,
                        fontFamily = TekoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 48.sp
                    )
                    Text(snapshot.awayClub.name, color = TextPrimary, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }

                // Match Stats Grid
                val s = snapshot.stats
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(StadiumCard)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatCompareRow("Penguasaan Bola", "${s.homePossessionPercent}%", "${s.awayPossessionPercent}%")
                    StatCompareRow("Tembakan (On Target)", "${s.homeShots} (${s.homeShotsOnTarget})", "${s.awayShots} (${s.awayShotsOnTarget})")
                    StatCompareRow("Umpan Sukses", "${s.homePasses}", "${s.awayPasses}")
                    StatCompareRow("Tekel Bersih", "${s.homeTackles}", "${s.awayTackles}")
                    StatCompareRow("Penyelamatan Kiper", "${s.homeSaves}", "${s.awaySaves}")
                    StatCompareRow("Pelanggaran / Kuning", "${s.homeFouls} / ${s.homeYellowCards}", "${s.awayFouls} / ${s.awayYellowCards}")
                }

                if (s.scorers.isNotEmpty()) {
                    Text(
                        text = "Pencetak Gol: " + s.scorers.joinToString(" • ") { "${it.playerName} ${it.minute}'" },
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    if (snapshot.canReplayGoal) {
                        OutlinedButton(onClick = onWatchReplay, modifier = Modifier.height(48.dp)) {
                            Icon(Icons.Default.Replay, contentDescription = null, tint = StadiumCyan)
                            Spacer(Modifier.width(4.dp))
                            Text("REPLAY GOL", color = StadiumCyan, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (!isFullTime) {
                        Button(
                            onClick = onContinueSecondHalf,
                            colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = StadiumVoid),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("start_second_half_button")
                        ) {
                            Text("MULAI BABAK 2", fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        }
                    } else {
                        Button(
                            onClick = onExit,
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = StadiumVoid),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("finish_match_button")
                        ) {
                            Text("KEMBALI KE MENU", fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCompareRow(label: String, homeVal: String, awayVal: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(homeVal, color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(64.dp))
        Text(label, color = TextSecondary, fontSize = 12.sp)
        Text(awayVal, color = StadiumCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(64.dp), textAlign = androidx.compose.ui.text.style.TextAlign.End)
    }
}
