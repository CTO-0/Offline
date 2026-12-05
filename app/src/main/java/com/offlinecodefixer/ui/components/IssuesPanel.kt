package com.offlinecodefixer.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Severity

@Composable
fun IssuesPanel(
    issues: List<Issue>,
    onApplyFix: (Issue) -> Unit,
    onFixAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth().padding(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Issues (${issues.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            if (issues.any { it.isAutoFixable }) {
                Button(onClick = onFixAll) { Text("Fix All") }
            }
        }
        if (issues.isEmpty()) {
            Text("No issues detected.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(issues, key = { it.id }) { issue ->
                    val badgeColor = when (issue.severity) {
                        Severity.ERROR -> MaterialTheme.colorScheme.error
                        Severity.WARNING -> Color(0xFFF57F17)
                        Severity.INFO -> MaterialTheme.colorScheme.primary
                    }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${issue.severity.label} • L${issue.line}:C${issue.column}", color = badgeColor, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Text(issue.ruleId, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(issue.message, style = MaterialTheme.typography.bodyMedium)
                            Text("Fix: ${issue.suggestion}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (issue.isAutoFixable) {
                                OutlinedButton(onClick = { onApplyFix(issue) }, modifier = Modifier.padding(top = 6.dp)) { Text("Apply Fix") }
                            } else {
                                AssistChip(onClick = {}, label = { Text("Manual review required") }, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
