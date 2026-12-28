package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_settings")
data class GameSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val selectedClubId: String = "garuda",
    val selectedStadiumId: String = "gelora",
    val selectedFormation: String = "4-3-3",
    val selectedDifficulty: String = "NORMAL",
    val halfDurationMinutes: Int = 2,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val commentaryEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val showRadar: Boolean = true,
    val developerName: String = "hiboo",
    val developerEmail: String = "kontak@hiboo-games.example",
    val equippedBallId: String = "ball_classic",
    val equippedKitId: String = "kit_default",
    val adsRemoved: Boolean = false
)

@Entity(tableName = "career_state")
data class CareerStateEntity(
    @PrimaryKey val id: Int = 1,
    val clubId: String = "garuda",
    val season: Int = 1,
    val matchDay: Int = 1,
    val coins: Int = 500,
    val trainingPoints: Int = 8,
    val wins: Int = 0,
    val draws: Int = 0,
    val losses: Int = 0,
    val goalsFor: Int = 0,
    val goalsAgainst: Int = 0,
    val trophies: Int = 0,
    val points: Int = 0
)

@Entity(tableName = "player_upgrades")
data class PlayerUpgradeEntity(
    @PrimaryKey val playerId: String,
    val clubId: String,
    val speedBonus: Int = 0,
    val shootingBonus: Int = 0,
    val passingBonus: Int = 0,
    val dribblingBonus: Int = 0,
    val staminaBonus: Int = 0,
    val defendingBonus: Int = 0,
    val goalsScored: Int = 0
)

@Entity(tableName = "tournament_state")
data class TournamentStateEntity(
    @PrimaryKey val id: Int = 1,
    val active: Boolean = false,
    val playerClubId: String = "garuda",
    val roundIndex: Int = 0,
    val bracketClubIdsCsv: String = "",
    val lastResultSummary: String = "",
    val championshipsWon: Int = 0
)

@Entity(tableName = "match_history")
data class MatchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val mode: String,
    val homeClubName: String,
    val awayClubName: String,
    val homeScore: Int,
    val awayScore: Int,
    val stadiumName: String,
    val difficulty: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "owned_cosmetics")
data class OwnedCosmeticEntity(
    @PrimaryKey val itemId: String,
    val type: String, // "BALL" or "KIT"
    val unlockedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_telemetry")
data class LocalTelemetryEntity(
    @PrimaryKey val id: Int = 1,
    val totalSessions: Int = 0,
    val totalMatchesPlayed: Int = 0,
    val testBannerViews: Int = 0,
    val testInterstitialViews: Int = 0,
    val testRewardedViews: Int = 0,
    val coinsEarnedFromRewards: Int = 0,
    val coinsSpentInShop: Int = 0
)
