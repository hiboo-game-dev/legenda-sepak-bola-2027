package com.example.game.engine

import com.example.game.model.Club
import com.example.game.model.Formation
import com.example.game.model.MatchStats
import com.example.game.model.PlayerProfile
import com.example.game.model.Stadium

const val PITCH_W = 105f
const val PITCH_H = 68f
const val GOAL_W = 11.4f
const val GOAL_TOP = (PITCH_H - GOAL_W) * 0.5f
const val GOAL_BOTTOM = (PITCH_H + GOAL_W) * 0.5f
const val GOAL_DEPTH = 3.2f
const val GOAL_H = 3.2f
const val PENALTY_AREA_W = 16.5f
const val PENALTY_AREA_H = 40.3f
const val GOAL_AREA_W = 5.5f
const val GOAL_AREA_H = 18.3f
const val CENTER_CIRCLE_R = 9.15f
const val PLAYER_RADIUS = 1.15f

enum class PlayerAction {
    NONE, KICK, TACKLE, DIVE_LEFT, DIVE_RIGHT, JUMP, CELEBRATE
}

enum class MatchPhase {
    KICKOFF,
    PLAYING,
    GOAL_CELEBRATION,
    REPLAY,
    SET_PIECE,
    HALF_TIME,
    FULL_TIME,
    PAUSED
}

data class PitchPlayer(
    val id: String,
    val profile: PlayerProfile,
    val isHome: Boolean,
    val slotIndex: Int, // 0 = GK, 1..10 = outfield
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var facingAngle: Float = 0f,
    var stridePhase: Float = 0f,
    var stamina: Float = 100f,
    var action: PlayerAction = PlayerAction.NONE,
    var actionTimer: Float = 0f,
    var stunTimer: Float = 0f,
    var tackleCooldown: Float = 0f,
    var yellowCards: Int = 0,
    var isGk: Boolean = slotIndex == 0
)

data class BallState(
    var x: Float = PITCH_W * 0.5f,
    var y: Float = PITCH_H * 0.5f,
    var z: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var vz: Float = 0f,
    var spin: Float = 0f,
    var rotation: Float = 0f,
    var ownerId: String? = null,
    var lastTouchTeamIsHome: Boolean = true,
    var lastShooterId: String? = null
)

data class ConfettiParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var colorIndex: Int,
    var life: Float,
    var size: Float
)

data class TurfParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float
)

data class FramePlayerSnap(
    val x: Float,
    val y: Float,
    val facing: Float,
    val stride: Float,
    val isHome: Boolean,
    val isGk: Boolean,
    val number: Int,
    val action: PlayerAction
)

data class MatchFrameSnapshot(
    val players: List<FramePlayerSnap>,
    val ballX: Float,
    val ballY: Float,
    val ballZ: Float,
    val ballRot: Float
)

data class MatchHudSnapshot(
    val homeClub: Club,
    val awayClub: Club,
    val stadium: Stadium,
    val useAwayKit: Boolean,
    val formation: Formation,
    val phase: MatchPhase,
    val half: Int,
    val matchClockMinutes: Int,
    val stoppageMinutes: Int,
    val showStoppage: Boolean,
    val homeScore: Int,
    val awayScore: Int,
    val controlledPlayerId: String?,
    val controlledPlayerName: String,
    val controlledPlayerStamina: Float,
    val hasBall: Boolean,
    val shootCharge: Float,
    val bannerTitle: String,
    val bannerSubtitle: String,
    val commentary: String,
    val netShakeLeft: Float,
    val netShakeRight: Float,
    val crowdExcitement: Float,
    val stats: MatchStats,
    val canReplayGoal: Boolean,
    val replayProgress: Float,
    val cameraX: Float,
    val cameraY: Float,
    val refX: Float,
    val refY: Float,
    val ball: BallState,
    val players: List<PitchPlayer>,
    val benchHome: List<PlayerProfile>,
    val benchAway: List<PlayerProfile>,
    val passTargetId: String?,
    val confetti: List<ConfettiParticle>,
    val turfParticles: List<TurfParticle>,
    val replayFrame: MatchFrameSnapshot?,
    val subsUsed: Int,
    val frameTick: Long,
    val equippedBallId: String = "ball_classic",
    val equippedKitId: String = "kit_default"
)

data class ControlInput(
    val moveX: Float = 0f,
    val moveY: Float = 0f,
    val sprinting: Boolean = false,
    val shootCharging: Boolean = false
)
