package com.offlinecodefixer.ui.main

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.offlinecodefixer.data.local.HistoryEntity
import com.offlinecodefixer.data.local.SettingsStore
import com.offlinecodefixer.data.repository.FileStorageHelper
import com.offlinecodefixer.data.repository.HistoryRepository
import com.offlinecodefixer.domain.engine.*
import com.offlinecodefixer.domain.engine.formatter.FormatterRegistry
import com.offlinecodefixer.domain.engine.tokenizer.*
import com.offlinecodefixer.domain.model.AppThemeMode
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.sample.SampleCodeLibrary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val orchestrator: AnalysisOrchestrator,
    private val ruleRegistry: RuleRegistry,
    private val formatterRegistry: FormatterRegistry,
    private val historyRepository: HistoryRepository,
    private val fileStorageHelper: FileStorageHelper,
    private val settingsStore: SettingsStore
) : ViewModel() {

    private val undoRedo = UndoRedoManager()
    private val _uiState = MutableStateFlow(
        MainUiState(
            code = SampleCodeLibrary.sampleFor(Language.PYTHON),
            language = Language.PYTHON,
            settings = settingsStore.settings.value
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()
    val historyList: StateFlow<List<HistoryEntity>> = historyRepository.observeHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            settingsStore.settings.collect { s -> _uiState.update { it.copy(settings = s) } }
        }
    }

    fun allRules(): List<Rule> = ruleRegistry.getAllRules()

    fun tokenizerFor(language: Language): Tokenizer = when (language) {
        Language.PYTHON -> PythonTokenizer()
        Language.JAVASCRIPT -> JavaScriptTokenizer()
        Language.JAVA -> JavaTokenizer()
        Language.KOTLIN -> KotlinTokenizer()
        Language.JSON -> JsonTokenizer()
        Language.HTML -> HtmlTokenizer()
    }

    fun onCodeChange(newCode: String) {
        val current = _uiState.value
        if (newCode == current.code) return
        undoRedo.recordBeforeChange(current.code)
        val detected = if (current.autoDetectLanguage) LanguageDetector.detect(newCode, current.fileName) else current.language
        _uiState.update { it.copy(code = newCode, language = detected, canUndo = undoRedo.canUndo(), canRedo = undoRedo.canRedo()) }
    }

    fun selectLanguage(language: Language?) {
        _uiState.update {
            if (language == null) it.copy(autoDetectLanguage = true, language = LanguageDetector.detect(it.code, it.fileName))
            else it.copy(autoDetectLanguage = false, language = language)
        }
    }

    fun loadSample(language: Language) {
        undoRedo.recordBeforeChange(_uiState.value.code)
        _uiState.update {
            it.copy(
                fileName = "sample.${language.extensions.first()}",
                code = SampleCodeLibrary.sampleFor(language),
                language = language,
                autoDetectLanguage = false,
                issues = emptyList(),
                canUndo = undoRedo.canUndo(),
                canRedo = undoRedo.canRedo()
            )
        }
        analyze()
    }

    fun analyze() {
        val snapshot = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzing = true) }
            val source = SourceFile(snapshot.code, snapshot.language, snapshot.fileName)
            val issues = orchestrator.analyze(source, snapshot.settings.disabledRuleIds)
            historyRepository.recordSnapshot(snapshot.fileName, snapshot.language, snapshot.code, issues.size)
            _uiState.update { it.copy(isAnalyzing = false, issues = issues, statusMessage = "Found ${issues.size} issue(s)") }
        }
    }

    fun previewSingleFix(issue: Issue) {
        val snapshot = _uiState.value
        val source = SourceFile(snapshot.code, snapshot.language, snapshot.fileName)
        val edit = orchestrator.fixIssue(source, issue) ?: return
        val fixed = TextEditApplier.applySingle(snapshot.code, edit)
        _uiState.update { it.copy(diffPreview = DiffGenerator.diff(snapshot.code, fixed), pendingFixedCode = fixed) }
    }

    fun previewFixAll() {
        val snapshot = _uiState.value
        viewModelScope.launch {
            val source = SourceFile(snapshot.code, snapshot.language, snapshot.fileName)
            val fixed = orchestrator.fixAll(source, snapshot.issues, snapshot.settings.disabledRuleIds)
            if (fixed == snapshot.code) {
                _uiState.update { it.copy(statusMessage = "No auto-fixable issues remaining.") }
                return@launch
            }
            _uiState.update { it.copy(diffPreview = DiffGenerator.diff(snapshot.code, fixed), pendingFixedCode = fixed) }
        }
    }

    fun confirmPendingFix() {
        val pending = _uiState.value.pendingFixedCode ?: return
        undoRedo.recordBeforeChange(_uiState.value.code)
        _uiState.update {
            it.copy(code = pending, diffPreview = null, pendingFixedCode = null, canUndo = undoRedo.canUndo(), canRedo = undoRedo.canRedo(), statusMessage = "Fix applied")
        }
        analyze()
    }

    fun dismissDiffPreview() = _uiState.update { it.copy(diffPreview = null, pendingFixedCode = null) }

    fun formatCode() {
        val snapshot = _uiState.value
        val formatted = formatterRegistry.format(snapshot.language, snapshot.code, snapshot.settings.indentSize)
        if (formatted != snapshot.code) {
            undoRedo.recordBeforeChange(snapshot.code)
            _uiState.update { it.copy(code = formatted, canUndo = undoRedo.canUndo(), canRedo = undoRedo.canRedo(), statusMessage = "Formatted ${snapshot.language.displayName}") }
        }
    }

    fun undo() {
        val prev = undoRedo.undo(_uiState.value.code) ?: return
        _uiState.update { it.copy(code = prev, canUndo = undoRedo.canUndo(), canRedo = undoRedo.canRedo()) }
    }

    fun redo() {
        val next = undoRedo.redo(_uiState.value.code) ?: return
        _uiState.update { it.copy(code = next, canUndo = undoRedo.canUndo(), canRedo = undoRedo.canRedo()) }
    }

    fun openFile(uri: Uri) {
        viewModelScope.launch {
            fileStorageHelper.readUri(uri)
                .onSuccess { (name, text) ->
                    undoRedo.clear()
                    val lang = LanguageDetector.detect(text, name)
                    _uiState.update { it.copy(fileName = name, code = text, language = lang, issues = emptyList(), canUndo = false, canRedo = false, statusMessage = "Opened $name") }
                    analyze()
                }
                .onFailure { err -> _uiState.update { it.copy(statusMessage = err.message ?: "Failed to open file") } }
        }
    }

    fun saveFile(uri: Uri) {
        val content = _uiState.value.code
        viewModelScope.launch {
            fileStorageHelper.writeUri(uri, content)
                .onSuccess { _uiState.update { it.copy(statusMessage = "Saved file") } }
                .onFailure { err -> _uiState.update { it.copy(statusMessage = err.message ?: "Save failed") } }
        }
    }

    fun restoreFromHistory(entity: HistoryEntity) {
        undoRedo.recordBeforeChange(_uiState.value.code)
        val lang = runCatching { Language.valueOf(entity.language) }.getOrDefault(Language.PYTHON)
        _uiState.update { it.copy(fileName = entity.fileName, language = lang, code = entity.fullCode, canUndo = undoRedo.canUndo(), canRedo = undoRedo.canRedo(), statusMessage = "Restored ${entity.fileName}") }
        analyze()
    }

    fun clearHistory() { viewModelScope.launch { historyRepository.clear() } }
    fun setIndentSize(size: Int) = settingsStore.update { it.copy(indentSize = size.coerceIn(2, 8)) }
    fun setThemeMode(mode: AppThemeMode) = settingsStore.update { it.copy(themeMode = mode) }
    fun toggleRule(ruleId: String, enabled: Boolean) = settingsStore.update { s ->
        s.copy(disabledRuleIds = if (enabled) s.disabledRuleIds - ruleId else s.disabledRuleIds + ruleId)
    }
    fun clearStatus() = _uiState.update { it.copy(statusMessage = null) }
}
