package com.example.game.model

import androidx.compose.ui.graphics.Color

enum class PositionGroup(val label: String) {
    GK("GK"),
    DEF("DEF"),
    MID("MID"),
    FWD("FWD")
}

enum class Difficulty(
    val displayName: String,
    val aiReactionSpeed: Float,
    val aiPassAccuracy: Float,
    val aiShotAccuracy: Float,
    val aiPressingRange: Float,
    val aiGkReflex: Float,
    val rewardMultiplier: Float
) {
    EASY("Easy", 0.58f, 0.72f, 0.62f, 0.65f, 0.58f, 1.0f),
    NORMAL("Normal", 0.74f, 0.82f, 0.76f, 0.82f, 0.74f, 1.3f),
    HARD("Hard", 0.88f, 0.90f, 0.86f, 0.96f, 0.86f, 1.7f),
    PROFESSIONAL("Professional", 1.0f, 0.95f, 0.93f, 1.1f, 0.95f, 2.2f);

    companion object {
        fun fromName(name: String): Difficulty =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: NORMAL
    }
}

enum class Formation(
    val code: String,
    val description: String,
    // Normalized (x, y) anchor coordinates when attacking LEFT -> RIGHT (0f..1f pitch)
    // Index 0 = GK, 1..10 = outfielders
    val anchors: List<Pair<Float, Float>>
) {
    F433(
        code = "4-3-3",
        description = "Serangan sayap cepat & pressing tinggi",
        anchors = listOf(
            0.055f to 0.50f, // GK
            0.20f to 0.17f,  // LB
            0.18f to 0.39f,  // CB1
            0.18f to 0.61f,  // CB2
            0.20f to 0.83f,  // RB
            0.39f to 0.27f,  // LCM
            0.35f to 0.50f,  // CDM
            0.39f to 0.73f,  // RCM
            0.60f to 0.18f,  // LW
            0.64f to 0.50f,  // ST
            0.60f to 0.82f   // RW
        )
    ),
    F442(
        code = "4-4-2",
        description = "Keseimbangan lini tengah & duet striker",
        anchors = listOf(
            0.055f to 0.50f, // GK
            0.20f to 0.16f,  // LB
            0.18f to 0.38f,  // CB1
            0.18f to 0.62f,  // CB2
            0.20f to 0.84f,  // RB
            0.40f to 0.16f,  // LM
            0.37f to 0.39f,  // CM1
            0.37f to 0.61f,  // CM2
            0.40f to 0.84f,  // RM
            0.63f to 0.36f,  // ST1
            0.63f to 0.64f   // ST2
        )
    ),
    F352(
        code = "3-5-2",
        description = "Dominasi tengah lapangan dengan wing-back",
        anchors = listOf(
            0.055f to 0.50f, // GK
            0.18f to 0.26f,  // CB1
            0.16f to 0.50f,  // CB2
            0.18f to 0.74f,  // CB3
            0.42f to 0.11f,  // LWB
            0.35f to 0.36f,  // CM1
            0.33f to 0.50f,  // CDM
            0.35f to 0.64f,  // CM2
            0.42f to 0.89f,  // RWB
            0.63f to 0.37f,  // ST1
            0.63f to 0.63f   // ST2
        )
    );

    companion object {
        fun fromCode(code: String): Formation =
            entries.firstOrNull { it.code == code } ?: F433
    }
}

enum class GameMode(val title: String) {
    QUICK_MATCH("Quick Match"),
    CAREER("Career Mode"),
    TOURNAMENT("Tournament"),
    PENALTY("Penalty Shootout"),
    TRAINING("Training Mode")
}

enum class TrainingDrill(val title: String, val subtitle: String) {
    DRIBBLING("Dribbling", "Lewati kerucut & bek menuju gawang"),
    PASSING("Passing", "Kirim umpan akurat ke zona target rekan"),
    SHOOTING("Shooting", "Taklukkan kiper & bidik sudut gawang")
}

data class KitColors(
    val primary: Color,
    val secondary: Color,
    val shorts: Color,
    val gkPrimary: Color,
    val gkSecondary: Color,
    val numberColor: Color,
    val striped: Boolean = false
)

data class PlayerProfile(
    val id: String,
    val name: String,
    val number: Int,
    val position: PositionGroup,
    val speed: Int,
    val shooting: Int,
    val passing: Int,
    val dribbling: Int,
    val stamina: Int,
    val defending: Int
) {
    val overall: Int
        get() = when (position) {
            PositionGroup.GK -> ((defending * 3 + passing + speed + stamina) / 6)
            PositionGroup.DEF -> ((defending * 3 + speed * 2 + passing + stamina) / 7)
            PositionGroup.MID -> ((passing * 3 + dribbling * 2 + stamina * 2 + defending + shooting) / 9)
            PositionGroup.FWD -> ((shooting * 3 + speed * 2 + dribbling * 2 + passing) / 8)
        }.coerceIn(55, 99)
}

data class Club(
    val id: String,
    val name: String,
    val shortName: String,
    val country: String,
    val rating: Int,
    val homeKit: KitColors,
    val awayKit: KitColors,
    val crowdPrimary: Color,
    val crowdSecondary: Color,
    val squad: List<PlayerProfile> // 14 players: 11 starters + 3 substitutes
)

data class Stadium(
    val id: String,
    val name: String,
    val city: String,
    val capacity: String,
    val grassLight: Color,
    val grassDark: Color,
    val trackColor: Color,
    val ledPrimary: Color,
    val ledSecondary: Color,
    val floodlightColor: Color,
    val moodOverlay: Color,
    val timeLabel: String
)

data class MatchConfig(
    val mode: GameMode = GameMode.QUICK_MATCH,
    val homeClubId: String = "garuda",
    val awayClubId: String = "solaris",
    val useAwayKit: Boolean = false,
    val stadiumId: String = "gelora",
    val formation: Formation = Formation.F433,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val halfDurationSeconds: Int = 90,
    val trainingDrill: TrainingDrill = TrainingDrill.SHOOTING,
    val equippedBallId: String = "ball_classic",
    val equippedKitId: String = "kit_default"
)

data class GoalScorer(
    val playerName: String,
    val minute: Int,
    val isHome: Boolean,
    val number: Int
)

data class MatchStats(
    val homePossessionTicks: Int = 1,
    val awayPossessionTicks: Int = 1,
    val homeShots: Int = 0,
    val awayShots: Int = 0,
    val homeShotsOnTarget: Int = 0,
    val awayShotsOnTarget: Int = 0,
    val homePasses: Int = 0,
    val awayPasses: Int = 0,
    val homeTackles: Int = 0,
    val awayTackles: Int = 0,
    val homeFouls: Int = 0,
    val awayFouls: Int = 0,
    val homeCorners: Int = 0,
    val awayCorners: Int = 0,
    val homeSaves: Int = 0,
    val awaySaves: Int = 0,
    val homeYellowCards: Int = 0,
    val awayYellowCards: Int = 0,
    val scorers: List<GoalScorer> = emptyList()
) {
    val homePossessionPercent: Int
        get() {
            val total = (homePossessionTicks + awayPossessionTicks).coerceAtLeast(1)
            return ((homePossessionTicks * 100f) / total).toInt().coerceIn(5, 95)
        }
    val awayPossessionPercent: Int
        get() = 100 - homePossessionPercent
}
