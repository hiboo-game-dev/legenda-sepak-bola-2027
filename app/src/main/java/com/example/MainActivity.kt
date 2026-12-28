package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.model.TrainingDrill
import com.example.game.monetization.AdConfig
import com.example.ui.AppScreen
import com.example.ui.GameViewModel
import com.example.ui.match.MatchScreen
import com.example.ui.screens.CareerScreen
import com.example.ui.screens.DeveloperInfoScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.MatchSetupScreen
import com.example.ui.screens.PenaltyScreen
import com.example.ui.screens.RevenueDashboardScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TournamentScreen
import com.example.ui.screens.TrainingScreen
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.FootballLegendTheme
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LobAmber
import com.example.ui.theme.StadiumNavy
import com.example.ui.theme.StadiumVoid
import com.example.ui.theme.TekoFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())

        setContent {
            FootballLegendTheme {
                LegendaSepakBolaApp(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (viewModel.currentScreen.value == AppScreen.MainMenu && viewModel.settings.value.musicEnabled) {
            viewModel.soundEngine.startMenuMusic()
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.soundEngine.stopMenuMusic()
        viewModel.soundEngine.stopCrowdAmbience()
        viewModel.activeMatchEngine.value?.pause()
    }
}

@Composable
private fun LegendaSepakBolaApp(viewModel: GameViewModel) {
    val screen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val career by viewModel.career.collectAsStateWithLifecycle()
    val tournament by viewModel.tournament.collectAsStateWithLifecycle()
    val history by viewModel.recentMatches.collectAsStateWithLifecycle()
    val matchConfig by viewModel.matchConfig.collectAsStateWithLifecycle()
    val matchEngine by viewModel.activeMatchEngine.collectAsStateWithLifecycle()
    val ownedCosmetics by viewModel.ownedCosmetics.collectAsStateWithLifecycle()
    val telemetry by viewModel.localTelemetry.collectAsStateWithLifecycle()
    val showInterstitial by viewModel.showInterstitialModal.collectAsStateWithLifecycle()
    @Suppress("UNUSED_VARIABLE")
    val upgrades by viewModel.upgrades.collectAsStateWithLifecycle()

    val currentClub = viewModel.resolveClubWithUpgrades(settings.selectedClubId)
    val careerClub = viewModel.resolveClubWithUpgrades(career.clubId)

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(targetState = screen, label = "screen_crossfade") { target ->
            when (target) {
                AppScreen.Splash -> SplashScreen(
                    developerName = settings.developerName,
                    onFinished = { viewModel.navigateTo(AppScreen.MainMenu) }
                )

                AppScreen.MainMenu -> MainMenuScreen(
                    selectedClub = currentClub,
                    developerName = settings.developerName,
                    coins = career.coins,
                    adsRemoved = settings.adsRemoved,
                    musicEnabled = settings.musicEnabled,
                    onToggleMusic = { viewModel.updateSettings { it.copy(musicEnabled = !it.musicEnabled) } },
                    onPlayMatch = { viewModel.startQuickMatchSetup() },
                    onCareer = { viewModel.navigateTo(AppScreen.Career) },
                    onTournament = { viewModel.navigateTo(AppScreen.Tournament) },
                    onPenalty = { viewModel.navigateTo(AppScreen.Penalty) },
                    onTraining = { viewModel.navigateTo(AppScreen.Training(TrainingDrill.SHOOTING)) },
                    onShop = { viewModel.navigateTo(AppScreen.Shop) },
                    onDashboard = { viewModel.navigateTo(AppScreen.RevenueDashboard) },
                    onDeveloperInfo = { viewModel.navigateTo(AppScreen.DeveloperInfo) },
                    onSettings = { viewModel.navigateTo(AppScreen.Settings) }
                )

                AppScreen.MatchSetup -> MatchSetupScreen(
                    config = matchConfig,
                    onUpdateConfig = { viewModel.updateMatchConfig(it) },
                    onStartMatch = { viewModel.launchMatch(it) },
                    onBack = { viewModel.navigateTo(AppScreen.MainMenu) }
                )

                AppScreen.Career -> CareerScreen(
                    career = career,
                    club = careerClub,
                    onUpgradeStat = { playerId, stat -> viewModel.upgradeCareerPlayer(playerId, stat) },
                    onPlayNextMatch = { viewModel.startCareerMatch() },
                    onBack = { viewModel.navigateTo(AppScreen.MainMenu) }
                )

                AppScreen.Tournament -> TournamentScreen(
                    state = tournament,
                    defaultClubId = settings.selectedClubId,
                    onStartNew = { viewModel.startNewTournament(it) },
                    onPlayRound = { viewModel.playTournamentRound() },
                    onBack = { viewModel.navigateTo(AppScreen.MainMenu) }
                )

                AppScreen.Penalty -> PenaltyScreen(
                    soundEngine = viewModel.soundEngine,
                    onBack = { viewModel.navigateTo(AppScreen.MainMenu) }
                )

                is AppScreen.Training -> TrainingScreen(
                    initialDrill = target.drill,
                    soundEngine = viewModel.soundEngine,
                    onBack = { viewModel.navigateTo(AppScreen.MainMenu) }
                )

                AppScreen.Shop -> ShopScreen(
                    coins = career.coins,
                    ownedIds = ownedCosmetics.map { it.itemId }.toSet(),
                    equippedBallId = settings.equippedBallId,
                    equippedKitId = settings.equippedKitId,
                    onBuyOrEquipCosmetic = { viewModel.buyOrEquipCosmetic(it) },
                    onWatchRewardedTestAd = { viewModel.watchRewardedTestAd() },
                    onBack = { viewModel.navigateTo(AppScreen.MainMenu) }
                )

                AppScreen.DeveloperInfo -> DeveloperInfoScreen(
                    settings = settings,
                    onSaveDeveloperIdentity = { name, email -> viewModel.saveDeveloperIdentity(name, email) },
                    onBack = { viewModel.navigateTo(AppScreen.MainMenu) }
                )

                AppScreen.RevenueDashboard -> RevenueDashboardScreen(
                    telemetry = telemetry,
                    ownedCosmeticCount = ownedCosmetics.size,
                    onBack = { viewModel.navigateTo(AppScreen.MainMenu) }
                )

                AppScreen.Settings -> SettingsScreen(
                    settings = settings,
                    history = history,
                    onUpdateSettings = { viewModel.updateSettings(it) },
                    onBack = { viewModel.navigateTo(AppScreen.MainMenu) }
                )

                AppScreen.LiveMatch -> {
                    val engine = matchEngine
                    if (engine != null) {
                        MatchScreen(
                            engine = engine,
                            showRadar = settings.showRadar,
                            onMatchFinished = { h, a, stats -> viewModel.onMatchFinished(h, a, stats) },
                            onExitToMenu = { viewModel.exitFromCompletedMatch() }
                        )
                    } else {
                        viewModel.navigateTo(AppScreen.MainMenu)
                    }
                }
            }
        }

        // Non-intrusive Google AdMob TEST Interstitial shown ONLY on post-match exit with 3-min cooldown
        if (showInterstitial) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(StadiumVoid.copy(alpha = 0.92f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = StadiumNavy,
                    modifier = Modifier.border(2.dp, LobAmber, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(shape = RoundedCornerShape(6.dp), color = LobAmber) {
                            Text("TEST INTERSTITIAL AD", color = StadiumVoid, fontSize = 11.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                        }
                        Text("Slot Iklan Jeda Antar Pertandingan", fontFamily = TekoFontFamily, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(
                            "Google AdMob Unit Uji: ${AdConfig.TEST_INTERSTITIAL_UNIT_ID}\nDibatasi maksimal 1x per 3 menit • Tidak pernah muncul saat bertanding.",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                        Button(
                            onClick = { viewModel.dismissInterstitial() },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = StadiumVoid)
                        ) {
                            Text("TUTUP & KE MENU", fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }
}
