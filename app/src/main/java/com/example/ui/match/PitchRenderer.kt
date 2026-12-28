package com.example.ui.match

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.game.engine.CENTER_CIRCLE_R
import com.example.game.engine.GOAL_AREA_H
import com.example.game.engine.GOAL_AREA_W
import com.example.game.engine.GOAL_BOTTOM
import com.example.game.engine.GOAL_DEPTH
import com.example.game.engine.GOAL_TOP
import com.example.game.engine.MatchHudSnapshot
import com.example.game.engine.MatchPhase
import com.example.game.engine.PENALTY_AREA_H
import com.example.game.engine.PENALTY_AREA_W
import com.example.game.engine.PITCH_H
import com.example.game.engine.PITCH_W
import com.example.game.engine.PlayerAction
import com.example.game.model.KitColors
import com.example.game.monetization.ShopCatalog
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.StadiumCyan
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun MatchPitchCanvas(
    snapshot: MatchHudSnapshot,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val equippedKitOverride = ShopCatalog.getKit(snapshot.equippedKitId).kitOverride
    val equippedBall = ShopCatalog.getBall(snapshot.equippedBallId)
    val homeKit = equippedKitOverride ?: if (snapshot.useAwayKit) snapshot.homeClub.awayKit else snapshot.homeClub.homeKit
    val awayKit = snapshot.awayClub.homeKit

    Canvas(modifier = modifier.fillMaxSize()) {
        val vw = size.width
        val vh = size.height

        // Camera zoom: show generous ~62m horizontal slice so tactics & goal mouth read clearly
        val metersWide = 66f
        val scale = (vw / metersWide).coerceIn(vh / (PITCH_H + 14f), vw / 48f)
        val camX = snapshot.cameraX
        val camY = snapshot.cameraY
        val offsetX = vw * 0.5f - camX * scale
        val offsetY = vh * 0.5f - camY * scale

        // Background stadium concrete bowl
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF0A1220), Color(0xFF101C30), Color(0xFF0A1220))
            )
        )

        withTransform({
            translate(left = offsetX, top = offsetY)
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
        }) {
            drawStadiumBowl(snapshot)
            drawPitchSurface(snapshot)
            drawGoalsAndNets(snapshot)
            drawDugoutBench(snapshot, homeKit, awayKit)
            drawTurfParticles(snapshot)

            val replay = snapshot.replayFrame
            if (replay != null && snapshot.phase == MatchPhase.REPLAY) {
                // Draw slow-mo replay actors
                replay.players.sortedBy { it.y }.forEach { fp ->
                    val kit = if (fp.isHome) homeKit else awayKit
                    drawPlayerFigure(
                        x = fp.x,
                        y = fp.y,
                        facing = fp.facing,
                        stride = fp.stride,
                        action = fp.action,
                        kit = kit,
                        isGk = fp.isGk,
                        number = fp.number,
                        isControlled = false,
                        isPassTarget = false,
                        stamina = 100f,
                        textMeasurer = textMeasurer,
                        worldScale = scale
                    )
                }
                drawBall(replay.ballX, replay.ballY, replay.ballZ, replay.ballRot, 0f, 0f, equippedBall.ballBaseColor, equippedBall.ballAccentColor)
            } else {
                // Draw live referee
                drawReferee(snapshot.refX, snapshot.refY, snapshot.frameTick * 0.08f)

                // Draw live 22 players sorted by Y for natural depth overlap
                snapshot.players.sortedBy { it.y }.forEach { p ->
                    val kit = if (p.isHome) homeKit else awayKit
                    drawPlayerFigure(
                        x = p.x,
                        y = p.y,
                        facing = p.facingAngle,
                        stride = p.stridePhase,
                        action = p.action,
                        kit = kit,
                        isGk = p.isGk,
                        number = p.profile.number,
                        isControlled = p.id == snapshot.controlledPlayerId,
                        isPassTarget = p.id == snapshot.passTargetId,
                        stamina = p.stamina,
                        textMeasurer = textMeasurer,
                        worldScale = scale
                    )
                }

                // Draw ball
                drawBall(
                    x = snapshot.ball.x,
                    y = snapshot.ball.y,
                    z = snapshot.ball.z,
                    rotation = snapshot.ball.rotation,
                    vx = snapshot.ball.vx,
                    vy = snapshot.ball.vy,
                    baseColor = equippedBall.ballBaseColor,
                    accentColor = equippedBall.ballAccentColor
                )
            }

            drawConfetti(snapshot)
        }

        // Crisp screen-space kit numbers centered inside each player jersey
        val replay = snapshot.replayFrame
        if (replay != null && snapshot.phase == MatchPhase.REPLAY) {
            replay.players.forEach { fp ->
                val kit = if (fp.isHome) homeKit else awayKit
                val sx = fp.x * scale + offsetX
                val sy = fp.y * scale + offsetY
                if (sx in -20f..(vw + 20f) && sy in -20f..(vh + 20f)) {
                    drawKitNumber(fp.number, sx, sy, if (fp.isGk) Color.White else kit.numberColor, textMeasurer)
                }
            }
        } else {
            snapshot.players.forEach { p ->
                val kit = if (p.isHome) homeKit else awayKit
                val sx = p.x * scale + offsetX
                val sy = p.y * scale + offsetY
                if (sx in -20f..(vw + 20f) && sy in -20f..(vh + 20f)) {
                    drawKitNumber(p.profile.number, sx, sy, if (p.isGk) Color.White else kit.numberColor, textMeasurer)
                }
            }
        }

        // Stadium atmospheric mood + floodlight vignette overlays
        drawRect(color = snapshot.stadium.moodOverlay)
        drawFloodlightVignette(snapshot.stadium.floodlightColor, vw, vh)

        // Subtle golden flash edge during goal celebration
        if (snapshot.phase == MatchPhase.GOAL_CELEBRATION) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, GoldPrimary.copy(alpha = 0.24f)),
                    center = Offset(vw * 0.5f, vh * 0.5f),
                    radius = vw * 0.65f
                )
            )
        }
    }
}

