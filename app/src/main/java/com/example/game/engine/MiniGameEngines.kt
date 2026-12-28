package com.example.game.engine

import com.example.game.audio.SoundEngine
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Interactive Penalty Shootout simulation (Best of 5 + Sudden Death).
 * Player alternates between aiming/shooting penalties and diving as goalkeeper to save AI kicks!
 */
enum class PenaltyTurn {
    USER_AIM,
    SHOT_FLIGHT,
    USER_KEEP_AIM,
    AI_SHOT_FLIGHT,
    ROUND_FEEDBACK,
    FINISHED
}

data class PenaltySnapshot(
    val turn: PenaltyTurn,
    val round: Int,
    val homeScore: Int,
    val awayScore: Int,
    val homeHistory: List<Boolean>, // true = goal, false = miss/save
    val awayHistory: List<Boolean>,
    val aimX: Float, // -1f (left post) .. +1f (right post)
    val aimY: Float, // 0f (top bar) .. 1f (ground)
    val power: Float, // 0.3..1.0
    val ballX: Float, // normalized view coordinates
    val ballY: Float,
    val ballScale: Float,
    val gkX: Float, // -1f..1f
    val gkDive: Float, // -1 left, 0 stand, +1 right
    val message: String,
    val userWon: Boolean?
)

class PenaltyEngine(private val soundEngine: SoundEngine) {
    private var turn: PenaltyTurn = PenaltyTurn.USER_AIM
    private var round: Int = 1
    private var homeScore: Int = 0
    private var awayScore: Int = 0
    private val homeHistory = mutableListOf<Boolean>()
    private val awayHistory = mutableListOf<Boolean>()

    private var aimX: Float = 0f
    private var aimY: Float = 0.42f
    private var power: Float = 0.68f

    private var shotProgress: Float = 0f
    private var targetX: Float = 0f
    private var targetY: Float = 0.5f
    private var gkX: Float = 0f
    private var gkTargetX: Float = 0f
    private var gkDive: Float = 0f

    private var feedbackTimer: Float = 0f
    private var nextTurnAfterFeedback: PenaltyTurn = PenaltyTurn.USER_KEEP_AIM
    private var message: String = "Pilih arah & tekan TENDANG!"
    private var userWon: Boolean? = null

    fun setAim(nx: Float, ny: Float) {
        if (turn == PenaltyTurn.USER_AIM || turn == PenaltyTurn.USER_KEEP_AIM) {
            aimX = nx.coerceIn(-0.98f, 0.98f)
            aimY = ny.coerceIn(0.08f, 0.95f)
        }
    }

    fun adjustPower(delta: Float) {
        power = (power + delta).coerceIn(0.35f, 1.0f)
    }

    fun setPower(value: Float) {
        power = value.coerceIn(0.35f, 1.0f)
    }

    fun shootUserPenalty() {
        if (turn != PenaltyTurn.USER_AIM) return
        val jitter = (power - 0.65f).coerceAtLeast(0f) * 0.25f
        targetX = (aimX + (Random.nextFloat() - 0.5f) * jitter).coerceIn(-1.12f, 1.12f)
        targetY = (aimY + (Random.nextFloat() - 0.5f) * jitter * 0.5f).coerceIn(-0.08f, 0.96f)
        // AI goalkeeper guesses a side with reasonable chance
        gkTargetX = when (Random.nextInt(3)) {
            0 -> -0.68f
            1 -> 0f
            else -> 0.68f
        }
        shotProgress = 0f
        gkX = 0f
        gkDive = 0f
        turn = PenaltyTurn.SHOT_FLIGHT
        soundEngine.playKick(power)
        message = "Bola meluncur ke gawang!"
    }

    fun diveKeeper(directionX: Float) {
        if (turn != PenaltyTurn.USER_KEEP_AIM) return
        gkTargetX = directionX.coerceIn(-0.85f, 0.85f)
        targetX = when (Random.nextInt(5)) {
            0 -> -0.78f
            1 -> -0.45f
            2 -> 0.0f
            3 -> 0.45f
            else -> 0.78f
        }
        targetY = Random.nextFloat() * 0.65f + 0.18f
        shotProgress = 0f
        gkX = 0f
        gkDive = 0f
        turn = PenaltyTurn.AI_SHOT_FLIGHT
        soundEngine.playKick(0.8f)
        message = "Lawan menendang penalti!"
    }

