package com.example.moneytrackerai.core.locale

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.example.moneytrackerai.core.model.AppLanguage
import java.util.Locale

object AppLocaleManager {

    fun applyLanguage(
        context: Context,
        language: AppLanguage,
    ) {
        Locale.setDefault(Locale.forLanguageTag(language.code))
        AppCompatDelegate.setApplicationLocales(
            LocaleListCompat.forLanguageTags(language.code)
        )
        updateConfiguration(context, language)
        if (context.applicationContext !== context) {
            updateConfiguration(context.applicationContext, language)
        }
    }

    fun localizedConfiguration(
        baseConfiguration: Configuration,
        language: AppLanguage,
    ): Configuration {
        return Configuration(baseConfiguration).apply {
            val locale = Locale.forLanguageTag(language.code)
            setLocale(locale)
            setLocales(android.os.LocaleList(locale))
        }
    }
    private fun updateConfiguration(
        context: Context,
        language: AppLanguage,
    ) {
        val configuration = localizedConfiguration(context.resources.configuration, language)
        context.resources.updateConfiguration(configuration, context.resources.displayMetrics)
    }
}