private fun DrawScope.drawStadiumBowl(snapshot: MatchHudSnapshot) {
    val st = snapshot.stadium
    // Outer track apron
    drawRect(
        color = st.trackColor,
        topLeft = Offset(-7f, -6f),
        size = Size(PITCH_W + 14f, PITCH_H + 12f)
    )

    // Tiered spectator stands around the pitch
    val standDepth = 11f
    val standColor = Color(0xFF162135)
    // Top stand
    drawRect(standColor, Offset(-16f, -6f - standDepth), Size(PITCH_W + 32f, standDepth))
    // Bottom stand
    drawRect(standColor, Offset(-16f, PITCH_H + 6f), Size(PITCH_W + 32f, standDepth))
    // Left stand
    drawRect(standColor, Offset(-7f - standDepth, -6f), Size(standDepth, PITCH_H + 12f))
    // Right stand
    drawRect(standColor, Offset(PITCH_W + 7f, -6f), Size(standDepth, PITCH_H + 12f))

    // Animated roaring crowd dots
    val animWave = snapshot.frameTick * 0.14f
    val bounceAmp = 0.18f + snapshot.crowdExcitement * 0.45f
    val c1 = snapshot.homeClub.crowdPrimary
    val c2 = snapshot.homeClub.crowdSecondary
    val c3 = snapshot.awayClub.crowdPrimary
    val c4 = Color(0xFFCBD5E1)

    for (row in 0..3) {
        val yTop = -8.2f - row * 2.2f
        val yBot = PITCH_H + 8.0f + row * 2.2f
        var x = -6f
        var idx = row * 17
        while (x < PITCH_W + 6f) {
            val bob = sin(animWave + idx * 0.7f) * bounceAmp
            val col = when ((idx + row) % 4) {
                0 -> if (x < PITCH_W * 0.7f) c1 else c3
                1 -> if (x < PITCH_W * 0.7f) c2 else c4
                2 -> c4.copy(alpha = 0.75f)
                else -> Color(0xFF334155)
            }
            drawCircle(col, radius = 0.62f, center = Offset(x, yTop + bob))
            drawCircle(col, radius = 0.62f, center = Offset(x, yBot - bob))
            x += 2.3f
            idx++
        }
    }

    // Perimeter LED advertising boards (flashing gold during celebration!)
    val ledColorA = if (snapshot.phase == MatchPhase.GOAL_CELEBRATION && (snapshot.frameTick / 6L) % 2L == 0L) GoldBright else st.ledPrimary
    val ledColorB = st.ledSecondary
    for (i in 0..20) {
        val segW = PITCH_W / 21f
        val c = if (i % 2 == 0) ledColorA else ledColorB
        drawRect(c, Offset(i * segW, -3.1f), Size(segW - 0.15f, 0.75f))
        drawRect(c, Offset(i * segW, PITCH_H + 2.35f), Size(segW - 0.15f, 0.75f))
    }
}

