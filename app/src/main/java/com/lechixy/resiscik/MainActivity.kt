package com.lechixy.resiscik

import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.viewModels
import com.lechixy.resiscik.data.releases.ReleaseViewModel
import com.lechixy.resiscik.ui.components.ReleaseDialog
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.lechixy.resiscik.data.AppSettings
import com.lechixy.resiscik.data.HistoryRepository
import com.lechixy.resiscik.data.LocalAppSettings
import com.lechixy.resiscik.data.SettingsRepository
import com.lechixy.resiscik.ui.resistor.InputStatus
import com.lechixy.resiscik.ui.resistor.rememberCalculatorState
import com.lechixy.resiscik.ui.screens.CalculatorScreen
import com.lechixy.resiscik.ui.screens.HistoryScreen
import com.lechixy.resiscik.ui.screens.SettingsScreen
import com.lechixy.resiscik.ui.theme.ResiscikTheme
import com.lechixy.resiscik.util.LanguageUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private enum class Screen { CALCULATOR, HISTORY, SETTINGS }

/** How long a value has to stay put before it goes into the history. */
private const val HISTORY_SETTLE_MS = 1500L

// AppCompatActivity so the in-app language also applies on Android 11 and 12.
class MainActivity : AppCompatActivity() {
    private val settingsRepository by lazy { SettingsRepository(this) }
    private val historyRepository by lazy { HistoryRepository(this) }
    private val releaseViewModel: ReleaseViewModel by viewModels()

    /** The splash stays until settings are read, so the first frame already has the right theme and band count. */
    private var settingsLoaded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        splashScreen.setKeepOnScreenCondition { !settingsLoaded }
        enableEdgeToEdge()
        syncLanguageWithDataStore()
        setContent {
            ResiscikApp(settingsRepository, historyRepository, releaseViewModel, onReady = { settingsLoaded = true })
        }
    }

    override fun onResume() {
        super.onResume()
        syncLanguageWithDataStore()
    }

    /** The language can also be changed from Android's per-app language settings; keep the setting in step. */
    private fun syncLanguageWithDataStore() {
        val systemLang = LanguageUtils.getCurrentAppLanguage(this)
        lifecycleScope.launch {
            val savedLang = settingsRepository.settings.first().appLanguage
            if (systemLang != savedLang) settingsRepository.setAppLanguage(systemLang)
        }
    }
}

@Composable
private fun ResiscikApp(
    repository: SettingsRepository,
    history: HistoryRepository,
    releases: ReleaseViewModel,
    onReady: () -> Unit,
) {
    // Null until DataStore answers, so the default band count is known before the first frame.
    val settings: AppSettings = repository.settings.collectAsStateWithLifecycle(null).value ?: return
    SideEffect(onReady)

    CompositionLocalProvider(LocalAppSettings provides settings) {
        ResiscikTheme(theme = settings.theme, dynamicColor = settings.dynamicColor) {
            val calculator = rememberCalculatorState(settings.defaultBandCount)
            var screen by rememberSaveable { mutableStateOf(Screen.CALCULATOR) }
            BackHandler(enabled = screen != Screen.CALCULATOR) { screen = Screen.CALCULATOR }

            LaunchedEffect(calculator.editCount) {
                if (calculator.editCount == 0) return@LaunchedEffect
                delay(HISTORY_SETTLE_MS)
                if (calculator.status == InputStatus.Valid || calculator.status == InputStatus.Rounded) {
                    history.add(calculator.spec)
                }
            }

            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                AnimatedContent(
                    targetState = screen,
                    transitionSpec = {
                        val forward = targetState != Screen.CALCULATOR
                        val dir = if (forward) 1 else -1
                        val slide = spring<androidx.compose.ui.unit.IntOffset>(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow)
                        (slideInHorizontally(slide) { w -> dir * w / 4 } + fadeIn()) togetherWith
                            (slideOutHorizontally(slide) { w -> -dir * w / 4 } + fadeOut())
                    },
                    label = "screen",
                ) { current ->
                    when (current) {
                        Screen.CALCULATOR -> CalculatorScreen(
                            state = calculator,
                            settings = settings,
                            onOpenSettings = { screen = Screen.SETTINGS },
                            onOpenHistory = { screen = Screen.HISTORY },
                        )
                        Screen.HISTORY -> HistoryScreen(
                            repository = history,
                            onOpen = { spec ->
                                calculator.load(spec)
                                screen = Screen.CALCULATOR
                            },
                            onBack = { screen = Screen.CALCULATOR },
                        )
                        Screen.SETTINGS -> SettingsScreen(settings, repository, releases, onBack = { screen = Screen.CALCULATOR })
                    }
                }
            }

            // What's new / update available, one at a time, like Kick.
            val dialogs by releases.dialogs.collectAsStateWithLifecycle()
            dialogs.firstOrNull()?.let { request -> ReleaseDialog(request, releases::dismiss) }
        }
    }
}
