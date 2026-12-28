package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM game_settings WHERE id = 1")
    fun observeSettings(): Flow<GameSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: GameSettingsEntity)

    @Query("SELECT * FROM career_state WHERE id = 1")
    fun observeCareer(): Flow<CareerStateEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCareer(career: CareerStateEntity)

    @Query("SELECT * FROM player_upgrades WHERE clubId = :clubId")
    fun observeClubUpgrades(clubId: String): Flow<List<PlayerUpgradeEntity>>

    @Query("SELECT * FROM player_upgrades")
    fun observeAllUpgrades(): Flow<List<PlayerUpgradeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePlayerUpgrade(upgrade: PlayerUpgradeEntity)

    @Query("SELECT * FROM tournament_state WHERE id = 1")
    fun observeTournament(): Flow<TournamentStateEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveTournament(state: TournamentStateEntity)

    @Query("SELECT * FROM match_history ORDER BY timestamp DESC LIMIT 25")
    fun observeRecentMatches(): Flow<List<MatchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatchHistory(match: MatchHistoryEntity)

    @Query("SELECT * FROM owned_cosmetics")
    fun observeOwnedCosmetics(): Flow<List<OwnedCosmeticEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveOwnedCosmetic(item: OwnedCosmeticEntity)

    @Query("SELECT * FROM local_telemetry WHERE id = 1")
    fun observeLocalTelemetry(): Flow<LocalTelemetryEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveLocalTelemetry(telemetry: LocalTelemetryEntity)
}