private fun DrawScope.drawPitchSurface(snapshot: MatchHudSnapshot) {
    val st = snapshot.stadium
    // Outer grass runoff
    drawRect(st.grassDark.copy(alpha = 0.9f), Offset(-2.6f, -2.2f), Size(PITCH_W + 5.2f, PITCH_H + 4.4f))

    // HD mowed grass stripes (14 crisp stripes)
    val stripes = 14
    val stripeW = PITCH_W / stripes
    for (i in 0 until stripes) {
        val col = if (i % 2 == 0) st.grassLight else st.grassDark
        drawRect(col, Offset(i * stripeW, 0f), Size(stripeW + 0.04f, PITCH_H))
    }

    // Subtle cross-cut grass sheen for HD depth
    for (j in 0 until 6) {
        val stripeH = PITCH_H / 6f
        if (j % 2 == 0) {
            drawRect(Color.White.copy(alpha = 0.03f), Offset(0f, j * stripeH), Size(PITCH_W, stripeH))
        }
    }

    val lineCol = Color.White.copy(alpha = 0.92f)
    val lineStroke = Stroke(width = 0.28f)

    // Touchlines & Goal lines
    drawRect(lineCol, Offset.Zero, Size(PITCH_W, PITCH_H), style = lineStroke)

    // Halfway line & Center circle & spot
    drawLine(lineCol, Offset(PITCH_W * 0.5f, 0f), Offset(PITCH_W * 0.5f, PITCH_H), strokeWidth = 0.28f)
    drawCircle(lineCol, radius = CENTER_CIRCLE_R, center = Offset(PITCH_W * 0.5f, PITCH_H * 0.5f), style = lineStroke)
    drawCircle(lineCol, radius = 0.52f, center = Offset(PITCH_W * 0.5f, PITCH_H * 0.5f))

    // Penalty areas
    val paTop = (PITCH_H - PENALTY_AREA_H) * 0.5f
    drawRect(lineCol, Offset(0f, paTop), Size(PENALTY_AREA_W, PENALTY_AREA_H), style = lineStroke)
    drawRect(lineCol, Offset(PITCH_W - PENALTY_AREA_W, paTop), Size(PENALTY_AREA_W, PENALTY_AREA_H), style = lineStroke)

    // Goal areas (6-yard box)
    val gaTop = (PITCH_H - GOAL_AREA_H) * 0.5f
    drawRect(lineCol, Offset(0f, gaTop), Size(GOAL_AREA_W, GOAL_AREA_H), style = lineStroke)
    drawRect(lineCol, Offset(PITCH_W - GOAL_AREA_W, gaTop), Size(GOAL_AREA_W, GOAL_AREA_H), style = lineStroke)

    // Penalty spots & arcs
    drawCircle(lineCol, 0.42f, Offset(11f, PITCH_H * 0.5f))
    drawCircle(lineCol, 0.42f, Offset(PITCH_W - 11f, PITCH_H * 0.5f))

    drawArc(
        color = lineCol, startAngle = -52f, sweepAngle = 104f, useCenter = false,
        topLeft = Offset(11f - 9.15f, PITCH_H * 0.5f - 9.15f), size = Size(18.3f, 18.3f), style = lineStroke
    )
    drawArc(
        color = lineCol, startAngle = 128f, sweepAngle = 104f, useCenter = false,
        topLeft = Offset(PITCH_W - 11f - 9.15f, PITCH_H * 0.5f - 9.15f), size = Size(18.3f, 18.3f), style = lineStroke
    )

    // Corner arcs & fluttering flags
    val rCorner = 1.6f
    drawArc(lineCol, 0f, 90f, false, Offset(-rCorner, -rCorner), Size(rCorner * 2, rCorner * 2), style = lineStroke)
    drawArc(lineCol, 90f, 90f, false, Offset(PITCH_W - rCorner, -rCorner), Size(rCorner * 2, rCorner * 2), style = lineStroke)
    drawArc(lineCol, 270f, 90f, false, Offset(-rCorner, PITCH_H - rCorner), Size(rCorner * 2, rCorner * 2), style = lineStroke)
    drawArc(lineCol, 180f, 90f, false, Offset(PITCH_W - rCorner, PITCH_H - rCorner), Size(rCorner * 2, rCorner * 2), style = lineStroke)

    val flutter = sin(snapshot.frameTick * 0.2f) * 0.25f
    listOf(Offset(0f, 0f), Offset(PITCH_W, 0f), Offset(0f, PITCH_H), Offset(PITCH_W, PITCH_H)).forEach { corner ->
        drawCircle(GoldPrimary, 0.35f, corner)
        drawLine(GoldBright, corner, Offset(corner.x + 1.0f, corner.y - 0.8f + flutter), strokeWidth = 0.22f)
    }
}

