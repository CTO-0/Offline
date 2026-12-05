package com.offlinecodefixer.ui.main

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.ui.components.*
import com.offlinecodefixer.ui.editor.CodeEditorView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel, isDarkTheme: Boolean) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val history by viewModel.historyList.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showLangMenu by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showSamples by remember { mutableStateOf(false) }

    val openLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) viewModel.openFile(uri) }
    val saveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri -> if (uri != null) viewModel.saveFile(uri) }

    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let { snackbarHostState.showSnackbar(it); viewModel.clearStatus() }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("OfflineCodeFixer") },
                actions = {
                    IconButton(onClick = { viewModel.undo() }, enabled = state.canUndo) { Icon(Icons.Default.Undo, "Undo") }
                    IconButton(onClick = { viewModel.redo() }, enabled = state.canRedo) { Icon(Icons.Default.Redo, "Redo") }
                    IconButton(onClick = { openLauncher.launch(arrayOf("*/*")) }) { Icon(Icons.Default.FolderOpen, "Open") }
                    IconButton(onClick = { saveLauncher.launch(state.fileName) }) { Icon(Icons.Default.Save, "Save") }
                    IconButton(onClick = { showHistory = true }) { Icon(Icons.Default.History, "History") }
                    IconButton(onClick = { showSettings = true }) { Icon(Icons.Default.Settings, "Settings") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box {
                    OutlinedButton(onClick = { showLangMenu = true }) {
                        Text(if (state.autoDetectLanguage) "Auto: ${state.language.displayName}" else state.language.displayName)
                    }
                    DropdownMenu(expanded = showLangMenu, onDismissRequest = { showLangMenu = false }) {
                        DropdownMenuItem(text = { Text("Auto-Detect") }, onClick = { viewModel.selectLanguage(null); showLangMenu = false })
                        Language.entries.forEach { lang ->
                            DropdownMenuItem(text = { Text(lang.displayName) }, onClick = { viewModel.selectLanguage(lang); showLangMenu = false })
                        }
                    }
                }
                OutlinedButton(onClick = { showSamples = true }) { Icon(Icons.Default.Code, null) }
                OutlinedButton(onClick = { viewModel.formatCode() }) { Icon(Icons.Default.FormatIndentIncrease, "Format") }
                Button(onClick = { viewModel.analyze() }, enabled = !state.isAnalyzing) {
                    Icon(Icons.Default.PlayArrow, null)
                    Text("Analyze")
                }
            }
            CodeEditorView(
                code = state.code,
                onCodeChange = viewModel::onCodeChange,
                tokenizer = viewModel.tokenizerFor(state.language),
                issues = state.issues,
                isDarkTheme = isDarkTheme,
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
            HorizontalDivider()
            IssuesPanel(
                issues = state.issues,
                onApplyFix = viewModel::previewSingleFix,
                onFixAll = viewModel::previewFixAll,
                modifier = Modifier.heightIn(min = 120.dp, max = 260.dp)
            )
        }
    }

    state.diffPreview?.let { DiffPreviewDialog(it, viewModel::confirmPendingFix, viewModel::dismissDiffPreview) }
    if (showHistory) HistoryDialog(history, { viewModel.restoreFromHistory(it); showHistory = false }, viewModel::clearHistory) { showHistory = false }
    if (showSettings) SettingsDialog(state.settings, viewModel.allRules(), viewModel::setIndentSize, viewModel::setThemeMode, viewModel::toggleRule) { showSettings = false }
    if (showSamples) SamplePickerDialog({ viewModel.loadSample(it); showSamples = false }) { showSamples = false }
}
