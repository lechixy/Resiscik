package com.lechixy.resiscik.data

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode { SYSTEM, LIGHT, DARK, AMOLED }

enum class BodyStyle { BEIGE, BLUE }

data class AppSettings(
    val appLanguage: String = "system",
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val defaultBandCount: Int = 4,
    val bodyStyle: BodyStyle = BodyStyle.BEIGE,
    val showColorNames: Boolean = true,
    val haptics: Boolean = true,
    val animatedAppName: Boolean = true,
)

/** Current settings for components deep in the tree, like [com.lechixy.resiscik.ui.components.ColoredAppText]. */
val LocalAppSettings = compositionLocalOf { AppSettings() }

internal val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(context: Context) {
    private val store = context.applicationContext.dataStore

    private object Keys {
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val THEME = stringPreferencesKey("theme")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val DEFAULT_BANDS = intPreferencesKey("default_band_count")
        val BODY_STYLE = stringPreferencesKey("body_style")
        val SHOW_COLOR_NAMES = booleanPreferencesKey("show_color_names")
        val HAPTICS = booleanPreferencesKey("haptics")
        val ANIMATED_APP_NAME = booleanPreferencesKey("animated_app_name")
        val LAST_USED_VERSION = stringPreferencesKey("last_used_version")
    }

    val settings: Flow<AppSettings> = store.data.map { p ->
        val d = AppSettings()
        AppSettings(
            appLanguage = p[Keys.APP_LANGUAGE] ?: d.appLanguage,
            theme = p[Keys.THEME]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: d.theme,
            dynamicColor = p[Keys.DYNAMIC_COLOR] ?: d.dynamicColor,
            defaultBandCount = (p[Keys.DEFAULT_BANDS] ?: d.defaultBandCount).coerceIn(4, 6),
            bodyStyle = p[Keys.BODY_STYLE]?.let { runCatching { BodyStyle.valueOf(it) }.getOrNull() } ?: d.bodyStyle,
            showColorNames = p[Keys.SHOW_COLOR_NAMES] ?: d.showColorNames,
            haptics = p[Keys.HAPTICS] ?: d.haptics,
            animatedAppName = p[Keys.ANIMATED_APP_NAME] ?: d.animatedAppName,
        )
    }

    suspend fun setAppLanguage(v: String) = store.edit { it[Keys.APP_LANGUAGE] = v }
    suspend fun setTheme(v: ThemeMode) = store.edit { it[Keys.THEME] = v.name }
    suspend fun setDynamicColor(v: Boolean) = store.edit { it[Keys.DYNAMIC_COLOR] = v }
    suspend fun setDefaultBandCount(v: Int) = store.edit { it[Keys.DEFAULT_BANDS] = v }
    suspend fun setBodyStyle(v: BodyStyle) = store.edit { it[Keys.BODY_STYLE] = v.name }
    suspend fun setShowColorNames(v: Boolean) = store.edit { it[Keys.SHOW_COLOR_NAMES] = v }
    suspend fun setHaptics(v: Boolean) = store.edit { it[Keys.HAPTICS] = v }
    suspend fun setAnimatedAppName(v: Boolean) = store.edit { it[Keys.ANIMATED_APP_NAME] = v }
    /** Saves the running version; true when it differs from last launch (first launch included), like Kick. */
    suspend fun recordStartupVersion(version: String): Boolean {
        fun normalize(value: String) = value.trim().trimStart('v', 'V')
        var show = false
        store.edit { p ->
            val previous = p[Keys.LAST_USED_VERSION].orEmpty()
            show = previous.isBlank() || !normalize(previous).equals(normalize(version), ignoreCase = true)
            p[Keys.LAST_USED_VERSION] = version
        }
        return show
    }

    /** Resets every setting but keeps the language and the history. */
    suspend fun reset() = store.edit { p ->
        listOf(Keys.THEME, Keys.DYNAMIC_COLOR, Keys.DEFAULT_BANDS, Keys.BODY_STYLE, Keys.SHOW_COLOR_NAMES, Keys.HAPTICS,
            Keys.ANIMATED_APP_NAME)
            .forEach { p.remove(it) }
    }
}