private fun DrawScope.drawGoalsAndNets(snapshot: MatchHudSnapshot) {
    val shakeL = sin(snapshot.frameTick * 0.9f) * snapshot.netShakeLeft * 0.65f
    val shakeR = sin(snapshot.frameTick * 0.9f) * snapshot.netShakeRight * 0.65f
    val netCol = Color.White.copy(alpha = 0.5f)

    // Left goal net
    drawRect(Color(0x44FFFFFF), Offset(-GOAL_DEPTH + shakeL, GOAL_TOP), Size(GOAL_DEPTH, GOAL_BOTTOM - GOAL_TOP))
    var ny = GOAL_TOP
    while (ny <= GOAL_BOTTOM) {
        drawLine(netCol, Offset(-GOAL_DEPTH + shakeL, ny), Offset(0f, ny), strokeWidth = 0.12f)
        ny += 1.2f
    }
    var nx = -GOAL_DEPTH + shakeL
    while (nx <= 0f) {
        drawLine(netCol, Offset(nx, GOAL_TOP), Offset(nx, GOAL_BOTTOM), strokeWidth = 0.12f)
        nx += 1.0f
    }
    // Left posts & crossbar
    drawLine(Color.White, Offset(0f, GOAL_TOP), Offset(-GOAL_DEPTH + shakeL, GOAL_TOP), strokeWidth = 0.35f)
    drawLine(Color.White, Offset(0f, GOAL_BOTTOM), Offset(-GOAL_DEPTH + shakeL, GOAL_BOTTOM), strokeWidth = 0.35f)
    drawLine(Color.White, Offset(-GOAL_DEPTH + shakeL, GOAL_TOP), Offset(-GOAL_DEPTH + shakeL, GOAL_BOTTOM), strokeWidth = 0.35f)
    drawCircle(Color.White, 0.45f, Offset(0f, GOAL_TOP))
    drawCircle(Color.White, 0.45f, Offset(0f, GOAL_BOTTOM))

    // Right goal net
    drawRect(Color(0x44FFFFFF), Offset(PITCH_W, GOAL_TOP), Size(GOAL_DEPTH + shakeR, GOAL_BOTTOM - GOAL_TOP))
    ny = GOAL_TOP
    while (ny <= GOAL_BOTTOM) {
        drawLine(netCol, Offset(PITCH_W, ny), Offset(PITCH_W + GOAL_DEPTH + shakeR, ny), strokeWidth = 0.12f)
        ny += 1.2f
    }
    nx = PITCH_W
    while (nx <= PITCH_W + GOAL_DEPTH + shakeR) {
        drawLine(netCol, Offset(nx, GOAL_TOP), Offset(nx, GOAL_BOTTOM), strokeWidth = 0.12f)
        nx += 1.0f
    }
    // Right posts & crossbar
    drawLine(Color.White, Offset(PITCH_W, GOAL_TOP), Offset(PITCH_W + GOAL_DEPTH + shakeR, GOAL_TOP), strokeWidth = 0.35f)
    drawLine(Color.White, Offset(PITCH_W, GOAL_BOTTOM), Offset(PITCH_W + GOAL_DEPTH + shakeR, GOAL_BOTTOM), strokeWidth = 0.35f)
    drawLine(Color.White, Offset(PITCH_W + GOAL_DEPTH + shakeR, GOAL_TOP), Offset(PITCH_W + GOAL_DEPTH + shakeR, GOAL_BOTTOM), strokeWidth = 0.35f)
    drawCircle(Color.White, 0.45f, Offset(PITCH_W, GOAL_TOP))
    drawCircle(Color.White, 0.45f, Offset(PITCH_W, GOAL_BOTTOM))
}

