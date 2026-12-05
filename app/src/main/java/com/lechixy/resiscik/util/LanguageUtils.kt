package com.lechixy.resiscik.util

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

/** Same approach as Kick: LocaleManager on Android 13+, AppCompat below it. */
object LanguageUtils {
    const val SYSTEM = "system"

    fun updateAppLocale(context: Context, languageTag: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val localeManager = context.getSystemService(Context.LOCALE_SERVICE) as? LocaleManager
            localeManager?.applicationLocales =
                if (languageTag == SYSTEM || languageTag.isEmpty()) LocaleList.getEmptyLocaleList()
                else LocaleList.forLanguageTags(languageTag)
        } else {
            AppCompatDelegate.setApplicationLocales(
                if (languageTag == SYSTEM || languageTag.isEmpty()) LocaleListCompat.getEmptyLocaleList()
                else LocaleListCompat.forLanguageTags(languageTag),
            )
        }
        (context as? Activity)?.recreate()
    }

    /** The language chosen for this app, or [SYSTEM] when it follows the device. */
    fun getCurrentAppLanguage(context: Context): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val locales = (context.getSystemService(Context.LOCALE_SERVICE) as? LocaleManager)?.applicationLocales
            if (locales == null || locales.isEmpty) SYSTEM else locales.get(0).language
        } else {
            val appLocales = AppCompatDelegate.getApplicationLocales()
            if (appLocales.isEmpty) SYSTEM else appLocales.get(0)?.language ?: SYSTEM
        }
    }
}
