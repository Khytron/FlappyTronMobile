package com.khytron.flappytron

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.khytron.flappytron.audio.SoundController
import com.khytron.flappytron.data.AppUpdateManager
import com.khytron.flappytron.data.FlashcardRepository
import com.khytron.flappytron.data.GamePreferences
import com.khytron.flappytron.data.GamePreferencesFlashcardStore
import com.khytron.flappytron.data.LeaderboardRepository
import com.khytron.flappytron.game.FlappyGameEngine
import com.khytron.flappytron.game.GameEvent
import com.khytron.flappytron.game.GamePhase
import com.khytron.flappytron.ui.AppUiTheme
import com.khytron.flappytron.ui.FlappyTronScreen
import com.khytron.flappytron.ui.GraphicsQuality

class MainActivity : ComponentActivity() {

    private lateinit var preferences: GamePreferences
    private lateinit var soundController: SoundController
    private lateinit var gameEngine: FlappyGameEngine
    private lateinit var leaderboardRepository: LeaderboardRepository
    private lateinit var flashcardRepository: FlashcardRepository
    private lateinit var appUpdateManager: AppUpdateManager
    private val eligibleNormalHighScoreState = mutableIntStateOf(0)
    private val eligibleHardHighScoreState = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        volumeControlStream = AudioManager.STREAM_MUSIC
        configureImmersiveSystemBars()