    fun step(rawDt: Float) {
        val dt = rawDt.coerceIn(0.001f, 0.05f)
        when (turn) {
            PenaltyTurn.SHOT_FLIGHT, PenaltyTurn.AI_SHOT_FLIGHT -> {
                val isUserShot = turn == PenaltyTurn.SHOT_FLIGHT
                shotProgress += dt * (1.25f + power * 0.55f)
                gkX += (gkTargetX - gkX) * (dt * 7.5f).coerceAtMost(1f)
                gkDive = (gkTargetX * 1.15f).coerceIn(-1f, 1f)

                if (shotProgress >= 1f) {
                    shotProgress = 1f
                    val missedWide = abs(targetX) > 0.96f || targetY < 0.02f
                    val saved = !missedWide && abs(gkTargetX - targetX) < 0.34f
                    val scored = !missedWide && !saved

                    if (isUserShot) {
                        homeHistory.add(scored)
                        if (scored) {
                            homeScore++
                            soundEngine.playGoalRoar()
                            message = "GOOOOL! Eksekusi penalti sempurna!"
                        } else if (saved) {
                            soundEngine.playSave()
                            message = "DITEPIS! Kiper lawan membaca arahmu!"
                        } else {
                            soundEngine.playPostHit()
                            message = "MELESET! Bola membentur tiang/keluar!"
                        }
                        nextTurnAfterFeedback = PenaltyTurn.USER_KEEP_AIM
                    } else {
                        awayHistory.add(scored)
                        if (scored) {
                            awayScore++
                            soundEngine.playWhistle(false)
                            message = "Lawan mencetak gol penalti!"
                        } else {
                            soundEngine.playSave()
                            message = "PENYELAMATAN! Kamu menepis tendangan!"
                        }
                        round++
                        nextTurnAfterFeedback = PenaltyTurn.USER_AIM
                    }

                    // Check finish condition after both teams took same kicks
                    if (!isUserShot && checkWinner() != null) {
                        userWon = checkWinner()
                        nextTurnAfterFeedback = PenaltyTurn.FINISHED
                    } else if (isUserShot && homeHistory.size <= 5 && awayHistory.size < 5) {
                        val remainingAway = 5 - awayHistory.size
                        val remainingHome = 5 - homeHistory.size
                        if (homeScore > awayScore + remainingAway || awayScore > homeScore + remainingHome) {
                            userWon = homeScore > awayScore
                            nextTurnAfterFeedback = PenaltyTurn.FINISHED
                        }
                    }

                    feedbackTimer = 1.6f
                    turn = PenaltyTurn.ROUND_FEEDBACK
                }
            }

            PenaltyTurn.ROUND_FEEDBACK -> {
                feedbackTimer -= dt
                if (feedbackTimer <= 0f) {
                    if (nextTurnAfterFeedback == PenaltyTurn.FINISHED) {
                        turn = PenaltyTurn.FINISHED
                        soundEngine.playDoubleWhistle()
                        message = if (userWon == true) "JUARA ADU PENALTI!" else "KALAH ADU PENALTI"
                    } else {
                        turn = nextTurnAfterFeedback
                        shotProgress = 0f
                        gkX = 0f
                        gkDive = 0f
                        message = if (turn == PenaltyTurn.USER_AIM) {
                            "Pilih arah & tekan TENDANG!"
                        } else {
                            "Pilih sisi lompatan KIPER!"
                        }
                    }
                }
            }
            else -> Unit
        }
    }

    private fun checkWinner(): Boolean? {
        if (homeHistory.size < 5 || awayHistory.size < 5) {
            if (homeHistory.size == awayHistory.size) {
                val rem = 5 - homeHistory.size
                if (homeScore > awayScore + rem) return true
                if (awayScore > homeScore + rem) return false
            }
            return null
        }
        return if (homeScore != awayScore) homeScore > awayScore else null
    }