private fun DrawScope.drawDugoutBench(
    snapshot: MatchHudSnapshot,
    homeKit: KitColors,
    awayKit: KitColors
) {
    // Home bench dugout (top left of halfway)
    drawRoundRect(
        color = Color(0xCC0F172A),
        topLeft = Offset(PITCH_W * 0.33f, -2.5f),
        size = Size(9.5f, 1.8f),
        cornerRadius = CornerRadius(0.4f, 0.4f)
    )
    snapshot.benchHome.take(3).forEachIndexed { i, _ ->
        drawCircle(homeKit.primary, 0.55f, Offset(PITCH_W * 0.35f + i * 2.4f, -1.6f))
        drawCircle(Color(0xFFDDAA88), 0.32f, Offset(PITCH_W * 0.35f + i * 2.4f, -1.85f))
    }

    // Away bench dugout (top right of halfway)
    drawRoundRect(
        color = Color(0xCC0F172A),
        topLeft = Offset(PITCH_W * 0.58f, -2.5f),
        size = Size(9.5f, 1.8f),
        cornerRadius = CornerRadius(0.4f, 0.4f)
    )
    snapshot.benchAway.take(3).forEachIndexed { i, _ ->
        drawCircle(awayKit.primary, 0.55f, Offset(PITCH_W * 0.60f + i * 2.4f, -1.6f))
        drawCircle(Color(0xFFD29E76), 0.32f, Offset(PITCH_W * 0.60f + i * 2.4f, -1.85f))
    }
}

private fun DrawScope.drawReferee(x: Float, y: Float, stride: Float) {
    drawOval(Color(0x55000000), Offset(x - 0.9f, y + 0.35f), Size(1.8f, 0.85f))
    val legSwing = sin(stride) * 0.35f
    drawCircle(Color(0xFF111827), 0.32f, Offset(x - 0.35f, y + 0.45f + legSwing))
    drawCircle(Color(0xFF111827), 0.32f, Offset(x + 0.35f, y + 0.45f - legSwing))
    drawCircle(Color(0xFFFACC15), 0.92f, Offset(x, y))
    drawCircle(Color(0xFF111827), 0.92f, Offset(x, y), style = Stroke(0.14f))
    drawCircle(Color(0xFFCF9E7B), 0.52f, Offset(x, y - 0.25f))
}

