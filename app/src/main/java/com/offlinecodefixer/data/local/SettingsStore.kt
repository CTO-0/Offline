package com.offlinecodefixer.data.local

import android.content.Context
import com.offlinecodefixer.domain.model.AppThemeMode
import com.offlinecodefixer.domain.model.EditorSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsStore @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences("offline_code_fixer_prefs", Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<EditorSettings> = _settings.asStateFlow()

    private fun load(): EditorSettings {
        val indent = prefs.getInt("indent_size", 4)
        val themeName = prefs.getString("theme_mode", AppThemeMode.SYSTEM.name) ?: AppThemeMode.SYSTEM.name
        val theme = runCatching { AppThemeMode.valueOf(themeName) }.getOrDefault(AppThemeMode.SYSTEM)
        val disabled = prefs.getStringSet("disabled_rules", emptySet())?.toSet() ?: emptySet()
        return EditorSettings(indent, theme, disabled)
    }

    fun update(transform: (EditorSettings) -> EditorSettings) {
        val next = transform(_settings.value)
        prefs.edit()
            .putInt("indent_size", next.indentSize)
            .putString("theme_mode", next.themeMode.name)
            .putStringSet("disabled_rules", next.disabledRuleIds)
            .apply()
        _settings.value = next
    }
}
