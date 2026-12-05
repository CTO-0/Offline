package com.offlinecodefixer.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.offlinecodefixer.domain.engine.Tokenizer
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Severity

@Composable
fun CodeEditorView(
    code: String,
    onCodeChange: (String) -> Unit,
    tokenizer: Tokenizer,
    issues: List<Issue>,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    var fontSizeSp by remember { mutableFloatStateOf(14f) }
    val verticalScroll = rememberScrollState()
    val horizontalScroll = rememberScrollState()

    val highlighted = remember(code, tokenizer, issues, isDarkTheme) {
        SyntaxHighlighter.highlight(code, tokenizer, issues, isDarkTheme)
    }
    val visualTransformation = remember(highlighted) {
        VisualTransformation { _ -> TransformedText(highlighted, OffsetMapping.Identity) }
    }

    val lineCount = remember(code) { if (code.isEmpty()) 1 else code.count { it == '\n' } + 1 }
    val issueLines = remember(issues) {
        issues.groupBy { it.line }.mapValues { (_, list) -> list.minByOrNull { it.severity.ordinal }?.severity }
    }

    val lineHeightSp = (fontSizeSp * 1.45f).sp
    val textStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = fontSizeSp.sp,
        lineHeight = lineHeightSp,
        color = if (isDarkTheme) Color(0xFFEEFFFF) else Color(0xFF212121)
    )
    val gutterBg = if (isDarkTheme) Color(0xFF1E222A) else Color(0xFFECEFF1)
    val editorBg = if (isDarkTheme) Color(0xFF14161B) else Color(0xFFFFFFFF)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(editorBg)
            .pointerInput(Unit) {
                detectTransformGestures { _, _, zoom, _ ->
                    if (zoom != 1f) fontSizeSp = (fontSizeSp * zoom).coerceIn(10f, 28f)
                }
            }
    ) {
        Row(modifier = Modifier.fillMaxSize().verticalScroll(verticalScroll)) {
            Column(
                modifier = Modifier.background(gutterBg).padding(horizontal = 8.dp, vertical = 12.dp).widthIn(min = 36.dp)
            ) {
                for (lineNum in 1..lineCount) {
                    val sev = issueLines[lineNum]
                    val numColor = when (sev) {
                        Severity.ERROR -> MaterialTheme.colorScheme.error
                        Severity.WARNING -> Color(0xFFF9A825)
                        Severity.INFO -> MaterialTheme.colorScheme.primary
                        null -> Color.Gray
                    }
                    Text(
                        text = lineNum.toString(),
                        style = textStyle.copy(color = numColor, textAlign = TextAlign.End),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            BasicTextField(
                value = code,
                onValueChange = onCodeChange,
                textStyle = textStyle,
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                visualTransformation = visualTransformation,
                modifier = Modifier.weight(1f).horizontalScroll(horizontalScroll).padding(12.dp)
            )
        }
    }
}