private fun DrawScope.drawPlayerFigure(
    x: Float,
    y: Float,
    facing: Float,
    stride: Float,
    action: PlayerAction,
    kit: KitColors,
    isGk: Boolean,
    number: Int,
    isControlled: Boolean,
    isPassTarget: Boolean,
    stamina: Float,
    textMeasurer: TextMeasurer,
    worldScale: Float
) {
    // Active controlled player ring + stamina arc
    if (isControlled) {
        drawCircle(
            color = GoldPrimary.copy(alpha = 0.24f),
            radius = 2.05f,
            center = Offset(x, y)
        )
        drawCircle(
            color = GoldPrimary.copy(alpha = 0.85f),
            radius = 1.95f,
            center = Offset(x, y),
            style = Stroke(width = 0.22f)
        )
        // Stamina arc around feet
        val staminaColor = when {
            stamina > 50f -> PitchEmerald
            stamina > 25f -> GoldPrimary
            else -> Color(0xFFFF4757)
        }
        drawArc(
            color = staminaColor,
            startAngle = -90f,
            sweepAngle = 360f * (stamina / 100f).coerceIn(0f, 1f),
            useCenter = false,
            topLeft = Offset(x - 2.3f, y - 2.3f),
            size = Size(4.6f, 4.6f),
            style = Stroke(width = 0.18f)
        )
        // Overhead pointer triangle
        val pointer = Path().apply {
            moveTo(x, y - 2.6f)
            lineTo(x - 0.65f, y - 3.6f)
            lineTo(x + 0.65f, y - 3.6f)
            close()
        }
        drawPath(pointer, GoldBright)
    } else if (isPassTarget) {
        drawCircle(
            color = StadiumCyan.copy(alpha = 0.8f),
            radius = 1.85f,
            center = Offset(x, y),
            style = Stroke(width = 0.20f)
        )
    }

    // Ground shadow
    val isDiving = action == PlayerAction.DIVE_LEFT || action == PlayerAction.DIVE_RIGHT
    drawOval(
        color = Color(0x66000000),
        topLeft = Offset(x - (if (isDiving) 1.8f else 1.05f), y + 0.35f),
        size = Size(if (isDiving) 3.6f else 2.1f, 0.9f)
    )

    val jerseyCol = if (isGk) kit.gkPrimary else kit.primary
    val accentCol = if (isGk) kit.gkSecondary else kit.secondary
    val facingDeg = (facing * 180f / PI.toFloat())

    rotate(degrees = facingDeg, pivot = Offset(x, y)) {
        val legSwing = sin(stride) * 0.45f
        val armSwing = cos(stride) * 0.32f
        val celebrateRaise = if (action == PlayerAction.CELEBRATE) 0.55f else 0f
        val stretchX = if (action == PlayerAction.TACKLE || isDiving) 0.9f else 0f

        // Boots / animated legs
        drawCircle(Color(0xFF0F172A), 0.34f, Offset(x - 0.3f + legSwing + stretchX, y - 0.48f))
        drawCircle(Color(0xFF0F172A), 0.34f, Offset(x - 0.3f - legSwing + stretchX, y + 0.48f))

        // Arms / sleeves
        drawCircle(jerseyCol, 0.38f, Offset(x + armSwing + celebrateRaise, y - 1.02f))
        drawCircle(jerseyCol, 0.38f, Offset(x - armSwing + celebrateRaise, y + 1.02f))

        // Torso jersey body
        drawOval(
            color = jerseyCol,
            topLeft = Offset(x - 0.88f, y - 1.0f),
            size = Size(1.76f + stretchX * 0.6f, 2.0f)
        )
        if (kit.striped && !isGk) {
            drawRect(accentCol, Offset(x - 0.72f, y - 0.25f), Size(1.44f, 0.5f))
        } else {
            drawArc(
                color = accentCol, startAngle = 120f, sweepAngle = 120f, useCenter = false,
                topLeft = Offset(x - 0.86f, y - 0.98f), size = Size(1.72f, 1.96f), style = Stroke(0.24f)
            )
        }
        drawOval(
            color = Color(0x55000000),
            topLeft = Offset(x - 0.88f, y - 1.0f),
            size = Size(1.76f + stretchX * 0.6f, 2.0f),
            style = Stroke(0.11f)
        )

        // Head
        val skinCol = if ((number % 3) == 0) Color(0xFF8D5524) else if ((number % 2) == 0) Color(0xFFD9A077) else Color(0xFFE8BE9E)
        drawCircle(skinCol, 0.56f, Offset(x + 0.28f, y))
        // Hair cap on back of head
        drawArc(
            color = if ((number % 4) == 0) Color(0xFF1F2937) else Color(0xFF3E2723),
            startAngle = 95f,
            sweepAngle = 170f,
            useCenter = true,
            topLeft = Offset(x - 0.28f, y - 0.56f),
            size = Size(1.12f, 1.12f)
        )
    }
}

