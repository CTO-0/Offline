package com.offlinecodefixer.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.offlinecodefixer.domain.model.Language

@Composable
fun SamplePickerDialog(onSelect: (Language) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Load Broken Sample") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Language.entries.forEach { lang ->
                    ListItem(headlineContent = { Text(lang.displayName) }, modifier = Modifier.clickable { onSelect(lang) }.padding(vertical = 2.dp))
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
