package com.example.ui.match

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LobAmber
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.ShootCrimson
import com.example.ui.theme.StadiumCyan
import com.example.ui.theme.TackleViolet
import kotlin.math.hypot

/**
 * Multi-touch safe Virtual Analog Joystick for crisp 360-degree player movement.
 */
@Composable
fun VirtualJoystick(
    modifier: Modifier = Modifier,
    size: Dp = 132.dp,
    onMoveChanged: (x: Float, y: Float) -> Unit
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var isActive by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(size)
            .testTag("virtual_joystick")
            .pointerInput(Unit) {
                val maxRadius = (this.size.width * 0.36f).coerceAtLeast(1f)
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    isActive = true
                    val center = Offset(this.size.width / 2f, this.size.height / 2f)
                    fun emit(pos: Offset) {
                        val dx = pos.x - center.x
                        val dy = pos.y - center.y
                        val dist = hypot(dx, dy)
                        val clampedDist = dist.coerceAtMost(maxRadius)
                        val nx = if (dist > 1f) (dx / dist) * (clampedDist / maxRadius) else 0f
                        val ny = if (dist > 1f) (dy / dist) * (clampedDist / maxRadius) else 0f
                        knobOffset = Offset(nx * maxRadius, ny * maxRadius)
                        onMoveChanged(nx, ny)
                    }
                    emit(down.position)
                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change != null && change.pressed) {
                            emit(change.position)
                            change.consume()
                        } else {
                            break
                        }
                    } while (true)
                    isActive = false
                    knobOffset = Offset.Zero
                    onMoveChanged(0f, 0f)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val r = this.size.minDimension * 0.44f
            // Translucent outer ring
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x44FFFFFF), Color(0x180B1628))
                ),
                radius = r,
                center = c
            )
            drawCircle(
                color = if (isActive) GoldPrimary.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.38f),
                radius = r,
                center = c,
                style = Stroke(width = 2.5f)
            )
            // Subtle compass ticks
            val tickDist = r * 0.82f
            drawCircle(Color.White.copy(alpha = 0.35f), 3.5f, Offset(c.x, c.y - tickDist))
            drawCircle(Color.White.copy(alpha = 0.35f), 3.5f, Offset(c.x, c.y + tickDist))
            drawCircle(Color.White.copy(alpha = 0.35f), 3.5f, Offset(c.x - tickDist, c.y))
            drawCircle(Color.White.copy(alpha = 0.35f), 3.5f, Offset(c.x + tickDist, c.y))

            // Thumb nub
            val knobPos = c + knobOffset
            drawCircle(
                brush = Brush.radialGradient(
                    if (isActive) listOf(GoldBright, GoldPrimary)
                    else listOf(Color(0xCCFFFFFF), Color(0x8894A3B8))
                ),
                radius = r * 0.38f,
                center = knobPos
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.9f),
                radius = r * 0.38f,
                center = knobPos,
                style = Stroke(2f)
            )
        }
    }
}

/**
 * Tactile multi-touch action button with spring press scale and optional charge arc.
 */
@Composable
fun ActionTouchButton(
    label: String,
    accentColor: Color,
    size: Dp,
    testTag: String,
    chargeProgress: Float = 0f,
    isActiveHighlight: Boolean = false,
    onPressChanged: ((Boolean) -> Unit)? = null,
    onTap: (() -> Unit)? = null
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed || isActiveHighlight) 0.88f else 1f,
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.6f),
        label = "btn_scale"
    )

    Box(
        modifier = Modifier
            .size(size)
            .scale(scale)
            .testTag(testTag)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onPressChanged?.invoke(true)
                    onTap?.invoke()
                    down.consume()
                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) break
                        change.consume()
                    } while (true)
                    pressed = false
                    onPressChanged?.invoke(false)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            accentColor.copy(alpha = if (pressed || isActiveHighlight) 0.92f else 0.72f),
                            accentColor.copy(alpha = if (pressed || isActiveHighlight) 0.72f else 0.42f)
                        )
                    )
                )
                .border(
                    width = if (pressed || isActiveHighlight) 2.5.dp else 1.5.dp,
                    color = if (pressed || isActiveHighlight) Color.White else Color.White.copy(alpha = 0.65f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (size >= 62.dp) 13.sp else 11.sp,
                color = Color.White,
                maxLines = 1
            )
        }

        if (chargeProgress > 0.01f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = GoldBright,
                    startAngle = -90f,
                    sweepAngle = 360f * chargeProgress.coerceIn(0f, 1f),
                    useCenter = false,
                    style = Stroke(width = 6f, cap = StrokeCap.Round)
                )
            }
        }
    }
}

/**
 * Full right-side arcade action pad with all 7 requested controls:
 * PASS, SHOOT, THROUGH, SPRINT, TACKLE, SWITCH, LOB PASS.
 */
@Composable
fun RightActionCluster(
    hasBall: Boolean,
    shootCharge: Float,
    sprinting: Boolean,
    onPass: () -> Unit,
    onThrough: () -> Unit,
    onLob: () -> Unit,
    onShootHoldChanged: (Boolean) -> Unit,
    onSprintHoldChanged: (Boolean) -> Unit,
    onTackle: () -> Unit,
    onSwitch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(end = 6.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Upper arc: SWITCH, LOB, THROUGH
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ActionTouchButton(
                label = "SWITCH",
                accentColor = Color(0xFF334155),
                size = 50.dp,
                testTag = "btn_switch",
                onTap = onSwitch
            )
            ActionTouchButton(
                label = "LOB",
                accentColor = LobAmber,
                size = 50.dp,
                testTag = "btn_lob",
                onTap = onLob
            )
            ActionTouchButton(
                label = "THRU",
                accentColor = StadiumCyan,
                size = 52.dp,
                testTag = "btn_through",
                onTap = onThrough
            )
        }

        // Main arc: TACKLE, SPRINT, PASS, SHOOT
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            ActionTouchButton(
                label = "TACKLE",
                accentColor = TackleViolet,
                size = 52.dp,
                testTag = "btn_tackle",
                isActiveHighlight = !hasBall,
                onTap = onTackle
            )
            ActionTouchButton(
                label = "SPRINT",
                accentColor = if (sprinting) GoldPrimary else Color(0xFF0EA5E9),
                size = 54.dp,
                testTag = "btn_sprint",
                isActiveHighlight = sprinting,
                onPressChanged = onSprintHoldChanged
            )
            ActionTouchButton(
                label = "PASS",
                accentColor = PitchEmerald,
                size = 62.dp,
                testTag = "btn_pass",
                onTap = onPass
            )
            Box(modifier = Modifier.offset(y = (-14).dp)) {
                ActionTouchButton(
                    label = if (hasBall) "SHOOT" else "PRESS",
                    accentColor = ShootCrimson,
                    size = 70.dp,
                    testTag = "btn_shoot",
                    chargeProgress = shootCharge,
                    onPressChanged = onShootHoldChanged
                )
            }
        }
    }
}
