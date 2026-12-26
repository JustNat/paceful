package com.g3tech.paceful.data

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import com.g3tech.paceful.domain.model.settings.AppLanguage

interface AppLanguageController {
    /** Per-app language needs [LocaleManager], available from Android 13. */
    val isSupported: Boolean
    fun current(): AppLanguage
    fun set(language: AppLanguage)
}

class AppLanguageControllerImpl(private val context: Context) : AppLanguageController {

    override val isSupported: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    override fun current(): AppLanguage {
        if (!isSupported) return AppLanguage.SYSTEM
        val locales = context.getSystemService(LocaleManager::class.java).applicationLocales
        return if (locales.isEmpty) AppLanguage.SYSTEM else AppLanguage.fromTag(locales[0].toLanguageTag())
    }

    override fun set(language: AppLanguage) {
        if (!isSupported) return
        context.getSystemService(LocaleManager::class.java).applicationLocales =
            language.tag?.let { LocaleList.forLanguageTags(it) } ?: LocaleList.getEmptyLocaleList()
    }
}
