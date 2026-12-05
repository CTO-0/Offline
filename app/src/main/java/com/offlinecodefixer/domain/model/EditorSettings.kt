package com.offlinecodefixer.domain.model

data class EditorSettings(
    val indentSize: Int = 4,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val disabledRuleIds: Set<String> = emptySet()
)
