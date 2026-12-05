package com.offlinecodefixer.ui.editor

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.offlinecodefixer.domain.engine.Token
import com.offlinecodefixer.domain.engine.TokenType
import com.offlinecodefixer.domain.engine.Tokenizer
import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Severity

object SyntaxHighlighter {
    data class Palette(
        val keyword: Color,
        val string: Color,
        val number: Color,
        val comment: Color,
        val tagOrKey: Color,
        val errorUnderline: Color,
        val warningUnderline: Color,
        val defaultText: Color
    )

    fun palette(darkTheme: Boolean): Palette = if (darkTheme) {
        Palette(
            keyword = Color(0xFFC792EA),
            string = Color(0xFFC3E88D),
            number = Color(0xFFF78C6C),
            comment = Color(0xFF676E95),
            tagOrKey = Color(0xFF82AAFF),
            errorUnderline = Color(0x55FF5252),
            warningUnderline = Color(0x44FFD740),
            defaultText = Color(0xFFEEFFFF)
        )
    } else {
        Palette(
            keyword = Color(0xFF7B1FA2),
            string = Color(0xFF2E7D32),
            number = Color(0xFFD84315),
            comment = Color(0xFF78909C),
            tagOrKey = Color(0xFF1565C0),
            errorUnderline = Color(0x44D32F2F),
            warningUnderline = Color(0x44F9A825),
            defaultText = Color(0xFF212121)
        )
    }

    private const val MAX_HIGHLIGHT_CHARS = 150_000

    fun highlight(text: String, tokenizer: Tokenizer, issues: List<Issue>, darkTheme: Boolean): AnnotatedString {
        val pal = palette(darkTheme)
        if (text.length > MAX_HIGHLIGHT_CHARS) return AnnotatedString(text)
        val builder = AnnotatedString.Builder(text)
        val tokens: List<Token> = tokenizer.tokenize(text)
        for (token in tokens) {
            val style = when (token.type) {
                TokenType.KEYWORD, TokenType.BOOLEAN_OR_NULL -> SpanStyle(color = pal.keyword, fontWeight = FontWeight.SemiBold)
                TokenType.STRING -> SpanStyle(color = pal.string)
                TokenType.NUMBER -> SpanStyle(color = pal.number)
                TokenType.COMMENT -> SpanStyle(color = pal.comment, fontStyle = FontStyle.Italic)
                TokenType.HTML_TAG, TokenType.BUILTIN -> SpanStyle(color = pal.tagOrKey)
                else -> null
            }
            if (style != null && token.start < token.end && token.end <= text.length) {
                builder.addStyle(style, token.start, token.end)
            }
        }
        for (issue in issues) {
            val s = issue.startOffset.coerceIn(0, text.length)
            val e = issue.endOffset.coerceIn(s, text.length)
            if (s < e) {
                val bg = when (issue.severity) {
                    Severity.ERROR -> pal.errorUnderline
                    Severity.WARNING -> pal.warningUnderline
                    Severity.INFO -> Color.Transparent
                }
                if (bg != Color.Transparent) builder.addStyle(SpanStyle(background = bg), s, e)
            }
        }
        return builder.toAnnotatedString()
    }
}
