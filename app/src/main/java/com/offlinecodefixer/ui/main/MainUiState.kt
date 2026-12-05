package com.offlinecodefixer.ui.main

import com.offlinecodefixer.domain.model.DiffLine
import com.offlinecodefixer.domain.model.EditorSettings
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language

data class MainUiState(
    val fileName: String = "sample.py",
    val code: String = "",
    val language: Language = Language.PYTHON,
    val autoDetectLanguage: Boolean = true,
    val issues: List<Issue> = emptyList(),
    val isAnalyzing: Boolean = false,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val diffPreview: List<DiffLine>? = null,
    val pendingFixedCode: String? = null,
    val statusMessage: String? = null,
    val settings: EditorSettings = EditorSettings()
)