private fun DrawScope.drawKitNumber(
    number: Int,
    screenX: Float,
    screenY: Float,
    color: Color,
    textMeasurer: TextMeasurer
) {
    val label = number.toString()
    val measured = textMeasurer.measure(
        text = label,
        style = TextStyle(
            color = color.copy(alpha = 0.92f),
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Black
        )
    )
    drawText(
        textLayoutResult = measured,
        topLeft = Offset(
            screenX - measured.size.width * 0.5f,
            screenY - measured.size.height * 0.5f
        )
    )
}

private fun DrawScope.drawBall(
    x: Float,
    y: Float,
    z: Float,
    rotation: Float,
    vx: Float,
    vy: Float,
    baseColor: Color = Color.White,
    accentColor: Color = Color(0xFF1E293B)
) {
    val speed = hypot(vx, vy)
    if (speed > 20f) {
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, baseColor.copy(alpha = 0.58f)),
                start = Offset(x - vx * 0.09f, y - z * 0.55f - vy * 0.09f),
                end = Offset(x, y - z * 0.55f)
            ),
            start = Offset(x - vx * 0.09f, y - z * 0.55f - vy * 0.09f),
            end = Offset(x, y - z * 0.55f),
            strokeWidth = 0.72f
        )
    }

    val shadowScale = (1f - z * 0.08f).coerceIn(0.45f, 1.0f)
    drawOval(
        color = Color(0x70000000),
        topLeft = Offset(x - 0.55f * shadowScale, y - 0.25f * shadowScale + 0.22f),
        size = Size(1.1f * shadowScale, 0.58f * shadowScale)
    )

    val visualY = y - z * 0.65f
    val r = 0.55f + (z * 0.05f).coerceAtMost(0.28f)
    drawCircle(baseColor, radius = r, center = Offset(x, visualY))
    rotate(degrees = (rotation * 50f) % 360f, pivot = Offset(x, visualY)) {
        drawCircle(accentColor, r * 0.34f, Offset(x, visualY))
        drawCircle(accentColor, r * 0.22f, Offset(x + r * 0.52f, visualY))
        drawCircle(accentColor, r * 0.22f, Offset(x - r * 0.52f, visualY))
    }
    drawCircle(Color(0xAA0F172A), radius = r, center = Offset(x, visualY), style = Stroke(0.10f))
}

private fun DrawScope.drawTurfParticles(snapshot: MatchHudSnapshot) {
    snapshot.turfParticles.forEach { t ->
        drawCircle(
            color = Color(0xFF4ADE80).copy(alpha = (t.life / 0.42f).coerceIn(0f, 0.8f)),
            radius = 0.24f,
            center = Offset(t.x, t.y)
        )
    }
}

private fun DrawScope.drawConfetti(snapshot: MatchHudSnapshot) {
    val palette = listOf(GoldBright, Color(0xFFFF4757), Color(0xFF38BDF8), PitchEmerald)
    snapshot.confetti.forEach { c ->
        drawRect(
            color = palette[c.colorIndex % palette.size].copy(alpha = (c.life / 1.4f).coerceIn(0f, 1f)),
            topLeft = Offset(c.x, c.y),
            size = Size(c.size * 0.16f, c.size * 0.10f)
        )
    }
}

private fun DrawScope.drawFloodlightVignette(floodlight: Color, w: Float, h: Float) {
    // Corner floodlight glows
    drawCircle(
        brush = Brush.radialGradient(
            listOf(floodlight.copy(alpha = 0.16f), Color.Transparent),
            center = Offset(0f, 0f),
            radius = w * 0.35f
        ),
        radius = w * 0.35f,
        center = Offset(0f, 0f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            listOf(floodlight.copy(alpha = 0.16f), Color.Transparent),
            center = Offset(w, 0f),
            radius = w * 0.35f
        ),
        radius = w * 0.35f,
        center = Offset(w, 0f)
    )
    // Gentle edge vignette
    drawRect(
        brush = Brush.radialGradient(
            listOf(Color.Transparent, Color(0x45030712)),
            center = Offset(w * 0.5f, h * 0.5f),
            radius = w * 0.68f
        )
    )
}
