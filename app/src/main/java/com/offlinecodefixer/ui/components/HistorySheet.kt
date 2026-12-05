package com.offlinecodefixer.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.offlinecodefixer.data.local.HistoryEntity

@Composable
fun HistoryDialog(items: List<HistoryEntity>, onSelect: (HistoryEntity) -> Unit, onClear: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Local History") },
        text = {
            if (items.isEmpty()) Text("No analysis history yet.")
            else LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(items, key = { it.id }) { item ->
                    Card(modifier = Modifier.fillMaxWidth().clickable { onSelect(item) }) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(item.fileName, style = MaterialTheme.typography.titleSmall)
                                Text("${item.language} • ${item.issueCount} issues", style = MaterialTheme.typography.labelSmall)
                            }
                            Text(item.codePreview, maxLines = 1, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        dismissButton = { if (items.isNotEmpty()) TextButton(onClick = onClear) { Text("Clear") } }
    )
}
