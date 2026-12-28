package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.audio.SoundEngine
import com.example.game.engine.PenaltyEngine
import com.example.game.engine.PenaltyTurn
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.ShootCrimson
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumCyan
import com.example.ui.theme.StadiumNavy
import com.example.ui.theme.StadiumVoid
import com.example.ui.theme.TekoFontFamily
import com.example.ui.theme.TextPrimary

@Composable
fun PenaltyScreen(
    soundEngine: SoundEngine,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val engine = remember { PenaltyEngine(soundEngine) }
    var snap by remember { mutableStateOf(engine.snapshot()) }

    LaunchedEffect(engine) {
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - last) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            last = now
            engine.step(dt)
            snap = engine.snapshot()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(StadiumVoid)) {
        // Behind-the-ball Goal View Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(snap.turn) {
                    detectTapGestures { pos ->
                        val gLeft = size.width * 0.22f
                        val gRight = size.width * 0.78f
                        val gTop = size.height * 0.22f
                        val gBot = size.height * 0.58f
                        val nx = (((pos.x - (gLeft + gRight) / 2f) / ((gRight - gLeft) / 2f))).coerceIn(-0.98f, 0.98f)
                        val ny = ((pos.y - gTop) / (gBot - gTop)).coerceIn(0.08f, 0.95f)
                        engine.setAim(nx, ny)
                    }
                }
        ) {
            val w = size.width
            val h = size.height

            // Night sky + stadium lights
            drawRect(Brush.verticalGradient(listOf(Color(0xFF071225), Color(0xFF102443), Color(0xFF165B33), Color(0xFF1C7A3D))), size = Size(w, h))
            // Crowd band
            drawRect(Color(0xFF0E182B), Offset(0f, h * 0.12f), Size(w, h * 0.26f))
            // Stadium floodlights
            drawCircle(Brush.radialGradient(listOf(Color(0x55FFF7D6), Color.Transparent), Offset(w * 0.15f, h * 0.1f), w * 0.25f), w * 0.25f, Offset(w * 0.15f, h * 0.1f))
            drawCircle(Brush.radialGradient(listOf(Color(0x55FFF7D6), Color.Transparent), Offset(w * 0.85f, h * 0.1f), w * 0.25f), w * 0.25f, Offset(w * 0.85f, h * 0.1f))

            // Pitch perspective ground
            drawRect(Brush.verticalGradient(listOf(Color(0xFF166534), Color(0xFF15803D), Color(0xFF16A34A))), Offset(0f, h * 0.58f), Size(w, h * 0.42f))
            drawLine(Color.White.copy(0.85f), Offset(0f, h * 0.58f), Offset(w, h * 0.58f), 4f)
            drawCircle(Color.White, 7f, Offset(w * 0.5f, h * 0.82f))

            // Goal Frame & Net
            val gLeft = w * 0.22f
            val gRight = w * 0.78f
            val gTop = h * 0.22f
            val gBot = h * 0.58f
            val gW = gRight - gLeft
            val gH = gBot - gTop

            drawRect(Color(0x28FFFFFF), Offset(gLeft, gTop), Size(gW, gH))
            // Net grid
            var gx = gLeft
            while (gx <= gRight) {
                drawLine(Color.White.copy(0.28f), Offset(gx, gTop), Offset(gx, gBot), 1.5f)
                gx += gW / 14f
            }
            var gy = gTop
            while (gy <= gBot) {
                drawLine(Color.White.copy(0.28f), Offset(gLeft, gy), Offset(gRight, gy), 1.5f)
                gy += gH / 7f
            }
            // Crossbar & Posts
            drawRect(Color.White, Offset(gLeft, gTop), Size(gW, gH), style = Stroke(8f))

            // Aim Reticle (when user shooting)
            if (snap.turn == PenaltyTurn.USER_AIM) {
                val ax = (gLeft + gRight) * 0.5f + snap.aimX * (gW * 0.48f)
                val ay = gTop + snap.aimY * gH
                drawCircle(GoldBright.copy(0.28f), 32f, Offset(ax, ay))
                drawCircle(GoldBright, 26f, Offset(ax, ay), style = Stroke(4f))
                drawCircle(ShootCrimson, 7f, Offset(ax, ay))
            }

            // Goalkeeper figure
            val gkCenterX = (gLeft + gRight) * 0.5f + snap.gkX * (gW * 0.44f)
            val gkCenterY = gBot - gH * 0.34f
            rotate(degrees = snap.gkDive * 52f, pivot = Offset(gkCenterX, gkCenterY)) {
                val kitCol = if (snap.turn == PenaltyTurn.USER_KEEP_AIM || snap.turn == PenaltyTurn.AI_SHOT_FLIGHT) Color(0xFF10B981) else Color(0xFFF59E0B)
                drawRoundRect(kitCol, Offset(gkCenterX - 24f, gkCenterY - 34f), Size(48f, 66f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f))
                // Arms/gloves
                drawCircle(Color.White, 13f, Offset(gkCenterX - 38f, gkCenterY - 22f))
                drawCircle(Color.White, 13f, Offset(gkCenterX + 38f, gkCenterY - 22f))
                // Head
                drawCircle(Color(0xFFD9A077), 18f, Offset(gkCenterX, gkCenterY - 52f))
            }

            // Football
            val bx = (gLeft + gRight) * 0.5f + snap.ballX * (gW * 0.48f)
            val by = if (snap.turn == PenaltyTurn.SHOT_FLIGHT || snap.turn == PenaltyTurn.AI_SHOT_FLIGHT || snap.turn == PenaltyTurn.ROUND_FEEDBACK) {
                gTop + (snap.ballY * gH)
            } else {
                h * 0.80f
            }
            val br = 24f * snap.ballScale
            drawCircle(Color(0x66000000), br * 0.9f, Offset(bx, by + br * 0.45f))
            drawCircle(Color.White, br, Offset(bx, by))
            drawCircle(Color(0xFF1E293B), br * 0.35f, Offset(bx, by))
        }

        // Top HUD Score & History Dots
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.clip(CircleShape).background(StadiumVoid.copy(0.75f)).testTag("penalty_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = StadiumVoid.copy(0.86f),
                modifier = Modifier.border(1.dp, StadiumBorder, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("ANDA ${snap.homeScore}", color = GoldBright, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            snap.homeHistory.forEach { ok ->
                                Box(Modifier.size(8.dp).clip(CircleShape).background(if (ok) PitchEmerald else ShootCrimson))
                            }
                        }
                    }
                    Text("PENALTI", color = TextPrimary, fontFamily = TekoFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${snap.awayScore} LAWAN", color = StadiumCyan, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            snap.awayHistory.forEach { ok ->
                                Box(Modifier.size(8.dp).clip(CircleShape).background(if (ok) ShootCrimson else PitchEmerald))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.width(48.dp))
        }

        // Bottom Controls Bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(shape = RoundedCornerShape(12.dp), color = StadiumVoid.copy(0.8f)) {
                Text(snap.message, color = GoldBright, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp))
            }

            when (snap.turn) {
                PenaltyTurn.USER_AIM -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(0.85f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("POWER ${(snap.power * 100).toInt()}%", color = TextPrimary, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Slider(
                            value = snap.power,
                            onValueChange = { engine.setPower(it) },
                            valueRange = 0.35f..1.0f,
                            colors = SliderDefaults.colors(thumbColor = GoldPrimary, activeTrackColor = ShootCrimson),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { engine.shootUserPenalty() },
                            colors = ButtonDefaults.buttonColors(containerColor = ShootCrimson, contentColor = Color.White),
                            modifier = Modifier.height(48.dp).testTag("penalty_shoot_button")
                        ) {
                            Text("TENDANG!", fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp)
                        }
                    }
                }
                PenaltyTurn.USER_KEEP_AIM -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = { engine.diveKeeper(-0.72f) }, colors = ButtonDefaults.buttonColors(containerColor = StadiumCyan, contentColor = StadiumVoid), modifier = Modifier.height(48.dp)) {
                            Text("LOMPAT KIRI", fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Button(onClick = { engine.diveKeeper(0f) }, colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = StadiumVoid), modifier = Modifier.height(48.dp)) {
                            Text("TAHAN TENGAH", fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Button(onClick = { engine.diveKeeper(0.72f) }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = StadiumVoid), modifier = Modifier.height(48.dp)) {
                            Text("LOMPAT KANAN", fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
                PenaltyTurn.FINISHED -> {
                    Button(
                        onClick = { engine.reset() },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = StadiumVoid),
                        modifier = Modifier.height(48.dp).testTag("penalty_restart_button")
                    ) {
                        Icon(Icons.Default.Replay, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("MAIN LAGI", fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                }
                else -> Spacer(Modifier.height(48.dp))
            }
        }
    }
}
