package com.dailyplazaa.pos.core.platform.locale

import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import java.util.Locale

/**
 * Persists and applies per-app locale (English "en" / Hindi "hi") across API 26–36
 * with zero extra AppCompat dependency.
 */
object LocaleHelper {
    private const val PREFS_NAME = "dailyplazaa_locale_prefs"
    private const val KEY_LANG = "app_language_code"
    private const val KEY_ONBOARDING_DONE = "startup_onboarding_done"

    const val LANG_ENGLISH = "en"
    const val LANG_HINDI = "hi"

    fun getSavedLanguage(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_LANG, null)
        return if (saved == LANG_ENGLISH) LANG_ENGLISH else LANG_HINDI
    }

    fun isOnboardingDone(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_ONBOARDING_DONE, false)

    fun markOnboardingDone(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ONBOARDING_DONE, true)
            .apply()
    }

    fun saveLanguage(context: Context, languageCode: String) {
        val normalized = if (languageCode == LANG_HINDI) LANG_HINDI else LANG_ENGLISH
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANG, normalized)
            .commit()
    }

    fun wrapContext(base: Context): Context {
        val lang = getSavedLanguage(base)
        val locale = Locale.forLanguageTag(lang)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration).apply {
            setLocale(locale)
            setLocales(LocaleList(locale))
        }
        return base.createConfigurationContext(config)
    }
}
