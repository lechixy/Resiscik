package com.lechixy.resiscik.ui.screens

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lechixy.resiscik.R
import com.lechixy.resiscik.data.AppSettings
import com.lechixy.resiscik.data.BodyStyle
import com.lechixy.resiscik.data.SettingsRepository
import com.lechixy.resiscik.data.ThemeMode
import com.lechixy.resiscik.util.LanguageUtils
import androidx.compose.ui.unit.sp
import com.lechixy.resiscik.ui.components.settings.SettingDropdown
import com.lechixy.resiscik.ui.components.settings.SettingSection
import com.lechixy.resiscik.ui.components.settings.SettingSwitch
import com.lechixy.resiscik.ui.components.settings.SettingsContentWidth
import com.lechixy.resiscik.ui.components.settings.SettingsTopBar
import kotlinx.coroutines.launch
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lechixy.resiscik.data.releases.GitHubRelease
import com.lechixy.resiscik.data.releases.ReleaseDialogMode
import com.lechixy.resiscik.data.releases.ReleaseDialogRequest
import com.lechixy.resiscik.data.releases.ReleaseViewModel
import com.lechixy.resiscik.ui.components.ReleaseDialog

@Composable
fun SettingsScreen(
    settings: AppSettings,
    repository: SettingsRepository,
    releases: ReleaseViewModel,
    onBack: () -> Unit,
) {
    val releaseState by releases.history.collectAsStateWithLifecycle()
    LaunchedEffect(releases) { releases.loadHistory() }
    var selectedRelease by remember { mutableStateOf<GitHubRelease?>(null) }
    val scope = rememberCoroutineScope()
    fun save(block: suspend SettingsRepository.() -> Unit) {
        scope.launch { repository.block() }
    }

    Scaffold(
        topBar = {
            SettingsTopBar(stringResource(R.string.settings), onBack) {
                TextButton(onClick = { save { reset() } }) { Text(stringResource(R.string.reset)) }
            }
        },
    ) { padding ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            // Two columns of sections on wide windows, one column otherwise.
            val twoColumns = maxWidth >= 840.dp
            val appearance: @Composable () -> Unit = { AppearanceSection(settings, ::save) }
            val resistor: @Composable () -> Unit = { ResistorSection(settings, ::save) }

            LazyColumn(
                modifier = Modifier.widthIn(max = if (twoColumns) 1200.dp else SettingsContentWidth).fillMaxSize(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 24.dp),
            ) {
                if (twoColumns) {
                    item("sections") {
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Box(Modifier.weight(1f)) { appearance() }
                            Box(Modifier.weight(1f)) { resistor() }
                        }
                    }
                } else {
                    item("appearance") { appearance() }
                    item("resistor") { resistor() }
                }
                aboutSection(releaseState, onRetry = { releases.loadHistory(retry = true) }) { selectedRelease = it }
            }
        }
    }
    selectedRelease?.let { release ->
        val mode = if (release == releaseState.update) ReleaseDialogMode.UpdateAvailable else ReleaseDialogMode.WhatsNew
        ReleaseDialog(ReleaseDialogRequest(mode, release)) { selectedRelease = null }
    }
}

@Composable
private fun AppearanceSection(settings: AppSettings, save: (suspend SettingsRepository.() -> Unit) -> Unit) {
    val context = LocalContext.current
    SettingSection(stringResource(R.string.settings_appearance), description = stringResource(R.string.settings_appearance_description)) {
        SettingDropdown(
            title = stringResource(R.string.settings_app_language),
            value = settings.appLanguage,
            options = listOf(
                LanguageUtils.SYSTEM to stringResource(R.string.theme_system),
                "en" to "English",
                "tr" to "Türkçe",
            ),
            onValueChange = { v ->
                save { setAppLanguage(v) }
                LanguageUtils.updateAppLocale(context, v)
            },
            icon = R.drawable.ic_translate,
        )
        SettingDropdown(
            title = stringResource(R.string.settings_theme),
            value = settings.theme,
            options = listOf(
                ThemeMode.SYSTEM to stringResource(R.string.theme_system),
                ThemeMode.LIGHT to stringResource(R.string.theme_light),
                ThemeMode.DARK to stringResource(R.string.theme_dark),
                ThemeMode.AMOLED to stringResource(R.string.theme_amoled),
            ),
            onValueChange = { v -> save { setTheme(v) } },
            icon = R.drawable.ic_dark_mode,
        )
        val dynamicSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        SettingSwitch(
            title = stringResource(R.string.settings_dynamic_color),
            description = stringResource(
                if (dynamicSupported) R.string.settings_dynamic_color_description else R.string.settings_dynamic_color_unsupported,
            ),
            checked = settings.dynamicColor && dynamicSupported,
            onCheckedChange = { v -> save { setDynamicColor(v) } },
            enabled = dynamicSupported,
            icon = R.drawable.ic_palette,
        )
        SettingSwitch(
            title = stringResource(R.string.settings_animated_name),
            description = stringResource(R.string.settings_animated_name_description),
            checked = settings.animatedAppName,
            onCheckedChange = { v -> save { setAnimatedAppName(v) } },
            icon = R.drawable.ic_bolt,
        )
    }
}

@Composable
private fun ResistorSection(settings: AppSettings, save: (suspend SettingsRepository.() -> Unit) -> Unit) {
    SettingSection(stringResource(R.string.settings_resistor), description = stringResource(R.string.settings_resistor_description)) {
        SettingDropdown(
            title = stringResource(R.string.settings_default_bands),
            description = stringResource(R.string.settings_default_bands_description),
            value = settings.defaultBandCount,
            options = listOf(4, 5, 6).map { it to stringResource(R.string.bands_n, it) },
            onValueChange = { v -> save { setDefaultBandCount(v) } },
            icon = R.drawable.ic_tune,
        )
        SettingDropdown(
            title = stringResource(R.string.settings_body_color),
            description = stringResource(R.string.settings_body_color_description),
            value = settings.bodyStyle,
            options = listOf(
                BodyStyle.BEIGE to stringResource(R.string.body_beige),
                BodyStyle.BLUE to stringResource(R.string.body_blue),
            ),
            onValueChange = { v -> save { setBodyStyle(v) } },
            icon = R.drawable.ic_format_color_fill,
        )
        SettingSwitch(
            title = stringResource(R.string.settings_color_names),
            description = stringResource(R.string.settings_color_names_description),
            checked = settings.showColorNames,
            onCheckedChange = { v -> save { setShowColorNames(v) } },
            icon = R.drawable.ic_label,
        )
        SettingSwitch(
            title = stringResource(R.string.settings_haptics),
            description = stringResource(R.string.settings_haptics_description),
            checked = settings.haptics,
            onCheckedChange = { v -> save { setHaptics(v) } },
            icon = R.drawable.ic_vibration,
        )
    }
}
