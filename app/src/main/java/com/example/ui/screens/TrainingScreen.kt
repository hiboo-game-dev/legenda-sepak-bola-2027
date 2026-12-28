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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.audio.SoundEngine
import com.example.game.engine.GOAL_BOTTOM
import com.example.game.engine.GOAL_TOP
import com.example.game.engine.PITCH_H
import com.example.game.engine.PITCH_W
import com.example.game.engine.TrainingEngine
import com.example.game.model.TrainingDrill
import com.example.ui.match.ActionTouchButton
import com.example.ui.match.VirtualJoystick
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
fun TrainingScreen(
    initialDrill: TrainingDrill,
    soundEngine: SoundEngine,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var activeDrill by remember { mutableStateOf(initialDrill) }
    val engine = remember(activeDrill) { TrainingEngine(activeDrill.name, soundEngine) }
    var snap by remember(engine) { mutableStateOf(engine.snapshot()) }
    var moveX by remember { mutableStateOf(0f) }
    var moveY by remember { mutableStateOf(0f) }
    var sprinting by remember { mutableStateOf(false) }

    LaunchedEffect(engine) {
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - last) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            last = now
            engine.step(dt, moveX, moveY, sprinting)
            snap = engine.snapshot()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(StadiumVoid)) {
        // Training Pitch Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sx = size.width / PITCH_W
            val sy = size.height / PITCH_H
            // Striped training turf
            val stripes = 12
            val sw = size.width / stripes
            for (i in 0 until stripes) {
                drawRect(if (i % 2 == 0) Color(0xFF1F8F45) else Color(0xFF18783A), Offset(i * sw, 0f), Size(sw + 1f, size.height))
            }
            drawRect(Color.White.copy(0.85f), Offset(8f, 8f), Size(size.width - 16f, size.height - 16f), style = Stroke(3f))
            drawLine(Color.White.copy(0.6f), Offset(size.width / 2f, 8f), Offset(size.width / 2f, size.height - 8f), 2.5f)
            // Right Goal
            drawRect(Color(0x55FFFFFF), Offset((PITCH_W - 2f) * sx, GOAL_TOP * sy), Size(2.4f * sx, (GOAL_BOTTOM - GOAL_TOP) * sy))
            drawRect(Color.White, Offset((PITCH_W - 2f) * sx, GOAL_TOP * sy), Size(2.4f * sx, (GOAL_BOTTOM - GOAL_TOP) * sy), style = Stroke(4f))

            // Drill Targets / Cones
            snap.targets.forEach { t ->
                val col = if (t.hit) PitchEmerald.copy(0.35f) else GoldBright
                drawCircle(col.copy(0.28f), t.radius * sx, Offset(t.x * sx, t.y * sy))
                drawCircle(col, t.radius * sx, Offset(t.x * sx, t.y * sy), style = Stroke(4f))
                if (!t.hit) {
                    drawCircle(ShootCrimson, 10f, Offset(t.x * sx, t.y * sy))
                }
            }

            // Moving GK in Shooting drill
            if (activeDrill == TrainingDrill.SHOOTING) {
                drawCircle(Color(0xFFF59E0B), 16f, Offset((PITCH_W - 4.2f) * sx, snap.gkY * sy))
                drawCircle(Color.White, 16f, Offset((PITCH_W - 4.2f) * sx, snap.gkY * sy), style = Stroke(2.5f))
            }

            // Player
            val px = snap.playerX * sx
            val py = snap.playerY * sy
            drawCircle(GoldPrimary.copy(0.3f), 26f, Offset(px, py))
            drawCircle(Color(0xFFD92638), 16f, Offset(px, py))
            drawCircle(Color.White, 16f, Offset(px, py), style = Stroke(2.5f))
            drawCircle(Color(0xFFE5B58B), 8f, Offset(px, py - 2f))

            // Ball
            drawCircle(Color.White, 10f, Offset(snap.ballX * sx, snap.ballY * sy))
            drawCircle(Color(0xFF0F172A), 10f, Offset(snap.ballX * sx, snap.ballY * sy), style = Stroke(2f))
        }

        // Top Drill Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.clip(CircleShape).background(StadiumVoid.copy(0.75f)).testTag("training_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
                }
                TrainingDrill.entries.forEach { d ->
                    val sel = d == activeDrill
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (sel) GoldPrimary else StadiumNavy.copy(0.85f),
                        modifier = Modifier
                            .border(1.dp, if (sel) GoldBright else StadiumBorder, RoundedCornerShape(10.dp))
                            .clickable { activeDrill = d }
                    ) {
                        Text(
                            d.title.uppercase(),
                            color = if (sel) StadiumVoid else TextPrimary,
                            fontFamily = BarlowCondensedFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(shape = RoundedCornerShape(10.dp), color = StadiumVoid.copy(0.85f)) {
                    Text("SKOR ${snap.score} • STREAK x${snap.streak}", color = GoldBright, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
                Surface(shape = RoundedCornerShape(10.dp), color = PitchEmerald.copy(0.25f), modifier = Modifier.border(1.dp, PitchEmerald, RoundedCornerShape(10.dp))) {
                    Text("${snap.timeLeftSec}s", color = PitchEmerald, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }
        }

        if (snap.finished) {
            Box(modifier = Modifier.fillMaxSize().background(StadiumVoid.copy(0.75f)), contentAlignment = Alignment.Center) {
                Surface(shape = RoundedCornerShape(18.dp), color = StadiumNavy, modifier = Modifier.border(1.5.dp, GoldPrimary, RoundedCornerShape(18.dp))) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("LATIHAN SELESAI!", fontFamily = TekoFontFamily, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = GoldBright)
                        Text("Skor Akhir: ${snap.score}", color = PitchEmerald, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                        Button(onClick = { engine.reset() }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = StadiumVoid), modifier = Modifier.height(48.dp)) {
                            Text("ULANGI LATIHAN", fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        }
                    }
                }
            }
        } else {
            // Controls
            VirtualJoystick(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .navigationBarsPadding()
                    .padding(start = 18.dp, bottom = 14.dp),
                onMoveChanged = { x, y -> moveX = x; moveY = y }
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = StadiumVoid.copy(0.78f),
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 18.dp)
            ) {
                Text(snap.message, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 18.dp, bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                ActionTouchButton("SPRINT", StadiumCyan, 54.dp, "train_sprint", isActiveHighlight = sprinting, onPressChanged = { sprinting = it })
                ActionTouchButton("PASS", PitchEmerald, 62.dp, "train_pass", onTap = { engine.passOrShoot(moveX, moveY, isShot = false) })
                ActionTouchButton("SHOOT", ShootCrimson, 68.dp, "train_shoot", onTap = { engine.passOrShoot(if (moveX == 0f) 1f else moveX, moveY, isShot = true) })
            }
        }
    }
}
