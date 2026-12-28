package com.example.game.engine

import com.example.game.audio.SoundEngine
import com.example.game.data.ClubCatalog
import com.example.game.model.Club
import com.example.game.model.Difficulty
import com.example.game.model.Formation
import com.example.game.model.GoalScorer
import com.example.game.model.MatchConfig
import com.example.game.model.MatchStats
import com.example.game.model.PlayerProfile
import com.example.game.model.Stadium
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Full 11v11 real-time football simulation with ball physics, tactical formations,
 * intelligent team/opponent AI, goalkeeper diving AI, referee tracking, goal celebrations,
 * substitutions, and slow-motion goal replay recording.
 */
class MatchEngine(
    val config: MatchConfig,
    private val homeClubResolved: Club,
    private val awayClubResolved: Club,
    private val soundEngine: SoundEngine,
    private val commentaryEnabled: Boolean = true
) {
    val stadium: Stadium = ClubCatalog.getStadium(config.stadiumId)
    val difficulty: Difficulty = config.difficulty

    var currentFormation: Formation = config.formation
        private set

    private val players = mutableListOf<PitchPlayer>()
    private val homeBench = mutableListOf<PlayerProfile>()
    private val awayBench = mutableListOf<PlayerProfile>()
    private val ball = BallState()

    private var phase: MatchPhase = MatchPhase.KICKOFF
    private var previousPhaseBeforePause: MatchPhase = MatchPhase.PLAYING
    private var phaseTimer: Float = 1.2f

    private var half: Int = 1
    private var halfElapsedSec: Float = 0f
    private var stoppageMinutes: Int = 2
    private var stoppageElapsedSec: Float = 0f
    private var inStoppage: Boolean = false

    private var homeScore: Int = 0
    private var awayScore: Int = 0
    private var homeAttackRight: Boolean = true
    private var subsUsed: Int = 0

    private var controlledPlayerId: String? = null
    private var passTargetId: String? = null
    private var kickPickupIgnorePlayerId: String? = null
    private var kickPickupIgnoreTimer: Float = 0f

    private var cameraX: Float = PITCH_W * 0.5f
    private var cameraY: Float = PITCH_H * 0.5f
    private var refX: Float = PITCH_W * 0.5f
    private var refY: Float = PITCH_H * 0.34f

    private var netShakeLeft: Float = 0f
    private var netShakeRight: Float = 0f
    private var crowdExcitement: Float = 0.2f

    private var bannerTitle: String = ""
    private var bannerSubtitle: String = ""
    private var bannerTimer: Float = 0f
    private var commentary: String = "Kick-off segera dimulai di ${stadium.name}!"

    private var shootCharge: Float = 0f
    private var wasShootCharging: Boolean = false

    private var stats = MatchStats()
    private val confetti = mutableListOf<ConfettiParticle>()
    private val turfParticles = mutableListOf<TurfParticle>()

    // Ring buffer for Goal Replay (~4 seconds at 20 Hz = 80 snapshots)
    private val liveBuffer = ArrayDeque<MatchFrameSnapshot>(90)
    private var lastGoalReplayFrames: List<MatchFrameSnapshot> = emptyList()
    private var replayCursor: Float = 0f
    private var snapAccumulator: Float = 0f
    private var aiDecisionTimer: Float = 0f
    private var statsTickAccum: Float = 0f
    private var frameTick: Long = 0L

    // Track last scorer for celebration
    private var lastScorerId: String? = null
    private var lastKickoffHome: Boolean = true

    init {
        initSquads()
        setupKickoff(homeStarts = true, whistle = true)
    }

    private fun initSquads() {
        players.clear()
        homeBench.clear()
        awayBench.clear()

        val homeStarters = homeClubResolved.squad.take(11)
        val awayStarters = awayClubResolved.squad.take(11)
        homeBench.addAll(homeClubResolved.squad.drop(11))
        awayBench.addAll(awayClubResolved.squad.drop(11))

        homeStarters.forEachIndexed { idx, profile ->
            val (ax, ay) = getFormationWorldPos(currentFormation, idx, isHome = true)
            players.add(PitchPlayer(profile.id, profile, isHome = true, slotIndex = idx, x = ax, y = ay))
        }
        awayStarters.forEachIndexed { idx, profile ->
            val (ax, ay) = getFormationWorldPos(Formation.F442, idx, isHome = false)
            players.add(PitchPlayer(profile.id, profile, isHome = false, slotIndex = idx, x = ax, y = ay))
        }
        controlledPlayerId = players.firstOrNull { it.isHome && it.slotIndex == 9 }?.id
    }

    private fun getFormationWorldPos(form: Formation, slot: Int, isHome: Boolean): Pair<Float, Float> {
        val raw = form.anchors.getOrElse(slot) { 0.35f to 0.5f }
        val attacksRight = if (isHome) homeAttackRight else !homeAttackRight
        val x = if (attacksRight) raw.first * PITCH_W else (1f - raw.first) * PITCH_W
        val y = if (attacksRight) raw.second * PITCH_H else (1f - raw.second) * PITCH_H
        return x to y
    }

    private fun setupKickoff(homeStarts: Boolean, whistle: Boolean) {
        lastKickoffHome = homeStarts
        ball.x = PITCH_W * 0.5f
        ball.y = PITCH_H * 0.5f
        ball.z = 0f
        ball.vx = 0f
        ball.vy = 0f
        ball.vz = 0f
        ball.spin = 0f
        ball.ownerId = null
        ball.lastTouchTeamIsHome = homeStarts

        players.forEach { p ->
            val form = if (p.isHome) currentFormation else Formation.F442
            var (tx, ty) = getFormationWorldPos(form, p.slotIndex, p.isHome)
            val attacksRight = if (p.isHome) homeAttackRight else !homeAttackRight
            // Keep everyone in their own half at kickoff
            tx = if (attacksRight) tx.coerceAtMost(PITCH_W * 0.47f) else tx.coerceAtLeast(PITCH_W * 0.53f)
            if (p.isGk) {
                tx = if (attacksRight) 3.8f else PITCH_W - 3.8f
                ty = PITCH_H * 0.5f
            }
            p.x = tx
            p.y = ty
            p.vx = 0f
            p.vy = 0f
            p.action = PlayerAction.NONE
            p.actionTimer = 0f
            p.stunTimer = 0f
            p.facingAngle = if (attacksRight) 0f else PI.toFloat()
        }

        // Put striker near center spot
        val kickoffTeam = players.filter { it.isHome == homeStarts && !it.isGk }
        val striker = kickoffTeam.firstOrNull { it.slotIndex == 9 } ?: kickoffTeam.lastOrNull()
        striker?.let {
            it.x = if ((it.isHome && homeAttackRight) || (!it.isHome && !homeAttackRight)) PITCH_W * 0.5f - 2.2f else PITCH_W * 0.5f + 2.2f
            it.y = PITCH_H * 0.5f
            if (homeStarts) {
                controlledPlayerId = it.id
            }
        }
        if (!homeStarts) {
            controlledPlayerId = players.firstOrNull { it.isHome && it.slotIndex == 9 }?.id
        }

        refX = PITCH_W * 0.5f
        refY = PITCH_H * 0.36f
        phase = MatchPhase.KICKOFF
        phaseTimer = 1.0f
        if (whistle) {
            bannerTitle = if (half == 1 && homeScore == 0 && awayScore == 0) "KICK OFF" else "SIAP!"
            bannerSubtitle = "${homeClubResolved.shortName} $homeScore - $awayScore ${awayClubResolved.shortName}"
            bannerTimer = 1.5f
            soundEngine.playWhistle(false)
        }
    }

    fun setFormation(formation: Formation) {
        currentFormation = formation
        comment("Formasi diubah ke ${formation.code}!")
    }

    fun substitutePlayer(outPlayerId: String, inBenchPlayer: PlayerProfile): Boolean {
        if (subsUsed >= 3) return false
        val idx = players.indexOfFirst { it.id == outPlayerId && it.isHome }
        if (idx < 0) return false
        val old = players[idx]
        if (old.isGk) return false
        val benchIdx = homeBench.indexOfFirst { it.id == inBenchPlayer.id }
        if (benchIdx < 0) return false

        homeBench.removeAt(benchIdx)
        homeBench.add(old.profile)
        players[idx] = PitchPlayer(
            id = inBenchPlayer.id,
            profile = inBenchPlayer,
            isHome = true,
            slotIndex = old.slotIndex,
            x = old.x,
            y = old.y,
            stamina = 100f,
            facingAngle = old.facingAngle
        )
        if (controlledPlayerId == outPlayerId) {
            controlledPlayerId = inBenchPlayer.id
        }
        subsUsed++
        comment("Pergantian pemain: ${inBenchPlayer.name} masuk menggantikan ${old.profile.name}!")
        soundEngine.playWhistle(false)
        return true
    }

    fun pause() {
        if (phase != MatchPhase.PAUSED && phase != MatchPhase.FULL_TIME && phase != MatchPhase.HALF_TIME) {
            previousPhaseBeforePause = phase
            phase = MatchPhase.PAUSED
        }
    }

    fun resume() {
        if (phase == MatchPhase.PAUSED) {
            phase = previousPhaseBeforePause
        }
    }

    fun startSecondHalf() {
        if (phase != MatchPhase.HALF_TIME) return
        half = 2
        halfElapsedSec = 0f
        stoppageElapsedSec = 0f
        inStoppage = false
        stoppageMinutes = Random.nextInt(1, 4)
        homeAttackRight = false
        players.forEach { it.stamina = (it.stamina + 18f).coerceAtMost(100f) }
        comment("Babak kedua dimulai! Kedua tim bertukar sisi lapangan.")
        setupKickoff(homeStarts = false, whistle = true)
    }

    fun startGoalReplay() {
        if (lastGoalReplayFrames.isEmpty()) return
        previousPhaseBeforePause = if (phase == MatchPhase.FULL_TIME) MatchPhase.FULL_TIME else MatchPhase.KICKOFF
        phase = MatchPhase.REPLAY
        replayCursor = 0f
        bannerTitle = "REPLAY GOL"
        bannerSubtitle = "Tayangan Ulang 0.5x"
        bannerTimer = 4.0f
    }

    fun skipReplayOrCelebration() {
        when (phase) {
            MatchPhase.REPLAY -> {
                replayCursor = lastGoalReplayFrames.size.toFloat()
                if (previousPhaseBeforePause == MatchPhase.FULL_TIME) {
                    phase = MatchPhase.FULL_TIME
                } else {
                    setupKickoff(homeStarts = !lastKickoffHome, whistle = true)
                }
            }
            MatchPhase.GOAL_CELEBRATION -> {
                setupKickoff(homeStarts = !lastKickoffHome, whistle = true)
            }
            else -> Unit
        }
    }

    // --- User Actions ---
    fun onPassPressed(moveX: Float, moveY: Float) {
        if (phase != MatchPhase.PLAYING) return
        val controlled = getControlledPlayer() ?: return
        if (ball.ownerId == controlled.id) {
            executePass(controlled, moveX, moveY, power = 1.0f, through = false, lob = false)
        } else {
            onSwitchPressed()
        }
    }

    fun onThroughPressed(moveX: Float, moveY: Float) {
        if (phase != MatchPhase.PLAYING) return
        val controlled = getControlledPlayer() ?: return
        if (ball.ownerId == controlled.id) {
            executePass(controlled, moveX, moveY, power = 1.25f, through = true, lob = false)
        } else {
            onSwitchPressed()
        }
    }

    fun onLobPressed(moveX: Float, moveY: Float) {
        if (phase != MatchPhase.PLAYING) return
        val controlled = getControlledPlayer() ?: return
        if (ball.ownerId == controlled.id) {
            executePass(controlled, moveX, moveY, power = 1.15f, through = false, lob = true)
        } else {
            onTacklePressed()
        }
    }

    fun onShootReleased(charge: Float, moveX: Float, moveY: Float) {
        if (phase != MatchPhase.PLAYING) return
        val controlled = getControlledPlayer() ?: return
        if (ball.ownerId == controlled.id) {
            executeShot(controlled, charge.coerceIn(0.32f, 1.0f), moveY)
        } else {
            onTacklePressed()
        }
        shootCharge = 0f
    }

    fun onTacklePressed() {
        if (phase != MatchPhase.PLAYING) return
        val controlled = getControlledPlayer() ?: return
        if (controlled.tackleCooldown > 0f) return
        attemptTackle(controlled)
    }

    fun onSwitchPressed() {
        val candidates = players.filter { it.isHome && !it.isGk }
            .sortedBy { hypot(it.x - ball.x, it.y - ball.y) }
        if (candidates.isEmpty()) return
        val first = candidates[0]
        controlledPlayerId = if (first.id == controlledPlayerId && candidates.size > 1) {
            candidates[1].id
        } else {
            first.id
        }
        soundEngine.playUiClick()
    }

    private fun getControlledPlayer(): PitchPlayer? =
        players.firstOrNull { it.id == controlledPlayerId }

    fun step(rawDt: Float, input: ControlInput) {
        val dt = rawDt.coerceIn(0.001f, 0.05f)
        frameTick++

        // Decay visual timers
        if (netShakeLeft > 0f) netShakeLeft = (netShakeLeft - dt * 1.9f).coerceAtLeast(0f)
        if (netShakeRight > 0f) netShakeRight = (netShakeRight - dt * 1.9f).coerceAtLeast(0f)
        if (crowdExcitement > 0.22f) crowdExcitement = (crowdExcitement - dt * 0.35f).coerceAtLeast(0.22f)
        if (bannerTimer > 0f) {
            bannerTimer -= dt
            if (bannerTimer <= 0f && phase == MatchPhase.PLAYING) {
                bannerTitle = ""
                bannerSubtitle = ""
            }
        }
        if (kickPickupIgnoreTimer > 0f) {
            kickPickupIgnoreTimer -= dt
            if (kickPickupIgnoreTimer <= 0f) kickPickupIgnorePlayerId = null
        }

        updateParticles(dt)

        when (phase) {
            MatchPhase.PAUSED, MatchPhase.HALF_TIME, MatchPhase.FULL_TIME -> return

            MatchPhase.REPLAY -> {
                replayCursor += dt * 11f // Slow-motion replay (~0.55x speed)
                if (replayCursor >= lastGoalReplayFrames.size) {
                    skipReplayOrCelebration()
                }
                return
            }

            MatchPhase.KICKOFF -> {
                phaseTimer -= dt
                updateCamera(dt)
                if (phaseTimer <= 0f) {
                    phase = MatchPhase.PLAYING
                    comment(if (half == 1) "Pertandingan dimulai! Ayo cetak gol!" else "Babak kedua berjalan!")
                }
                return
            }

            MatchPhase.GOAL_CELEBRATION -> {
                phaseTimer -= dt
                crowdExcitement = 1.0f
                val scorer = players.firstOrNull { it.id == lastScorerId }
                scorer?.let {
                    it.action = PlayerAction.CELEBRATE
                    it.stridePhase += dt * 10f
                    val dir = if (it.isHome) -1f else 1f
                    it.x = (it.x + dir * dt * 4.5f).coerceIn(8f, PITCH_W - 8f)
                    it.y = (it.y + sin(phaseTimer * 3f) * dt * 2.5f).coerceIn(8f, PITCH_H - 8f)
                }
                players.filter { it.id != lastScorerId && it.isHome == (scorer?.isHome ?: true) && !it.isGk }
                    .take(3)
                    .forEach { mate ->
                        scorer?.let { s ->
                            val dx = s.x - mate.x
                            val dy = s.y - mate.y
                            val dist = hypot(dx, dy).coerceAtLeast(0.1f)
                            if (dist > 3.5f) {
                                mate.x += (dx / dist) * dt * 5.2f
                                mate.y += (dy / dist) * dt * 5.2f
                                mate.stridePhase += dt * 9f
                                mate.facingAngle = atan2(dy, dx)
                            } else {
                                mate.action = PlayerAction.CELEBRATE
                            }
                        }
                    }
                updateCamera(dt)
                if (phaseTimer <= 0f) {
                    // Offer quick kickoff
                    setupKickoff(homeStarts = !(scorer?.isHome ?: true), whistle = true)
                }
                return
            }

            MatchPhase.SET_PIECE, MatchPhase.PLAYING -> Unit
        }

        // Handle shoot charge
        if (input.shootCharging && ball.ownerId == controlledPlayerId) {
            shootCharge = (shootCharge + dt * 1.45f).coerceAtMost(1.0f)
            wasShootCharging = true
        } else if (wasShootCharging) {
            onShootReleased(shootCharge.coerceAtLeast(0.45f), input.moveX, input.moveY)
            wasShootCharging = false
        }

        // Match clock progression
        val halfDur = config.halfDurationSeconds.toFloat().coerceAtLeast(45f)
        if (!inStoppage) {
            halfElapsedSec += dt
            if (halfElapsedSec >= halfDur) {
                halfElapsedSec = halfDur
                inStoppage = true
                stoppageElapsedSec = 0f
                stoppageMinutes = Random.nextInt(1, 4)
                comment("Tambahan waktu +$stoppageMinutes menit!")
            }
        } else {
            stoppageElapsedSec += dt
            val stoppageRealSec = stoppageMinutes * 3.5f
            if (stoppageElapsedSec >= stoppageRealSec) {
                if (half == 1) {
                    phase = MatchPhase.HALF_TIME
                    soundEngine.playDoubleWhistle()
                    bannerTitle = "BABAK PERTAMA SELESAI"
                    bannerSubtitle = "${homeClubResolved.shortName} $homeScore - $awayScore ${awayClubResolved.shortName}"
                    comment("Peluit turun minum berbunyi! Saatnya evaluasi taktik & pergantian pemain.")
                    return
                } else {
                    phase = MatchPhase.FULL_TIME
                    soundEngine.playDoubleWhistle()
                    bannerTitle = "FULL TIME"
                    bannerSubtitle = "${homeClubResolved.shortName} $homeScore - $awayScore ${awayClubResolved.shortName}"
                    comment("Pertandingan berakhir! Skor akhir $homeScore - $awayScore.")
                    return
                }
            }
        }

        // Update possession stats
        statsTickAccum += dt
        if (statsTickAccum >= 0.25f) {
            statsTickAccum = 0f
            val owner = ball.ownerId?.let { id -> players.firstOrNull { it.id == id } }
            val homePoss = owner?.isHome ?: ball.lastTouchTeamIsHome
            stats = if (homePoss) {
                stats.copy(homePossessionTicks = stats.homePossessionTicks + 1)
            } else {
                stats.copy(awayPossessionTicks = stats.awayPossessionTicks + 1)
            }
        }

        // Update players
        aiDecisionTimer -= dt
        val shouldRunAiDecisions = aiDecisionTimer <= 0f
        if (shouldRunAiDecisions) aiDecisionTimer = 0.14f

        val controlled = getControlledPlayer()
        passTargetId = if (controlled != null && ball.ownerId == controlled.id) {
            findBestPassTarget(controlled, input.moveX, input.moveY, through = false)?.id
        } else null

        players.forEach { p ->
            if (p.actionTimer > 0f) {
                p.actionTimer -= dt
                if (p.actionTimer <= 0f) p.action = PlayerAction.NONE
            }
            if (p.stunTimer > 0f) {
                p.stunTimer -= dt
                p.vx *= 0.85f
                p.vy *= 0.85f
            }
            if (p.tackleCooldown > 0f) p.tackleCooldown -= dt

            when {
                p.isGk -> updateGoalkeeper(p, dt)
                p.id == controlledPlayerId -> updateUserPlayer(p, input, dt)
                else -> updateAiPlayer(p, dt, shouldRunAiDecisions)
            }

            // Integrate player position & clamp inside stadium apron
            p.x = (p.x + p.vx * dt).coerceIn(1.2f, PITCH_W - 1.2f)
            p.y = (p.y + p.vy * dt).coerceIn(1.2f, PITCH_H - 1.2f)

            val spd = hypot(p.vx, p.vy)
            if (spd > 0.5f) {
                p.stridePhase += dt * (spd * 1.45f)
                if (p.action != PlayerAction.TACKLE) {
                    p.facingAngle = atan2(p.vy, p.vx)
                }
            }
        }

        // Soft separation so players don't stack directly on top of each other
        resolvePlayerCollisions()

        // Update ball physics & ownership
        updateBall(dt)

        // Auto-switch defender if opponent has ball and another home defender is much closer
        autoSwitchIfNeeded()

        // Update referee position tracking play smoothly
        val refTargetX = (ball.x - 10f).coerceIn(12f, PITCH_W - 12f)
        val refTargetY = (ball.y - 12f).coerceIn(8f, PITCH_H - 8f)
        refX += (refTargetX - refX) * (dt * 2.2f)
        refY += (refTargetY - refY) * (dt * 2.2f)

        // Record replay snapshot
        snapAccumulator += dt
        if (snapAccumulator >= 0.05f) {
            snapAccumulator = 0f
            if (liveBuffer.size >= 82) liveBuffer.removeFirst()
            liveBuffer.addLast(
                MatchFrameSnapshot(
                    players = players.map {
                        FramePlayerSnap(
                            x = it.x, y = it.y, facing = it.facingAngle,
                            stride = it.stridePhase, isHome = it.isHome,
                            isGk = it.isGk, number = it.profile.number, action = it.action
                        )
                    },
                    ballX = ball.x, ballY = ball.y, ballZ = ball.z, ballRot = ball.rotation
                )
            )
        }

        updateCamera(dt)
    }

    private fun updateUserPlayer(p: PitchPlayer, input: ControlInput, dt: Float) {
        if (p.stunTimer > 0f || p.action == PlayerAction.TACKLE) return
        val mag = hypot(input.moveX, input.moveY)
        val hasBall = ball.ownerId == p.id
        val sprintAllowed = input.sprinting && p.stamina > 8f
        val baseMax = 7.4f + (p.profile.speed / 100f) * 3.8f
        val dribblePenalty = if (hasBall) 0.88f + (p.profile.dribbling / 100f) * 0.1f else 1.0f
        val staminaFactor = 0.78f + 0.22f * (p.stamina / 100f)
        val maxSpeed = baseMax * dribbleFactor(dribblePenalty) * staminaFactor * (if (sprintAllowed) 1.32f else 1.0f)

        if (mag > 0.08f) {
            val nx = input.moveX / mag
            val ny = input.moveY / mag
            val targetVx = nx * maxSpeed * mag.coerceAtMost(1f)
            val targetVy = ny * maxSpeed * mag.coerceAtMost(1f)
            val accel = if (hasBall) 11f else 13f
            p.vx += (targetVx - p.vx) * (dt * accel).coerceAtMost(1f)
            p.vy += (targetVy - p.vy) * (dt * accel).coerceAtMost(1f)
            if (sprintAllowed) {
                val drain = (14f - p.profile.stamina * 0.07f).coerceAtLeast(6f)
                p.stamina = (p.stamina - drain * dt).coerceAtLeast(0f)
                if (Random.nextFloat() < 0.22f) {
                    turfParticles.add(TurfParticle(p.x, p.y, -nx * 2f + Random.nextFloat() - 0.5f, -ny * 2f, 0.35f))
                }
            } else {
                p.stamina = (p.stamina + 4.5f * dt).coerceAtMost(100f)
            }
        } else {
            p.vx *= 0.80f
            p.vy *= 0.80f
            p.stamina = (p.stamina + 7.5f * dt).coerceAtMost(100f)
        }
    }

    private fun dribbleFactor(v: Float): Float = v.coerceIn(0.84f, 0.99f)

    private fun updateAiPlayer(p: PitchPlayer, dt: Float, decide: Boolean) {
        if (p.stunTimer > 0f || p.action == PlayerAction.TACKLE) return
        val hasBall = ball.ownerId == p.id
        val teamHasBall = ball.ownerId?.let { id -> players.firstOrNull { it.id == id }?.isHome == p.isHome } ?: false
        val attacksRight = if (p.isHome) homeAttackRight else !homeAttackRight
        val targetGoalX = if (attacksRight) PITCH_W else 0f
        val diffScale = if (p.isHome) 0.9f else difficulty.aiReactionSpeed

        val baseMax = 6.9f + (p.profile.speed / 100f) * 3.4f * diffScale
        val distToBall = hypot(ball.x - p.x, ball.y - p.y)

        if (hasBall) {
            // AI Ball Carrier Decision Logic
            val distToGoal = hypot(targetGoalX - p.x, PITCH_H * 0.5f - p.y)
            val nearestDefDist = players.filter { it.isHome != p.isHome }
                .minOfOrNull { hypot(it.x - p.x, it.y - p.y) } ?: 20f

            if (decide) {
                val shootRange = if (p.isHome) 21f else 23f
                if (distToGoal < shootRange && Random.nextFloat() < (if (distToGoal < 14f) 0.72f else 0.30f)) {
                    executeShot(p, Random.nextFloat() * 0.35f + 0.6f, (Random.nextFloat() - 0.5f) * 1.4f)
                    return
                }
                if (nearestDefDist < 5.5f && Random.nextFloat() < 0.42f) {
                    val throughChance = Random.nextFloat() < 0.32f
                    executePass(p, if (attacksRight) 1f else -1f, (Random.nextFloat() - 0.5f) * 0.8f, 1.0f, throughChance, false)
                    return
                }
                if (Random.nextFloat() < 0.14f) {
                    executePass(p, if (attacksRight) 1f else -1f, (Random.nextFloat() - 0.5f), 1.0f, false, Random.nextFloat() < 0.25f)
                    return
                }
            }

            // Dribble forward toward goal while dodging closest defender slightly
            var dirX = targetGoalX - p.x
            var dirY = (PITCH_H * 0.5f) - p.y
            val len = hypot(dirX, dirY).coerceAtLeast(0.1f)
            dirX /= len
            dirY /= len
            p.vx += (dirX * baseMax * 0.90f - p.vx) * dt * 5f
            p.vy += (dirY * baseMax * 0.90f - p.vy) * dt * 5f
            return
        }

        // Pressing defender (single closest outfielder chases ball when team doesn't have it)
        val closestTeammateToBall = players.filter { it.isHome == p.isHome && !it.isGk }
            .minByOrNull { hypot(it.x - ball.x, it.y - ball.y) }
        val isPresser = !teamHasBall && closestTeammateToBall?.id == p.id &&
            (p.isHome || distToBall < 32f * difficulty.aiPressingRange)

        if (isPresser) {
            val dx = ball.x - p.x
            val dy = ball.y - p.y
            val d = hypot(dx, dy).coerceAtLeast(0.1f)
            val tx = (dx / d) * baseMax * 1.05f
            val ty = (dy / d) * baseMax * 1.05f
            p.vx += (tx - p.vx) * dt * 6.5f
            p.vy += (ty - p.vy) * dt * 6.5f

            // AI tackle attempt when close to opponent with ball
            val opponentOwner = ball.ownerId?.let { id -> players.firstOrNull { it.id == id && it.isHome != p.isHome } }
            if (opponentOwner != null && d < 2.6f && p.tackleCooldown <= 0f && decide) {
                val tackleProb = if (p.isHome) 0.25f else 0.22f + 0.35f * difficulty.aiReactionSpeed
                if (Random.nextFloat() < tackleProb) {
                    attemptTackle(p)
                }
            }
            return
        }

        // Positional / Tactical Support Anchor
        val form = if (p.isHome) currentFormation else Formation.F442
        var (ax, ay) = getFormationWorldPos(form, p.slotIndex, p.isHome)
        // Shift whole team shape horizontally & vertically with the ball
        val ballShiftX = (ball.x - PITCH_W * 0.5f) * (if (teamHasBall) 0.48f else 0.36f)
        val ballShiftY = (ball.y - PITCH_H * 0.5f) * 0.28f
        ax = (ax + ballShiftX).coerceIn(7f, PITCH_W - 7f)
        ay = (ay + ballShiftY).coerceIn(5f, PITCH_H - 5f)

        // Attackers push forward into space when team has possession
        if (teamHasBall && p.slotIndex >= 8) {
            ax += if (attacksRight) 10f else -10f
            ax = ax.coerceIn(10f, PITCH_W - 10f)
        }

        val dx = ax - p.x
        val dy = ay - p.y
        val d = hypot(dx, dy)
        if (d > 1.2f) {
            val sp = (d * 1.4f).coerceAtMost(baseMax * 0.88f)
            p.vx += ((dx / d) * sp - p.vx) * dt * 4.5f
            p.vy += ((dy / d) * sp - p.vy) * dt * 4.5f
        } else {
            p.vx *= 0.84f
            p.vy *= 0.84f
            p.stamina = (p.stamina + 5f * dt).coerceAtMost(100f)
        }
    }

    private fun updateGoalkeeper(gk: PitchPlayer, dt: Float) {
        if (gk.action == PlayerAction.DIVE_LEFT || gk.action == PlayerAction.DIVE_RIGHT) {
            gk.vx *= 0.91f
            gk.vy *= 0.91f
            return
        }
        val attacksRight = if (gk.isHome) homeAttackRight else !homeAttackRight
        val ownGoalX = if (attacksRight) 0f else PITCH_W
        val guardX = if (attacksRight) 3.4f else PITCH_W - 3.4f
        val gkSkill = if (gk.isHome) 0.84f else difficulty.aiGkReflex

        // If GK holds the ball, quickly distribute to open defender/midfielder
        if (ball.ownerId == gk.id) {
            gk.vx = 0f
            gk.vy = 0f
            if (gk.actionTimer <= 0f) {
                executePass(gk, if (attacksRight) 1f else -1f, (Random.nextFloat() - 0.5f) * 0.9f, 1.05f, through = false, lob = Random.nextFloat() < 0.4f)
            }
            return
        }

        // Check if incoming shot threatens goal
        val movingTowardOwnGoal = if (attacksRight) ball.vx < -8f else ball.vx > 8f
        val distXToGoal = abs(ball.x - ownGoalX)
        var targetY = ball.y.coerceIn(GOAL_TOP + 0.8f, GOAL_BOTTOM - 0.8f)

        if (movingTowardOwnGoal && distXToGoal < 26f) {
            val timeToLine = (abs(guardX - ball.x) / abs(ball.vx).coerceAtLeast(1f)).coerceIn(0.05f, 1.8f)
            val predictedY = ball.y + ball.vy * timeToLine
            targetY = predictedY.coerceIn(GOAL_TOP - 1f, GOAL_BOTTOM + 1f)

            // Trigger dive animation when ball is close and off-center
            val dy = targetY - gk.y
            if (distXToGoal < 11f && abs(dy) > 1.7f && abs(dy) < 6.4f && Random.nextFloat() < gkSkill) {
                gk.action = if (dy < 0f) PlayerAction.DIVE_LEFT else PlayerAction.DIVE_RIGHT
                gk.actionTimer = 0.45f
                gk.vy = (dy.coerceIn(-1f, 1f)) * (11.5f + 5f * gkSkill)
                gk.vx = 0f
            }
        }

        val dy = targetY - gk.y
        val dx = guardX - gk.x
        val moveSpeed = (6.0f + gkSkill * 5.2f)
        gk.vy += (dy.coerceIn(-1f, 1f) * moveSpeed - gk.vy) * dt * 8f
        gk.vx += (dx.coerceIn(-1f, 1f) * 4.5f - gk.vx) * dt * 6f
        gk.y = gk.y.coerceIn(GOAL_TOP - 1.5f, GOAL_BOTTOM + 1.5f)
        gk.facingAngle = atan2(ball.y - gk.y, ball.x - gk.x)

        // Intercept / Save check
        val dBall = hypot(ball.x - gk.x, ball.y - gk.y)
        val reach = if (gk.action == PlayerAction.DIVE_LEFT || gk.action == PlayerAction.DIVE_RIGHT) 2.55f else 1.85f
        if (dBall < reach && ball.z < 2.8f && kickPickupIgnorePlayerId != gk.id && ball.ownerId == null) {
            val ballSpeed = hypot(ball.vx, ball.vy)
            if (ballSpeed > 18f && Random.nextFloat() > gkSkill * 0.55f) {
                // Parry away
                val deflectDirX = if (attacksRight) 1f else -1f
                ball.vx = deflectDirX * (9f + Random.nextFloat() * 7f)
                ball.vy = (if (ball.y > PITCH_H * 0.5f) 1f else -1f) * (7f + Random.nextFloat() * 6f)
                ball.vz = 3.5f
                kickPickupIgnorePlayerId = gk.id
                kickPickupIgnoreTimer = 0.35f
                soundEngine.playSave()
                crowdExcitement = 0.72f
                recordSave(gk.isHome)
                comment("Penyelamatan gemilang dari ${gk.profile.name}!")
            } else {
                // Clean catch
                ball.ownerId = gk.id
                ball.vx = 0f
                ball.vy = 0f
                ball.vz = 0f
                ball.z = 0f
                ball.lastTouchTeamIsHome = gk.isHome
                gk.actionTimer = 0.85f
                if (ballSpeed > 12f) {
                    soundEngine.playSave()
                    recordSave(gk.isHome)
                    comment("Bola ditangkap dengan tenang oleh ${gk.profile.name}!")
                }
            }
        }
    }

    private fun recordSave(isHomeGk: Boolean) {
        stats = if (isHomeGk) stats.copy(homeSaves = stats.homeSaves + 1) else stats.copy(awaySaves = stats.awaySaves + 1)
    }

    private fun attemptTackle(p: PitchPlayer) {
        p.action = PlayerAction.TACKLE
        p.actionTimer = 0.34f
        p.tackleCooldown = 1.05f
        val dirX = cos(p.facingAngle)
        val dirY = sin(p.facingAngle)
        p.vx = dirX * 15f
        p.vy = dirY * 15f
        soundEngine.playTackle()

        repeat(6) {
            turfParticles.add(
                TurfParticle(p.x, p.y, -dirX * Random.nextFloat() * 4f + (Random.nextFloat() - 0.5f) * 3f, -dirY * Random.nextFloat() * 4f, 0.42f)
            )
        }

        val dBall = hypot(ball.x - p.x, ball.y - p.y)
        val victim = ball.ownerId?.let { id -> players.firstOrNull { it.id == id && it.isHome != p.isHome } }
        if (dBall < 3.4f && victim != null) {
            val cleanChance = 0.62f + (p.profile.defending / 100f) * 0.28f
            if (Random.nextFloat() < cleanChance) {
                ball.ownerId = p.id
                ball.lastTouchTeamIsHome = p.isHome
                victim.stunTimer = 0.65f
                if (p.isHome) {
                    controlledPlayerId = p.id
                    stats = stats.copy(homeTackles = stats.homeTackles + 1)
                } else {
                    stats = stats.copy(awayTackles = stats.awayTackles + 1)
                }
                comment("Tekel bersih dari ${p.profile.name}!")
            } else {
                // Minor foul warning / card
                victim.stunTimer = 0.45f
                if (p.isHome) stats = stats.copy(homeFouls = stats.homeFouls + 1) else stats = stats.copy(awayFouls = stats.awayFouls + 1)
                if (Random.nextFloat() < 0.28f) {
                    p.yellowCards++
                    if (p.isHome) stats = stats.copy(homeYellowCards = stats.homeYellowCards + 1) else stats = stats.copy(awayYellowCards = stats.awayYellowCards + 1)
                    bannerTitle = "KARTU KUNING"
                    bannerSubtitle = "${p.profile.name} (#${p.profile.number})"
                    bannerTimer = 1.6f
                    soundEngine.playWhistle(false)
                    comment("Pelanggaran! Kartu kuning untuk ${p.profile.name}.")
                }
            }
        }
    }

    private fun findBestPassTarget(passer: PitchPlayer, aimX: Float, aimY: Float, through: Boolean): PitchPlayer? {
        val teammates = players.filter { it.isHome == passer.isHome && it.id != passer.id && !it.isGk }
        if (teammates.isEmpty()) return null
        val hasAim = hypot(aimX, aimY) > 0.15f
        val dirX = if (hasAim) aimX / hypot(aimX, aimY) else cos(passer.facingAngle)
        val dirY = if (hasAim) aimY / hypot(aimX, aimY) else sin(passer.facingAngle)
        val attacksRight = if (passer.isHome) homeAttackRight else !homeAttackRight

        return teammates.maxByOrNull { mate ->
            val dx = mate.x - passer.x
            val dy = mate.y - passer.y
            val dist = hypot(dx, dy).coerceAtLeast(1f)
            val dot = (dx * dirX + dy * dirY) / dist
            val forwardBonus = if (through) (if (attacksRight) dx * 0.03f else -dx * 0.03f) else 0f
            val distScore = if (dist in 6f..34f) 0.4f else -0.3f
            dot * 1.6f + distScore + forwardBonus
        }
    }

    private fun executePass(passer: PitchPlayer, aimX: Float, aimY: Float, power: Float, through: Boolean, lob: Boolean) {
        val target = findBestPassTarget(passer, aimX, aimY, through)
        val attacksRight = if (passer.isHome) homeAttackRight else !homeAttackRight
        val targetX = if (target != null) {
            target.x + if (through) (if (attacksRight) 7.5f else -7.5f) + target.vx * 0.4f else target.vx * 0.2f
        } else {
            passer.x + cos(passer.facingAngle) * 16f
        }
        val targetY = if (target != null) {
            target.y + if (through) target.vy * 0.45f else 0f
        } else {
            passer.y + sin(passer.facingAngle) * 16f
        }

        val dx = targetX - ball.x
        val dy = targetY - ball.y
        val dist = hypot(dx, dy).coerceAtLeast(1f)
        val accJitter = (1f - (if (passer.isHome) 0.88f else difficulty.aiPassAccuracy)) * 4.5f
        val baseSpeed = ((13.5f + dist * 0.56f) * power).coerceIn(14f, 31f)

        ball.ownerId = null
        ball.vx = (dx / dist) * baseSpeed + (Random.nextFloat() - 0.5f) * accJitter
        ball.vy = (dy / dist) * baseSpeed + (Random.nextFloat() - 0.5f) * accJitter
        ball.vz = if (lob) (9.5f + dist * 0.14f).coerceAtMost(15.5f) else 0f
        ball.lastTouchTeamIsHome = passer.isHome
        kickPickupIgnorePlayerId = passer.id
        kickPickupIgnoreTimer = 0.28f

        passer.action = PlayerAction.KICK
        passer.actionTimer = 0.22f
        passer.facingAngle = atan2(dy, dx)

        if (passer.isHome) {
            stats = stats.copy(homePasses = stats.homePasses + 1)
            target?.let { controlledPlayerId = it.id }
        } else {
            stats = stats.copy(awayPasses = stats.awayPasses + 1)
        }

        if (lob) {
            soundEngine.playKick(0.55f)
            if (through) comment("Umpan terobosan lambung cantik dari ${passer.profile.name}!")
        } else {
            soundEngine.playPass()
            if (through) comment("Umpan terobosan tajam menuju ruang kosong!")
        }
    }

    private fun executeShot(shooter: PitchPlayer, power: Float, aimYInput: Float) {
        val attacksRight = if (shooter.isHome) homeAttackRight else !homeAttackRight
        val targetGoalX = if (attacksRight) PITCH_W else 0f
        // Aim smoothly into corners influenced by joystick Y
        val aimOffset = if (abs(aimYInput) > 0.12f) aimYInput * (GOAL_W * 0.44f) else (if (shooter.y < PITCH_H * 0.5f) 1f else -1f) * (GOAL_W * 0.32f)
        val shotAccuracy = if (shooter.isHome) (shooter.profile.shooting / 100f) * 0.92f else difficulty.aiShotAccuracy
        val scatter = (1f - shotAccuracy) * 5.2f
        val targetY = PITCH_H * 0.5f + aimOffset + (Random.nextFloat() - 0.5f) * scatter

        val dx = targetGoalX - ball.x
        val dy = targetY - ball.y
        val dist = hypot(dx, dy).coerceAtLeast(1f)
        val speed = (22f + 16f * power + (shooter.profile.shooting - 70) * 0.14f).coerceIn(22f, 40f)

        ball.ownerId = null
        ball.lastShooterId = shooter.id
        ball.lastTouchTeamIsHome = shooter.isHome
        ball.vx = (dx / dist) * speed
        ball.vy = (dy / dist) * speed
        ball.vz = (2.2f + power * 4.5f).coerceAtMost(7.2f)
        ball.spin = (if (aimYInput > 0f) -2.4f else 2.4f) * power
        kickPickupIgnorePlayerId = shooter.id
        kickPickupIgnoreTimer = 0.32f

        shooter.action = PlayerAction.KICK
        shooter.actionTimer = 0.28f
        shooter.facingAngle = atan2(dy, dx)

        val onTarget = targetY in GOAL_TOP..GOAL_BOTTOM
        stats = if (shooter.isHome) {
            stats.copy(
                homeShots = stats.homeShots + 1,
                homeShotsOnTarget = stats.homeShotsOnTarget + if (onTarget) 1 else 0
            )
        } else {
            stats.copy(
                awayShots = stats.awayShots + 1,
                awayShotsOnTarget = stats.awayShotsOnTarget + if (onTarget) 1 else 0
            )
        }

        soundEngine.playKick(power)
        crowdExcitement = 0.85f
        comment("Tendangan keras dari ${shooter.profile.name}!")
    }

    private fun updateBall(dt: Float) {
        val owner = ball.ownerId?.let { id -> players.firstOrNull { it.id == id } }
        if (owner != null) {
            val lead = PLAYER_RADIUS + 0.52f
            ball.x = owner.x + cos(owner.facingAngle) * lead
            ball.y = owner.y + sin(owner.facingAngle) * lead
            ball.z = 0f
            ball.vx = owner.vx
            ball.vy = owner.vy
            ball.vz = 0f
            ball.rotation += hypot(owner.vx, owner.vy) * dt * 0.9f
            ball.lastTouchTeamIsHome = owner.isHome
            return
        }

        // Free ball flight physics
        if (ball.z > 0f || ball.vz > 0f) {
            ball.vz -= 21.5f * dt
            ball.z += ball.vz * dt
            // Air drag
            ball.vx *= (1f - 0.35f * dt)
            ball.vy *= (1f - 0.35f * dt)
            if (ball.z <= 0f) {
                ball.z = 0f
                if (abs(ball.vz) > 2.2f) {
                    ball.vz = -ball.vz * 0.48f
                } else {
                    ball.vz = 0f
                }
            }
        } else {
            // Grass rolling friction
            val friction = 1f - 1.55f * dt
            ball.vx *= friction.coerceAtLeast(0.85f)
            ball.vy *= friction.coerceAtLeast(0.85f)
            ball.spin *= 0.94f
        }

        // Subtle curve from spin
        if (abs(ball.spin) > 0.2f) {
            ball.vy += ball.spin * dt * 1.4f
        }

        ball.x += ball.vx * dt
        ball.y += ball.vy * dt
        ball.rotation += hypot(ball.vx, ball.vy) * dt * 1.2f

        // Check Goals!
        val inGoalMouthY = ball.y in GOAL_TOP..GOAL_BOTTOM
        val underCrossbar = ball.z <= GOAL_H + 0.4f

        if (ball.x < 0f && inGoalMouthY && underCrossbar) {
            onGoalScored(scoringTeamIsHome = !homeAttackRight, leftNet = true)
            return
        }
        if (ball.x > PITCH_W && inGoalMouthY && underCrossbar) {
            onGoalScored(scoringTeamIsHome = homeAttackRight, leftNet = false)
            return
        }

        // Goalpost clang check
        if ((ball.x < 1.2f || ball.x > PITCH_W - 1.2f) && (abs(ball.y - GOAL_TOP) < 0.85f || abs(ball.y - GOAL_BOTTOM) < 0.85f)) {
            ball.vx = -ball.vx * 0.72f
            ball.vy = (if (ball.y < PITCH_H * 0.5f) -1f else 1f) * abs(ball.vy).coerceAtLeast(5f)
            soundEngine.playPostHit()
            comment("TIANG GAWANG! Nyaris saja berbuah gol!")
        }

        // Touchline / Endline out bounds (smooth bounce/corner reset to keep tempo flowing fast!)
        if (ball.y < 0.4f) {
            ball.y = 0.6f
            ball.vy = abs(ball.vy) * 0.55f + 2f
        } else if (ball.y > PITCH_H - 0.4f) {
            ball.y = PITCH_H - 0.6f
            ball.vy = -abs(ball.vy) * 0.55f - 2f
        }

        if (ball.x < 0.4f && !inGoalMouthY) {
            // Corner or Goal kick bounce back into play quickly
            ball.x = 2.0f
            ball.vx = abs(ball.vx) * 0.5f + 4f
            if (!ball.lastTouchTeamIsHome == homeAttackRight) {
                stats = if (homeAttackRight) stats.copy(awayCorners = stats.awayCorners + 1) else stats.copy(homeCorners = stats.homeCorners + 1)
                bannerTitle = "SEPAK POJOK"
                bannerSubtitle = "Bola kembali dimainkan"
                bannerTimer = 1.2f
            }
        } else if (ball.x > PITCH_W - 0.4f && !inGoalMouthY) {
            ball.x = PITCH_W - 2.0f
            ball.vx = -abs(ball.vx) * 0.5f - 4f
            if (ball.lastTouchTeamIsHome == homeAttackRight) {
                stats = if (homeAttackRight) stats.copy(homeCorners = stats.homeCorners + 1) else stats.copy(awayCorners = stats.awayCorners + 1)
                bannerTitle = "SEPAK POJOK"
                bannerSubtitle = "Bola kembali dimainkan"
                bannerTimer = 1.2f
            }
        }

        // Ball pickup by closest eligible outfield player
        if (ball.z < 1.65f) {
            val pickup = players.filter {
                !it.isGk && it.stunTimer <= 0f && it.id != kickPickupIgnorePlayerId
            }.minByOrNull { hypot(it.x - ball.x, it.y - ball.y) }

            pickup?.let { p ->
                val d = hypot(p.x - ball.x, p.y - ball.y)
                if (d < 1.75f) {
                    ball.ownerId = p.id
                    ball.lastTouchTeamIsHome = p.isHome
                    if (p.isHome) {
                        controlledPlayerId = p.id
                    }
                }
            }
        }
    }

    private fun onGoalScored(scoringTeamIsHome: Boolean, leftNet: Boolean) {
        if (scoringTeamIsHome) homeScore++ else awayScore++
        if (leftNet) netShakeLeft = 1.0f else netShakeRight = 1.0f
        crowdExcitement = 1.0f

        val shooter = players.firstOrNull { it.id == ball.lastShooterId && it.isHome == scoringTeamIsHome }
            ?: players.firstOrNull { it.isHome == scoringTeamIsHome && it.slotIndex == 9 }
        lastScorerId = shooter?.id

        val minute = currentMatchMinute()
        stats = stats.copy(
            scorers = stats.scorers + GoalScorer(
                playerName = shooter?.profile?.name ?: "Striker",
                minute = minute,
                isHome = scoringTeamIsHome,
                number = shooter?.profile?.number ?: 9
            )
        )

        // Snapshot replay buffer immediately
        lastGoalReplayFrames = liveBuffer.toList()

        // Spawn celebratory confetti near goal!
        confetti.clear()
        val gx = if (leftNet) 4f else PITCH_W - 4f
        repeat(48) {
            confetti.add(
                ConfettiParticle(
                    x = gx + (Random.nextFloat() - 0.5f) * 14f,
                    y = PITCH_H * 0.5f + (Random.nextFloat() - 0.5f) * 20f,
                    vx = (Random.nextFloat() - 0.5f) * 18f,
                    vy = -Random.nextFloat() * 14f + 4f,
                    colorIndex = Random.nextInt(4),
                    life = Random.nextFloat() * 1.4f + 1.4f,
                    size = Random.nextFloat() * 5f + 4f
                )
            )
        }

        soundEngine.playGoalRoar()
        phase = MatchPhase.GOAL_CELEBRATION
        phaseTimer = 2.6f
        bannerTitle = if (scoringTeamIsHome) "GOOOOL!!!" else "GOL LAWAN!"
        bannerSubtitle = "${shooter?.profile?.name ?: ""} (#${shooter?.profile?.number ?: 9}) • $minute'"
        bannerTimer = 2.6f
        comment(
            if (scoringTeamIsHome)
                "GOOOOL! Tendangan spektakuler dari ${shooter?.profile?.name ?: "pemain"} menggetarkan jala gawang!"
            else
                "Bola masuk! ${awayClubResolved.name} berhasil mencetak gol di menit $minute."
        )
    }

    private fun resolvePlayerCollisions() {
        val minDist = PLAYER_RADIUS * 1.85f
        for (i in players.indices) {
            for (j in i + 1 until players.size) {
                val a = players[i]
                val b = players[j]
                val dx = b.x - a.x
                val dy = b.y - a.y
                val d = hypot(dx, dy)
                if (d in 0.01f..minDist) {
                    val push = (minDist - d) * 0.45f
                    val nx = dx / d
                    val ny = dy / d
                    a.x -= nx * push
                    a.y -= ny * push
                    b.x += nx * push
                    b.y += ny * push
                }
            }
        }
    }

    private fun autoSwitchIfNeeded() {
        val owner = ball.ownerId?.let { id -> players.firstOrNull { it.id == id } }
        if (owner != null && owner.isHome && !owner.isGk) {
            controlledPlayerId = owner.id
            return
        }
        val curr = getControlledPlayer() ?: run {
            onSwitchPressed()
            return
        }
        val best = players.filter { it.isHome && !it.isGk }
            .minByOrNull { hypot(it.x - ball.x, it.y - ball.y) } ?: return
        val currDist = hypot(curr.x - ball.x, curr.y - ball.y)
        val bestDist = hypot(best.x - ball.x, best.y - ball.y)
        if (bestDist + 6.5f < currDist) {
            controlledPlayerId = best.id
        }
    }

    private fun updateCamera(dt: Float) {
        val targetX = (ball.x + ball.vx * 0.14f).coerceIn(18f, PITCH_W - 18f)
        val targetY = (ball.y + ball.vy * 0.10f).coerceIn(14f, PITCH_H - 14f)
        cameraX += (targetX - cameraX) * (dt * 4.5f).coerceAtMost(1f)
        cameraY += (targetY - cameraY) * (dt * 4.5f).coerceAtMost(1f)
    }

    private fun updateParticles(dt: Float) {
        val cIter = confetti.iterator()
        while (cIter.hasNext()) {
            val c = cIter.next()
            c.x += c.vx * dt
            c.y += c.vy * dt
            c.vy += 8f * dt
            c.life -= dt
            if (c.life <= 0f) cIter.remove()
        }
        val tIter = turfParticles.iterator()
        while (tIter.hasNext()) {
            val t = tIter.next()
            t.x += t.vx * dt
            t.y += t.vy * dt
            t.vx *= 0.9f
            t.vy *= 0.9f
            t.life -= dt
            if (t.life <= 0f) tIter.remove()
        }
    }

    private fun comment(msg: String) {
        if (commentaryEnabled) commentary = msg
    }

    private fun currentMatchMinute(): Int {
        val halfDur = config.halfDurationSeconds.toFloat().coerceAtLeast(45f)
        val base = if (half == 1) 0 else 45
        val progressed = ((halfElapsedSec / halfDur) * 45f).toInt().coerceIn(0, 45)
        val extra = if (inStoppage) (stoppageElapsedSec / 3.5f).toInt().coerceAtMost(stoppageMinutes) else 0
        return (base + progressed + extra).coerceAtLeast(1)
    }

    fun snapshot(): MatchHudSnapshot {
        val controlled = getControlledPlayer()
        val replaySnap = if (phase == MatchPhase.REPLAY && lastGoalReplayFrames.isNotEmpty()) {
            lastGoalReplayFrames[replayCursor.toInt().coerceIn(0, lastGoalReplayFrames.lastIndex)]
        } else null

        val halfDur = config.halfDurationSeconds.toFloat().coerceAtLeast(45f)
        val baseMin = if (half == 1) 0 else 45
        val clockMin = baseMin + ((halfElapsedSec / halfDur) * 45f).toInt().coerceIn(0, 45)

        return MatchHudSnapshot(
            homeClub = homeClubResolved,
            awayClub = awayClubResolved,
            stadium = stadium,
            useAwayKit = config.useAwayKit,
            formation = currentFormation,
            phase = phase,
            half = half,
            matchClockMinutes = clockMin,
            stoppageMinutes = stoppageMinutes,
            showStoppage = inStoppage,
            homeScore = homeScore,
            awayScore = awayScore,
            controlledPlayerId = controlledPlayerId,
            controlledPlayerName = controlled?.profile?.name ?: "",
            controlledPlayerStamina = controlled?.stamina ?: 100f,
            hasBall = controlled != null && ball.ownerId == controlled.id,
            shootCharge = shootCharge,
            bannerTitle = bannerTitle,
            bannerSubtitle = bannerSubtitle,
            commentary = commentary,
            netShakeLeft = netShakeLeft,
            netShakeRight = netShakeRight,
            crowdExcitement = crowdExcitement,
            stats = stats,
            canReplayGoal = lastGoalReplayFrames.isNotEmpty(),
            replayProgress = if (lastGoalReplayFrames.isNotEmpty()) (replayCursor / lastGoalReplayFrames.size).coerceIn(0f, 1f) else 0f,
            cameraX = replaySnap?.ballX?.coerceIn(18f, PITCH_W - 18f) ?: cameraX,
            cameraY = replaySnap?.ballY?.coerceIn(14f, PITCH_H - 14f) ?: cameraY,
            refX = refX,
            refY = refY,
            ball = ball.copy(),
            players = players.map { it.copy() },
            benchHome = homeBench.toList(),
            benchAway = awayBench.toList(),
            passTargetId = passTargetId,
            confetti = confetti.toList(),
            turfParticles = turfParticles.toList(),
            replayFrame = replaySnap,
            subsUsed = subsUsed,
            frameTick = frameTick,
            equippedBallId = config.equippedBallId,
            equippedKitId = config.equippedKitId
        )
    }
}