    fun reset() {
        turn = PenaltyTurn.USER_AIM
        round = 1
        homeScore = 0
        awayScore = 0
        homeHistory.clear()
        awayHistory.clear()
        aimX = 0f
        aimY = 0.42f
        power = 0.68f
        shotProgress = 0f
        gkX = 0f
        gkDive = 0f
        userWon = null
        message = "Pilih arah & tekan TENDANG!"
    }

    fun snapshot(): PenaltySnapshot {
        val bx = targetX * shotProgress
        val by = 1.15f + (targetY - 1.15f) * shotProgress - sin(shotProgress * Math.PI.toFloat()) * 0.12f
        val bScale = (1.0f - shotProgress * 0.56f).coerceIn(0.4f, 1.0f)
        return PenaltySnapshot(
            turn = turn,
            round = round,
            homeScore = homeScore,
            awayScore = awayScore,
            homeHistory = homeHistory.toList(),
            awayHistory = awayHistory.toList(),
            aimX = aimX,
            aimY = aimY,
            power = power,
            ballX = if (turn == PenaltyTurn.SHOT_FLIGHT || turn == PenaltyTurn.AI_SHOT_FLIGHT || turn == PenaltyTurn.ROUND_FEEDBACK) bx else 0f,
            ballY = if (turn == PenaltyTurn.SHOT_FLIGHT || turn == PenaltyTurn.AI_SHOT_FLIGHT || turn == PenaltyTurn.ROUND_FEEDBACK) by else 1.15f,
            ballScale = bScale,
            gkX = gkX,
            gkDive = gkDive,
            message = message,
            userWon = userWon
        )
    }
}

/**
 * Interactive Training Drill Engine (Dribbling Cones, Passing Targets, Shooting Target Rings).
 */
data class TrainingTarget(
    val x: Float,
    val y: Float,
    val radius: Float,
    val hit: Boolean = false
)

data class TrainingSnapshot(
    val drillName: String,
    val score: Int,
    val streak: Int,
    val timeLeftSec: Int,
    val playerX: Float,
    val playerY: Float,
    val playerFacing: Float,
    val stridePhase: Float,
    val ballX: Float,
    val ballY: Float,
    val gkY: Float,
    val targets: List<TrainingTarget>,
    val message: String,
    val finished: Boolean
)

