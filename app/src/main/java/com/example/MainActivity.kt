package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.core.AppLanguage
import com.example.core.AppRoutes
import com.example.ui.GameViewModel
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.GuestLoginScreen
import com.example.ui.screens.HadithLibraryScreen
import com.example.ui.screens.IslamicQuizScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.PrayerDashboardScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProfileSwitchScreen
import com.example.ui.screens.QuranLibraryScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.SalahLearningScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.screens.World3DScreen
import com.example.ui.screens.WuduLearningScreen
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.IslamicAdventureTheme
import com.example.ui.theme.IvoryText

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IslamicAdventureApp()
        }
    }
}

@Composable
fun IslamicAdventureApp(
    viewModel: GameViewModel = viewModel()
) {
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val profile by viewModel.activeProfile.collectAsStateWithLifecycle()
    val allProfiles by viewModel.allProfiles.collectAsStateWithLifecycle()
    val missions by viewModel.missions.collectAsStateWithLifecycle()
    val progress by viewModel.missionProgress.collectAsStateWithLifecycle()
    val badges by viewModel.badges.collectAsStateWithLifecycle()
    val customContent by viewModel.customContent.collectAsStateWithLifecycle()
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val prayerTimes by viewModel.prayerTimes.collectAsStateWithLifecycle()
    val hudState by viewModel.worldController.hudState.collectAsStateWithLifecycle()
    val activePillarId by viewModel.activeIbrahimPillarId.collectAsStateWithLifecycle()
    val showGeckoModal by viewModel.showGeckoHadithModal.collectAsStateWithLifecycle()
    val playingAudioLabel by viewModel.audioManager.playingLabel.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    val toggleLang: () -> Unit = {
        val next = if (prefs.language == AppLanguage.EN) AppLanguage.BN else AppLanguage.EN
        viewModel.setLanguage(next)
    }

    IslamicAdventureTheme(darkTheme = prefs.darkTheme) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = AppRoutes.SPLASH,
                enterTransition = {
                    androidx.compose.animation.fadeIn(
                        animationSpec = androidx.compose.animation.core.tween(240)
                    ) + androidx.compose.animation.slideInHorizontally(
                        animationSpec = androidx.compose.animation.core.tween(240),
                        initialOffsetX = { it / 10 }
                    )
                },
                exitTransition = {
                    androidx.compose.animation.fadeOut(
                        animationSpec = androidx.compose.animation.core.tween(180)
                    )
                },
                popEnterTransition = {
                    androidx.compose.animation.fadeIn(
                        animationSpec = androidx.compose.animation.core.tween(220)
                    ) + androidx.compose.animation.slideInHorizontally(
                        animationSpec = androidx.compose.animation.core.tween(220),
                        initialOffsetX = { -it / 12 }
                    )
                },
                popExitTransition = {
                    androidx.compose.animation.fadeOut(
                        animationSpec = androidx.compose.animation.core.tween(180)
                    )
                }
            ) {
                composable(AppRoutes.SPLASH) {
                    SplashScreen(
                        isOnboarded = prefs.isOnboarded,
                        language = prefs.language,
                        onFinished = { onboarded ->
                            val target = if (onboarded) AppRoutes.MAIN_MENU else AppRoutes.WELCOME
                            navController.navigate(target) {
                                popUpTo(AppRoutes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(AppRoutes.WELCOME) {
                    WelcomeScreen(
                        language = prefs.language,
                        onLanguageSelected = { viewModel.setLanguage(it) },
                        onGuestContinue = { navController.navigate(AppRoutes.GUEST_LOGIN) },
                        onSwitchProfile = { navController.navigate(AppRoutes.PROFILE_SWITCH) }
                    )
                }

                composable(AppRoutes.GUEST_LOGIN) {
                    GuestLoginScreen(
                        language = prefs.language,
                        initialName = prefs.activePlayerName,
                        onBack = { navController.popBackStack() },
                        onConfirm = { name ->
                            viewModel.completeGuestLogin(name)
                            navController.navigate(AppRoutes.MAIN_MENU) {
                                popUpTo(AppRoutes.WELCOME) { inclusive = true }
                            }
                        }
                    )
                }

                composable(AppRoutes.PROFILE_SWITCH) {
                    ProfileSwitchScreen(
                        language = prefs.language,
                        profiles = allProfiles,
                        onSelectProfile = { selected ->
                            viewModel.switchProfile(selected)
                            navController.navigate(AppRoutes.MAIN_MENU) {
                                popUpTo(AppRoutes.WELCOME) { inclusive = true }
                            }
                        },
                        onCreateNew = { navController.navigate(AppRoutes.GUEST_LOGIN) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppRoutes.MAIN_MENU) {
                    MainMenuScreen(
                        prefs = prefs,
                        profile = profile,
                        prayerTimes = prayerTimes,
                        playingAudioLabel = playingAudioLabel,
                        onToggleLanguage = toggleLang,
                        onStopAudio = { viewModel.audioManager.stopAudioPlayback() },
                        onClaimDailyBonus = { viewModel.claimDailyLoginBonus() },
                        onNavigate = { route ->
                            viewModel.audioManager.playUiTap()
                            navController.navigate(route)
                        }
                    )
                }

                composable(AppRoutes.WORLD_3D) {
                    World3DScreen(
                        controller = viewModel.worldController,
                        hudState = hudState,
                        prefs = prefs,
                        audioManager = viewModel.audioManager,
                        activePillarId = activePillarId,
                        showGeckoHadithModal = showGeckoModal,
                        onDismissPillarModal = { viewModel.dismissIbrahimPillarModal() },
                        onDismissGeckoModal = { viewModel.dismissGeckoHadithModal() },
                        onOpenGeckoHadithModal = { viewModel.openGeckoHadithModal() },
                        onOpenMissions = { navController.navigate(AppRoutes.MISSIONS) },
                        onGraphicsChanged = { viewModel.setGraphicsProfile(it) },
                        onUpdateVolumes = { m, mu, s, q, a -> viewModel.updateAudioVolumes(m, mu, s, q, a) },
                        onExitWorld = { navController.popBackStack() }
                    )
                }

                composable(AppRoutes.MISSIONS) {
                    MissionsScreen(
                        language = prefs.language,
                        missions = missions,
                        progressList = progress,
                        onBack = { navController.popBackStack() },
                        onToggleLanguage = toggleLang,
                        onLaunchMission = { route -> navController.navigate(route) }
                    )
                }

                composable(AppRoutes.PRAYER_DASHBOARD) {
                    PrayerDashboardScreen(
                        prefs = prefs,
                        prayerTimes = prayerTimes,
                        qiblaSensor = viewModel.qiblaSensor,
                        playingAudioLabel = playingAudioLabel,
                        onSelectCity = { viewModel.selectCity(it) },
                        onRequestGpsLocation = { viewModel.fetchLocationFromGps() },
                        onUpdatePrayerSettings = { method, hanafi, rem, style, f, d, a, m, i ->
                            viewModel.updatePrayerSettings(method, hanafi, rem, style, f, d, a, m, i)
                        },
                        onTestAdhan = { style -> viewModel.audioManager.playAdhanPreview(style) },
                        onStopAudio = { viewModel.audioManager.stopAudioPlayback() },
                        onToggleLanguage = toggleLang,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppRoutes.QURAN_LIBRARY) {
                    QuranLibraryScreen(
                        language = prefs.language,
                        customContent = customContent,
                        playingAudioLabel = playingAudioLabel,
                        onPlayAyah = { url, arabic, label ->
                            viewModel.audioManager.playQuranAyah(url, arabic, label)
                        },
                        onStopAudio = { viewModel.audioManager.stopAudioPlayback() },
                        onToggleLanguage = toggleLang,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppRoutes.HADITH_LIBRARY) {
                    HadithLibraryScreen(
                        language = prefs.language,
                        customContent = customContent,
                        onToggleLanguage = toggleLang,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppRoutes.ISLAMIC_QUIZ) {
                    IslamicQuizScreen(
                        language = prefs.language,
                        onToggleLanguage = toggleLang,
                        onQuizCompleted = { score, total -> viewModel.recordQuizCompletion(score, total) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppRoutes.WUDU_LEARNING) {
                    WuduLearningScreen(
                        language = prefs.language,
                        onToggleLanguage = toggleLang,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppRoutes.SALAH_LEARNING) {
                    SalahLearningScreen(
                        language = prefs.language,
                        onToggleLanguage = toggleLang,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppRoutes.REWARDS) {
                    RewardsScreen(
                        language = prefs.language,
                        profile = profile,
                        badges = badges,
                        onToggleLanguage = toggleLang,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppRoutes.PROFILE) {
                    ProfileScreen(
                        language = prefs.language,
                        profile = profile,
                        onSwitchProfile = { navController.navigate(AppRoutes.PROFILE_SWITCH) },
                        onSubmitReport = { t, m -> viewModel.submitUserReport(t, m) },
                        onToggleLanguage = toggleLang,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppRoutes.SETTINGS) {
                    SettingsScreen(
                        prefs = prefs,
                        onLanguageSelected = { viewModel.setLanguage(it) },
                        onGraphicsSelected = { viewModel.setGraphicsProfile(it) },
                        onUpdateVolumes = { m, mu, s, q, a -> viewModel.updateAudioVolumes(m, mu, s, q, a) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppRoutes.ADMIN) {
                    AdminScreen(
                        prefs = prefs,
                        profiles = allProfiles,
                        missions = missions,
                        customContent = customContent,
                        reports = reports,
                        onSaveMission = { viewModel.saveMission(it) },
                        onDeleteMission = { viewModel.deleteMission(it) },
                        onPublishContent = { viewModel.publishCustomContent(it) },
                        onDeleteContent = { viewModel.deleteCustomContent(it) },
                        onResolveReport = { viewModel.resolveReport(it) },
                        onUpdateModules = { w, qz, pr, qr, ha -> viewModel.updateModuleToggles(w, qz, pr, qr, ha) },
                        onToggleLanguage = toggleLang,
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .safeDrawingPadding()
                    .padding(16.dp)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = EmeraldDeep,
                    contentColor = IvoryText,
                    actionColor = GoldRoyal
                )
            }
        }
    }
}
