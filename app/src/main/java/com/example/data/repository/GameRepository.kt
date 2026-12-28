package com.example.data.repository

import com.example.data.local.CareerStateEntity
import com.example.data.local.GameDao
import com.example.data.local.GameSettingsEntity
import com.example.data.local.LocalTelemetryEntity
import com.example.data.local.MatchHistoryEntity
import com.example.data.local.OwnedCosmeticEntity
import com.example.data.local.PlayerUpgradeEntity
import com.example.data.local.TournamentStateEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameRepository(private val dao: GameDao) {

    val settings: Flow<GameSettingsEntity> = dao.observeSettings().map {
        it ?: GameSettingsEntity()
    }

    val career: Flow<CareerStateEntity> = dao.observeCareer().map {
        it ?: CareerStateEntity()
    }

    val allUpgrades: Flow<List<PlayerUpgradeEntity>> = dao.observeAllUpgrades()

    val tournament: Flow<TournamentStateEntity> = dao.observeTournament().map {
        it ?: TournamentStateEntity()
    }

    val recentMatches: Flow<List<MatchHistoryEntity>> = dao.observeRecentMatches()

    val ownedCosmetics: Flow<List<OwnedCosmeticEntity>> = dao.observeOwnedCosmetics()

    val localTelemetry: Flow<LocalTelemetryEntity> = dao.observeLocalTelemetry().map {
        it ?: LocalTelemetryEntity()
    }

    suspend fun saveSettings(settings: GameSettingsEntity) = dao.saveSettings(settings)
    suspend fun saveCareer(career: CareerStateEntity) = dao.saveCareer(career)
    suspend fun savePlayerUpgrade(upgrade: PlayerUpgradeEntity) = dao.savePlayerUpgrade(upgrade)
    suspend fun saveTournament(state: TournamentStateEntity) = dao.saveTournament(state)
    suspend fun recordMatch(match: MatchHistoryEntity) = dao.insertMatchHistory(match)
    suspend fun saveOwnedCosmetic(item: OwnedCosmeticEntity) = dao.saveOwnedCosmetic(item)
    suspend fun saveTelemetry(telemetry: LocalTelemetryEntity) = dao.saveLocalTelemetry(telemetry)
}