        val isDebugBuild = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        preferences = GamePreferences(
            context = applicationContext,
            prefsName = if (isDebugBuild) "flappytron_dev_prefs" else "flappytron_prefs",
        )
        eligibleNormalHighScoreState.intValue = preferences.eligibleNormalHighScore
        eligibleHardHighScoreState.intValue = preferences.eligibleHardHighScore
        soundController = SoundController(
            context = applicationContext,
            initialSfxVolumeStateIndex = preferences.volumeStateIndex,
            initialMusicVolumeStateIndex = preferences.musicVolumeStateIndex,
        )
        leaderboardRepository = LeaderboardRepository(
            preferences = preferences,
            firebaseDatabaseUrl = getString(R.string.firebase_leaderboard_url),
        )
        flashcardRepository = FlashcardRepository(
            store = GamePreferencesFlashcardStore(preferences),
        )
        val installedVersionName = runCatching {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(packageName, 0)
            }
            info.versionName.orEmpty().ifBlank { "1.0.0" }
        }.getOrDefault("1.0.0")
        appUpdateManager = AppUpdateManager(
            context = applicationContext,
            currentVersion = installedVersionName,
        )
        gameEngine = FlappyGameEngine(
            initialHighScore = preferences.highScore,
            initialHardHighScore = preferences.hardHighScore,
            devUnlockAll = isDebugBuild,
            onEvent = ::handleGameEvent,
        )
        val effectiveHardMode = preferences.hardModeEnabled &&
            (isDebugBuild || preferences.highScore >= FlappyGameEngine.HARD_MODE_UNLOCK_PB)
        if (preferences.hardModeEnabled && !effectiveHardMode) {
            preferences.hardModeEnabled = false
        }
        gameEngine.setHardMode(effectiveHardMode)
        val initialActiveDeck = flashcardRepository.getActiveDeck()
        gameEngine.setQuizQuestions(
            questions = initialActiveDeck.questions,
            isDefaultDeck = initialActiveDeck.isDefault,
        )

        setContent {
            var sfxVolumeStateIndex by remember { mutableIntStateOf(soundController.sfxVolumeStateIndex) }
            var musicVolumeStateIndex by remember { mutableIntStateOf(soundController.musicVolumeStateIndex) }
            var hardModeEnabled by remember { mutableStateOf(effectiveHardMode) }
            var lastUploadedNormalLbScore by remember { mutableIntStateOf(preferences.lastUploadedLeaderboardScore) }
            var lastUploadedHardLbScore by remember { mutableIntStateOf(preferences.lastUploadedHardLeaderboardScore) }
            var selectedBirdSkinId by remember { mutableStateOf(preferences.selectedBirdSkinId) }
            var hatchedSkinIds by remember { mutableStateOf(preferences.hatchedSkinIds) }
            var uiTheme by remember { mutableStateOf(AppUiTheme.fromId(preferences.uiThemeId)) }
            var graphicsQuality by remember { mutableStateOf(GraphicsQuality.fromId(preferences.graphicsQualityId)) }
            var mirrorModeEnabled by remember { mutableStateOf(preferences.mirrorModeEnabled) }
            val lifecycleOwner = LocalLifecycleOwner.current

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_RESUME -> {
                            configureImmersiveSystemBars()
                            soundController.onForeground()
                        }

                        Lifecycle.Event.ON_PAUSE -> {
                            gameEngine.pauseGame()
                            soundController.onBackground()
                        }

                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            BackHandler(enabled = gameEngine.phase == GamePhase.PLAYING) {
                gameEngine.pauseGame()
            }

            FlappyTronScreen(
                engine = gameEngine,
                musicVolumeStateIndex = musicVolumeStateIndex,
                sfxVolumeStateIndex = sfxVolumeStateIndex,
                currentPlayerId = preferences.playerId,
                savedPlayerName = preferences.playerName,
                hardModeEnabled = hardModeEnabled,
                lastUploadedNormalLbScore = lastUploadedNormalLbScore,
                lastUploadedHardLbScore = lastUploadedHardLbScore,
                eligibleNormalHighScore = eligibleNormalHighScoreState.intValue,
                eligibleHardHighScore = eligibleHardHighScoreState.intValue,
                leaderboardRepository = leaderboardRepository,
                flashcardRepository = flashcardRepository,
                appUpdateManager = appUpdateManager,
                selectedBirdSkinId = selectedBirdSkinId,
                hatchedSkinIds = hatchedSkinIds,
                devUnlockAll = isDebugBuild,
                uiTheme = uiTheme,
                graphicsQuality = graphicsQuality,
                mirrorModeEnabled = mirrorModeEnabled,
                onSelectUiTheme = { nextTheme ->
                    uiTheme = nextTheme
                    preferences.uiThemeId = nextTheme.id
                },
                onSelectGraphicsQuality = { nextQuality ->
                    graphicsQuality = nextQuality
                    preferences.graphicsQualityId = nextQuality.id
                },
                onToggleMirrorMode = {
                    val next = !mirrorModeEnabled
                    mirrorModeEnabled = next
                    preferences.mirrorModeEnabled = next
                },
                onSelectBirdSkin = { skinId ->
                    selectedBirdSkinId = skinId
                    preferences.selectedBirdSkinId = skinId
                },
                onMarkSkinHatched = { skinId ->
                    val updated = hatchedSkinIds + skinId
                    hatchedSkinIds = updated
                    preferences.hatchedSkinIds = updated
                },
                onEggCrackSound = { pitch -> soundController.playEggCrack(pitch) },
                onEggHatchSound = { soundController.playEggHatch() },
                onToggleHardMode = {
                    val next = !hardModeEnabled
                    if (gameEngine.setHardMode(next)) {
                        hardModeEnabled = next
                        preferences.hardModeEnabled = next
                    }
                },
                onUploadedScoreUpdated = { isHard, uploadedScore ->
                    if (isHard) {
                        lastUploadedHardLbScore = uploadedScore
                        preferences.lastUploadedHardLeaderboardScore = uploadedScore
                    } else {
                        lastUploadedNormalLbScore = uploadedScore
                        preferences.lastUploadedLeaderboardScore = uploadedScore
                    }
                },
                onActiveDeckChanged = {
                    val activeDeck = flashcardRepository.getActiveDeck()
                    gameEngine.setQuizQuestions(
                        questions = activeDeck.questions,
                        isDefaultDeck = activeDeck.isDefault,
                    )
                },
                onCycleMusicVolume = {
                    val next = soundController.cycleMusicVolumeState()
                    preferences.musicVolumeStateIndex = next
                    musicVolumeStateIndex = next
                },
                onCycleSfxVolume = {
                    val next = soundController.cycleSfxVolumeState()
                    preferences.volumeStateIndex = next
                    sfxVolumeStateIndex = next
                },
                onExitApp = { finish() },
                onPhaseChanged = { phase ->
                    if (phase == GamePhase.PLAYING || phase == GamePhase.COUNTDOWN) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                    if (phase != GamePhase.QUIZ) {
                        configureImmersiveSystemBars()
                    }
                },
            )
        }
    }

    private fun handleGameEvent(event: GameEvent) {
        when (event) {
            GameEvent.Flap -> soundController.playFlap()
            GameEvent.Score -> Unit // Score ding removed per user request
            GameEvent.Hit -> soundController.playHit()
            GameEvent.GroundHit -> soundController.playGroundHit()
            GameEvent.Death -> soundController.playDeath()
            GameEvent.QuizCorrect -> soundController.playQuizCorrect()
            GameEvent.Swoosh -> soundController.playSwoosh()
            GameEvent.Warning -> soundController.playWarning()
            is GameEvent.BiomeChanged -> soundController.setBiome(event.biomeIndex)
            is GameEvent.HighScoreUpdated -> {
                if (event.isHardMode) {
                    preferences.hardHighScore = event.highScore
                } else {
                    preferences.highScore = event.highScore
                }
            }
            is GameEvent.EligibleScoreRecorded -> {
                if (event.isHardMode) {
                    if (event.score > preferences.eligibleHardHighScore) {
                        preferences.eligibleHardHighScore = event.score
                        eligibleHardHighScoreState.intValue = event.score
                    }
                } else {
                    if (event.score > preferences.eligibleNormalHighScore) {
                        preferences.eligibleNormalHighScore = event.score
                        eligibleNormalHighScoreState.intValue = event.score
                    }
                }
            }
        }
    }

    private fun configureImmersiveSystemBars() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.navigationBars())
        controller.isAppearanceLightStatusBars = true
    }

    override fun onDestroy() {
        soundController.release()
        super.onDestroy()
    }
}
