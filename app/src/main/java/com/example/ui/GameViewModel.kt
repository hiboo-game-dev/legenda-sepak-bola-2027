package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.CareerStateEntity
import com.example.data.local.GameSettingsEntity
import com.example.data.local.LocalTelemetryEntity
import com.example.data.local.MatchHistoryEntity
import com.example.data.local.OwnedCosmeticEntity
import com.example.data.local.PlayerUpgradeEntity
import com.example.data.local.TournamentStateEntity
import com.example.data.repository.GameRepository
import com.example.game.audio.SoundEngine
import com.example.game.data.ClubCatalog
import com.example.game.engine.MatchEngine
import com.example.game.model.Club
import com.example.game.model.Difficulty
import com.example.game.model.Formation
import com.example.game.model.GameMode
import com.example.game.model.MatchConfig
import com.example.game.model.MatchStats
import com.example.game.model.TrainingDrill
import com.example.game.monetization.AdConfig
import com.example.game.monetization.CosmeticItem
import com.example.game.monetization.CosmeticType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object Splash : AppScreen
    data object MainMenu : AppScreen
    data object MatchSetup : AppScreen
    data object Career : AppScreen
    data object Tournament : AppScreen
    data object Penalty : AppScreen
    data class Training(val drill: TrainingDrill = TrainingDrill.SHOOTING) : AppScreen
    data object Settings : AppScreen
    data object Shop : AppScreen
    data object DeveloperInfo : AppScreen
    data object RevenueDashboard : AppScreen
    data object LiveMatch : AppScreen
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repository = GameRepository(db.gameDao())
    val soundEngine = SoundEngine(application)

    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Splash)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    val settings: StateFlow<GameSettingsEntity> = repository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, GameSettingsEntity())

    val career: StateFlow<CareerStateEntity> = repository.career
        .stateIn(viewModelScope, SharingStarted.Eagerly, CareerStateEntity())

    val upgrades: StateFlow<List<PlayerUpgradeEntity>> = repository.allUpgrades
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val tournament: StateFlow<TournamentStateEntity> = repository.tournament
        .stateIn(viewModelScope, SharingStarted.Eagerly, TournamentStateEntity())

    val recentMatches: StateFlow<List<MatchHistoryEntity>> = repository.recentMatches
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val ownedCosmetics: StateFlow<List<OwnedCosmeticEntity>> = repository.ownedCosmetics
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val localTelemetry: StateFlow<LocalTelemetryEntity> = repository.localTelemetry
        .stateIn(viewModelScope, SharingStarted.Eagerly, LocalTelemetryEntity())

    private val _matchConfig = MutableStateFlow(MatchConfig())
    val matchConfig: StateFlow<MatchConfig> = _matchConfig.asStateFlow()

    private val _activeMatchEngine = MutableStateFlow<MatchEngine?>(null)
    val activeMatchEngine: StateFlow<MatchEngine?> = _activeMatchEngine.asStateFlow()

    private val _showInterstitialModal = MutableStateFlow(false)
    val showInterstitialModal: StateFlow<Boolean> = _showInterstitialModal.asStateFlow()

    private var lastInterstitialShownMs: Long = 0L

    init {
        viewModelScope.launch {
            val existing = repository.localTelemetry.first()
            repository.saveTelemetry(existing.copy(totalSessions = existing.totalSessions + 1))
            val curSettings = repository.settings.first()
            if (curSettings.developerName.isBlank() || curSettings.developerName == "Nama Developer Anda") {
                repository.saveSettings(curSettings.copy(developerName = "hiboo"))
            }
        }
        viewModelScope.launch {
            settings.collect { s ->
                soundEngine.soundEnabled = s.soundEnabled
                soundEngine.musicEnabled = s.musicEnabled
                soundEngine.vibrationEnabled = s.vibrationEnabled
                if (_currentScreen.value == AppScreen.MainMenu) {
                    if (s.musicEnabled) soundEngine.startMenuMusic() else soundEngine.stopMenuMusic()
                }
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        if (screen != AppScreen.MainMenu || _currentScreen.value != AppScreen.Splash) {
            soundEngine.playUiClick()
        }
        _currentScreen.value = screen
        if (screen == AppScreen.MainMenu) {
            soundEngine.stopCrowdAmbience()
            if (settings.value.musicEnabled) soundEngine.startMenuMusic()
            if (!settings.value.adsRemoved) {
                viewModelScope.launch {
                    val t = localTelemetry.value
                    repository.saveTelemetry(t.copy(testBannerViews = t.testBannerViews + 1))
                }
            }
        } else if (screen == AppScreen.LiveMatch || screen == AppScreen.Penalty || screen is AppScreen.Training) {
            soundEngine.stopMenuMusic()
            soundEngine.startCrowdAmbience()
        }
    }

    fun dismissInterstitial() {
        _showInterstitialModal.value = false
        navigateTo(AppScreen.MainMenu)
    }

    fun exitFromCompletedMatch() {
        val now = System.currentTimeMillis()
        val canShow = !settings.value.adsRemoved &&
            (now - lastInterstitialShownMs >= AdConfig.INTERSTITIAL_COOLDOWN_MS)
        if (canShow) {
            lastInterstitialShownMs = now
            viewModelScope.launch {
                val t = localTelemetry.value
                repository.saveTelemetry(t.copy(testInterstitialViews = t.testInterstitialViews + 1))
            }
            _showInterstitialModal.value = true
        } else {
            navigateTo(AppScreen.MainMenu)
        }
    }

    fun updateSettings(transform: (GameSettingsEntity) -> GameSettingsEntity) {
        val next = transform(settings.value)
        viewModelScope.launch { repository.saveSettings(next) }
    }

    fun saveDeveloperIdentity(name: String, email: String) {
        updateSettings { it.copy(developerName = name, developerEmail = email) }
    }

    fun updateMatchConfig(transform: (MatchConfig) -> MatchConfig) {
        _matchConfig.value = transform(_matchConfig.value)
    }

    fun startQuickMatchSetup() {
        val s = settings.value
        val awayCandidates = ClubCatalog.clubs.filter { it.id != s.selectedClubId }
        _matchConfig.value = MatchConfig(
            mode = GameMode.QUICK_MATCH,
            homeClubId = s.selectedClubId,
            awayClubId = awayCandidates.firstOrNull()?.id ?: "solaris",
            stadiumId = s.selectedStadiumId,
            formation = Formation.fromCode(s.selectedFormation),
            difficulty = Difficulty.fromName(s.selectedDifficulty),
            halfDurationSeconds = s.halfDurationMinutes * 45,
            equippedBallId = s.equippedBallId,
            equippedKitId = s.equippedKitId
        )
        navigateTo(AppScreen.MatchSetup)
    }

    fun launchMatch(config: MatchConfig) {
        val s = settings.value
        val finalCfg = config.copy(
            equippedBallId = s.equippedBallId,
            equippedKitId = s.equippedKitId
        )
        _matchConfig.value = finalCfg
        val baseHome = ClubCatalog.getClub(finalCfg.homeClubId)
        val homeWithUpgrades = ClubCatalog.applyUpgrades(
            baseHome,
            upgrades.value.filter { it.clubId == baseHome.id }
        )
        val awayClub = ClubCatalog.getClub(finalCfg.awayClubId)

        updateSettings {
            it.copy(
                selectedClubId = finalCfg.homeClubId,
                selectedStadiumId = finalCfg.stadiumId,
                selectedFormation = finalCfg.formation.code,
                selectedDifficulty = finalCfg.difficulty.name
            )
        }

        _activeMatchEngine.value = MatchEngine(
            config = finalCfg,
            homeClubResolved = homeWithUpgrades,
            awayClubResolved = awayClub,
            soundEngine = soundEngine,
            commentaryEnabled = s.commentaryEnabled
        )
        navigateTo(AppScreen.LiveMatch)
    }

    fun startCareerMatch() {
        val c = career.value
        val s = settings.value
        val opponents = ClubCatalog.clubs.filter { it.id != c.clubId }
        val opponent = opponents[(c.matchDay - 1) % opponents.size]
        launchMatch(
            MatchConfig(
                mode = GameMode.CAREER,
                homeClubId = c.clubId,
                awayClubId = opponent.id,
                stadiumId = s.selectedStadiumId,
                formation = Formation.fromCode(s.selectedFormation),
                difficulty = Difficulty.fromName(s.selectedDifficulty),
                halfDurationSeconds = s.halfDurationMinutes * 45,
                equippedBallId = s.equippedBallId,
                equippedKitId = s.equippedKitId
            )
        )
    }

    fun upgradeCareerPlayer(playerId: String, statKey: String) {
        val c = career.value
        val costCoins = 120
        val costTp = 1
        if (c.coins < costCoins || c.trainingPoints < costTp) return

        val existing = upgrades.value.firstOrNull { it.playerId == playerId }
            ?: PlayerUpgradeEntity(playerId = playerId, clubId = c.clubId)

        val updated = when (statKey) {
            "SPD" -> existing.copy(speedBonus = (existing.speedBonus + 2).coerceAtMost(15))
            "SHO" -> existing.copy(shootingBonus = (existing.shootingBonus + 2).coerceAtMost(15))
            "PAS" -> existing.copy(passingBonus = (existing.passingBonus + 2).coerceAtMost(15))
            "DRI" -> existing.copy(dribblingBonus = (existing.dribblingBonus + 2).coerceAtMost(15))
            "STA" -> existing.copy(staminaBonus = (existing.staminaBonus + 2).coerceAtMost(15))
            else -> existing.copy(defendingBonus = (existing.defendingBonus + 2).coerceAtMost(15))
        }
        soundEngine.playUiClick()
        viewModelScope.launch {
            repository.savePlayerUpgrade(updated)
            repository.saveCareer(c.copy(coins = c.coins - costCoins, trainingPoints = c.trainingPoints - costTp))
        }
    }

    fun buyOrEquipCosmetic(item: CosmeticItem) {
        val ownedIds = ownedCosmetics.value.map { it.itemId }.toSet()
        val isOwned = item.priceCoins == 0 || item.id in ownedIds
        val c = career.value

        soundEngine.playUiClick()
        viewModelScope.launch {
            if (!isOwned) {
                if (c.coins < item.priceCoins) return@launch
                repository.saveOwnedCosmetic(OwnedCosmeticEntity(itemId = item.id, type = item.type.name))
                repository.saveCareer(c.copy(coins = c.coins - item.priceCoins))
                val t = localTelemetry.value
                repository.saveTelemetry(t.copy(coinsSpentInShop = t.coinsSpentInShop + item.priceCoins))
            }
            val nextSettings = when (item.type) {
                CosmeticType.BALL -> settings.value.copy(equippedBallId = item.id)
                CosmeticType.KIT -> settings.value.copy(equippedKitId = item.id)
            }
            repository.saveSettings(nextSettings)
        }
    }

    fun watchRewardedTestAd() {
        soundEngine.playGoalRoar()
        viewModelScope.launch {
            val c = career.value
            repository.saveCareer(
                c.copy(
                    coins = c.coins + AdConfig.REWARDED_COIN_BONUS,
                    trainingPoints = c.trainingPoints + AdConfig.REWARDED_TP_BONUS
                )
            )
            val t = localTelemetry.value
            repository.saveTelemetry(
                t.copy(
                    testRewardedViews = t.testRewardedViews + 1,
                    coinsEarnedFromRewards = t.coinsEarnedFromRewards + AdConfig.REWARDED_COIN_BONUS
                )
            )
        }
    }

    fun startNewTournament(clubId: String) {
        val shuffled = listOf(clubId) + ClubCatalog.clubs.filter { it.id != clubId }.map { it.id }.shuffled()
        soundEngine.playUiClick()
        viewModelScope.launch {
            repository.saveTournament(
                tournament.value.copy(
                    active = true,
                    playerClubId = clubId,
                    roundIndex = 0,
                    bracketClubIdsCsv = shuffled.joinToString(","),
                    lastResultSummary = "Perempat Final siap dimulai!"
                )
            )
        }
    }

    fun playTournamentRound() {
        val t = tournament.value
        if (!t.active || t.roundIndex >= 3) return
        val ids = t.bracketClubIdsCsv.split(",").filter { it.isNotBlank() }
        val oppId = ids.getOrNull(t.roundIndex + 1)
            ?: ClubCatalog.clubs.firstOrNull { it.id != t.playerClubId }?.id
            ?: "solaris"
        val s = settings.value
        launchMatch(
            MatchConfig(
                mode = GameMode.TOURNAMENT,
                homeClubId = t.playerClubId,
                awayClubId = oppId,
                stadiumId = if (t.roundIndex == 2) "imperial" else s.selectedStadiumId,
                formation = Formation.fromCode(s.selectedFormation),
                difficulty = Difficulty.fromName(s.selectedDifficulty),
                halfDurationSeconds = s.halfDurationMinutes * 45,
                equippedBallId = s.equippedBallId,
                equippedKitId = s.equippedKitId
            )
        )
    }

    fun onMatchFinished(homeScore: Int, awayScore: Int, stats: MatchStats) {
        val cfg = _matchConfig.value
        val homeClub = ClubCatalog.getClub(cfg.homeClubId)
        val awayClub = ClubCatalog.getClub(cfg.awayClubId)
        val stadium = ClubCatalog.getStadium(cfg.stadiumId)

        viewModelScope.launch {
            val tTel = localTelemetry.value
            repository.saveTelemetry(tTel.copy(totalMatchesPlayed = tTel.totalMatchesPlayed + 1))

            repository.recordMatch(
                MatchHistoryEntity(
                    mode = cfg.mode.title,
                    homeClubName = homeClub.name,
                    awayClubName = awayClub.name,
                    homeScore = homeScore,
                    awayScore = awayScore,
                    stadiumName = stadium.name,
                    difficulty = cfg.difficulty.displayName
                )
            )

            // Reward coins on Quick Match too so players can buy cosmetics freely
            if (cfg.mode == GameMode.QUICK_MATCH) {
                val c = career.value
                val won = homeScore > awayScore
                val bonus = if (won) 120 else 60
                repository.saveCareer(c.copy(coins = c.coins + bonus))
            }

            if (cfg.mode == GameMode.CAREER) {
                val c = career.value
                val won = homeScore > awayScore
                val draw = homeScore == awayScore
                val diffMult = cfg.difficulty.rewardMultiplier
                val earnedCoins = ((if (won) 260 else if (draw) 140 else 80) * diffMult).toInt()
                val earnedTp = if (won) 3 else 1
                val nextMatchDay = c.matchDay + 1
                val seasonFinished = nextMatchDay > 7
                repository.saveCareer(
                    c.copy(
                        season = if (seasonFinished) c.season + 1 else c.season,
                        matchDay = if (seasonFinished) 1 else nextMatchDay,
                        coins = c.coins + earnedCoins,
                        trainingPoints = c.trainingPoints + earnedTp,
                        wins = c.wins + if (won) 1 else 0,
                        draws = c.draws + if (draw) 1 else 0,
                        losses = c.losses + if (!won && !draw) 1 else 0,
                        goalsFor = c.goalsFor + homeScore,
                        goalsAgainst = c.goalsAgainst + awayScore,
                        points = c.points + if (won) 3 else if (draw) 1 else 0,
                        trophies = c.trophies + if (seasonFinished && c.points >= 12) 1 else 0
                    )
                )
            }

            if (cfg.mode == GameMode.TOURNAMENT) {
                val t = tournament.value
                if (t.active) {
                    val won = homeScore >= awayScore
                    if (won) {
                        val nextRound = t.roundIndex + 1
                        val wonCup = nextRound >= 3
                        repository.saveTournament(
                            t.copy(
                                active = !wonCup,
                                roundIndex = nextRound,
                                championshipsWon = t.championshipsWon + if (wonCup) 1 else 0,
                                lastResultSummary = if (wonCup) "JUARA PIALA! Menang $homeScore-$awayScore vs ${awayClub.shortName}!"
                                else "Lolos babak berikutnya ($homeScore-$awayScore vs ${awayClub.shortName})!"
                            )
                        )
                    } else {
                        repository.saveTournament(
                            t.copy(
                                active = false,
                                roundIndex = 0,
                                lastResultSummary = "Tersingkir $homeScore-$awayScore oleh ${awayClub.name}. Coba lagi!"
                            )
                        )
                    }
                }
            }
        }
    }

    fun resolveClubWithUpgrades(clubId: String): Club {
        val base = ClubCatalog.getClub(clubId)
        return ClubCatalog.applyUpgrades(base, upgrades.value.filter { it.clubId == clubId })
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