class TrainingEngine(
    val drillType: String,
    private val soundEngine: SoundEngine
) {
    private var px = 20f
    private var py = 34f
    private var facing = 0f
    private var stride = 0f

    private var bx = 22f
    private var by = 34f
    private var bvx = 0f
    private var bvy = 0f
    private var hasBall = true

    private var gkY = 34f
    private var gkDir = 1f

    private var score = 0
    private var streak = 0
    private var timeLeft = 45f
    private var message = "Giring & selesaikan target latihan!"
    private var finished = false
    private val targets = mutableListOf<TrainingTarget>()

    init {
        resetTargets()
    }

    private fun resetTargets() {
        targets.clear()
        when (drillType) {
            "DRIBBLING" -> {
                listOf(34f to 22f, 48f to 44f, 62f to 22f, 76f to 42f, 92f to 34f).forEach { (x, y) ->
                    targets.add(TrainingTarget(x, y, 3.8f))
                }
                message = "Giring bola melewati semua zona kerucut!"
            }
            "PASSING" -> {
                listOf(50f to 16f, 64f to 34f, 52f to 52f, 76f to 20f, 78f to 48f).forEach { (x, y) ->
                    targets.add(TrainingTarget(x, y, 4.4f))
                }
                message = "Tekan PASS untuk mengenai target rekan!"
            }
            else -> {
                targets.add(TrainingTarget(102f, 29.5f, 3.0f))
                targets.add(TrainingTarget(102f, 38.5f, 3.0f))
                px = 76f
                py = 34f
                bx = 78f
                by = 34f
                message = "Tekan SHOOT ke sudut target gawang!"
            }
        }
    }

    fun passOrShoot(aimX: Float, aimY: Float, isShot: Boolean) {
        if (finished || !hasBall) return
        val dirX = if (hypot(aimX, aimY) > 0.1f) aimX / hypot(aimX, aimY) else cos(facing)
        val dirY = if (hypot(aimX, aimY) > 0.1f) aimY / hypot(aimX, aimY) else sin(facing)
        val spd = if (isShot) 34f else 24f
        hasBall = false
        bvx = dirX * spd
        bvy = dirY * spd
        soundEngine.playKick(if (isShot) 0.85f else 0.45f)
    }

    fun reset() {
        px = if (drillType == "SHOOTING") 76f else 20f
        py = 34f
        bx = px + 2f
        by = py
        bvx = 0f
        bvy = 0f
        hasBall = true
        score = 0
        streak = 0
        timeLeft = 45f
        finished = false
        resetTargets()
    }

    fun step(rawDt: Float, moveX: Float, moveY: Float, sprinting: Boolean) {
        if (finished) return
        val dt = rawDt.coerceIn(0.001f, 0.05f)
        timeLeft -= dt
        if (timeLeft <= 0f) {
            timeLeft = 0f
            finished = true
            soundEngine.playDoubleWhistle()
            message = "Latihan Selesai! Skor: $score"
            return
        }

        val mag = hypot(moveX, moveY)
        val speed = if (sprinting) 17.5f else 12.0f
        if (mag > 0.1f) {
            val nx = moveX / mag
            val ny = moveY / mag
            px = (px + nx * speed * dt).coerceIn(6f, 99f)
            py = (py + ny * speed * dt).coerceIn(6f, 62f)
            facing = kotlin.math.atan2(ny, nx)
            stride += dt * speed * 0.9f
        }

        // Moving goalkeeper for shooting drill
        gkY += gkDir * dt * 7.2f
        if (gkY > GOAL_BOTTOM - 1.5f) gkDir = -1f
        if (gkY < GOAL_TOP + 1.5f) gkDir = 1f

        if (hasBall) {
            bx = px + cos(facing) * 1.8f
            by = py + sin(facing) * 1.8f
        } else {
            bx += bvx * dt
            by += bvy * dt
            bvx *= 0.96f
            bvy *= 0.96f

            // Reset ball to player if stopped or out
            if (bx > 104f || bx < 1f || by < 1f || by > 67f || hypot(bvx, bvy) < 2.2f) {
                if (drillType == "SHOOTING" && bx > 100f && by in GOAL_TOP..GOAL_BOTTOM && abs(by - gkY) > 2.2f) {
                    score += 100
                    streak++
                    soundEngine.playGoalRoar()
                    message = "GOOOOL LATIHAN! (+100)"
                }
                hasBall = true
                bx = px + 2f
                by = py
                bvx = 0f
                bvy = 0f
            }
        }

        // Check targets
        targets.forEachIndexed { i, t ->
            if (!t.hit && hypot(bx - t.x, by - t.y) < t.radius) {
                targets[i] = t.copy(hit = true)
                score += 150 + streak * 25
                streak++
                soundEngine.playGoalRoar()
                message = "TEPAT SASARAN! (+${150 + (streak - 1) * 25})"
                if (!hasBall) {
                    hasBall = true
                    bx = px + 2f
                    by = py
                    bvx = 0f
                    bvy = 0f
                }
            }
        }
        if (targets.all { it.hit }) {
            resetTargets()
            score += 200
            message = "SET SELESAI! Bonus +200 poin!"
        }
    }

    fun snapshot(): TrainingSnapshot = TrainingSnapshot(
        drillName = drillType,
        score = score,
        streak = streak,
        timeLeftSec = timeLeft.toInt().coerceAtLeast(0),
        playerX = px,
        playerY = py,
        playerFacing = facing,
        stridePhase = stride,
        ballX = bx,
        ballY = by,
        gkY = gkY,
        targets = targets.toList(),
        message = message,
        finished = finished
    )
}
