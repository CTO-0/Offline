package com.offlinecodefixer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.offlinecodefixer.domain.model.DiffLine
import com.offlinecodefixer.domain.model.DiffType

@Composable
fun DiffPreviewDialog(diffLines: List<DiffLine>, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Diff Preview") },
        text = {
            LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp)) {
                items(diffLines) { line ->
                    val bg = when (line.type) {
                        DiffType.ADDED -> Color(0x334CAF50)
                        DiffType.REMOVED -> Color(0x33F44336)
                        DiffType.UNCHANGED -> Color.Transparent
                    }
                    val prefix = when (line.type) {
                        DiffType.ADDED -> "+ "
                        DiffType.REMOVED -> "- "
                        DiffType.UNCHANGED -> "  "
                    }
                    Column(modifier = Modifier.fillMaxWidth().background(bg).padding(horizontal = 6.dp, vertical = 2.dp)) {
                        Text("$prefix${line.text}", fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = { Button(onClick = onConfirm) { Text("Apply") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
