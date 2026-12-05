package com.offlinecodefixer.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.offlinecodefixer.domain.engine.Rule
import com.offlinecodefixer.domain.model.AppThemeMode
import com.offlinecodefixer.domain.model.EditorSettings

@Composable
fun SettingsDialog(
    settings: EditorSettings,
    rules: List<Rule>,
    onIndentChange: (Int) -> Unit,
    onThemeChange: (AppThemeMode) -> Unit,
    onToggleRule: (String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Settings") },
        text = {
            LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Text("Theme", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppThemeMode.entries.forEach { mode ->
                            FilterChip(selected = settings.themeMode == mode, onClick = { onThemeChange(mode) }, label = { Text(mode.label) })
                        }
                    }
                }
                item {
                    Text("Indentation Size", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(2, 4, 8).forEach { size ->
                            FilterChip(selected = settings.indentSize == size, onClick = { onIndentChange(size) }, label = { Text("$size spaces") })
                        }
                    }
                }
                item { Text("Rules", style = MaterialTheme.typography.titleSmall) }
                items(rules, key = { it.id }) { rule ->
                    val enabled = rule.id !in settings.disabledRuleIds
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${rule.language.displayName}: ${rule.title}", style = MaterialTheme.typography.bodyMedium)
                            Text(rule.id, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = enabled, onCheckedChange = { onToggleRule(rule.id, it) })
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}
