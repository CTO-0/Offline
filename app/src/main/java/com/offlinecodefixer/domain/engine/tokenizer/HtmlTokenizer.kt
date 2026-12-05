package com.offlinecodefixer.domain.engine.tokenizer

import com.offlinecodefixer.domain.engine.Token
import com.offlinecodefixer.domain.engine.TokenType
import com.offlinecodefixer.domain.engine.Tokenizer

class HtmlTokenizer : Tokenizer {
    override fun tokenize(code: String): List<Token> {
        val tokens = ArrayList<Token>(code.length / 4 + 16)
        var i = 0
        var line = 1
        var col = 1
        val n = code.length

        fun advance(count: Int = 1) {
            repeat(count) {
                if (i < n) {
                    if (code[i] == '\n') { line++; col = 1 } else col++
                    i++
                }
            }
        }

        while (i < n) {
            val start = i
            val startLine = line
            val startCol = col
            when {
                code.startsWith("<!--", i) -> {
                    val endIdx = code.indexOf("-->", i + 4)
                    val target = if (endIdx >= 0) endIdx + 3 else n
                    advance(target - i)
                    tokens.add(Token(TokenType.COMMENT, code.substring(start, i), start, i, startLine, startCol))
                }
                code[i] == '<' -> {
                    advance()
                    if (i < n && code[i] == '/') advance()
                    while (i < n && (code[i].isLetterOrDigit() || code[i] == '-' || code[i] == '!')) advance()
                    tokens.add(Token(TokenType.HTML_TAG, code.substring(start, i), start, i, startLine, startCol))
                }
                code[i] == '"' || code[i] == '\'' -> {
                    val q = code[i]
                    advance()
                    while (i < n && code[i] != q && code[i] != '\n') advance()
                    if (i < n && code[i] == q) advance()
                    tokens.add(Token(TokenType.STRING, code.substring(start, i), start, i, startLine, startCol))
                }
                code[i].isWhitespace() -> {
                    while (i < n && code[i].isWhitespace()) advance()
                    tokens.add(Token(TokenType.WHITESPACE, code.substring(start, i), start, i, startLine, startCol))
                }
                else -> {
                    advance()
                    tokens.add(Token(TokenType.UNKNOWN, code.substring(start, i), start, i, startLine, startCol))
                }
            }
        }
        return tokens
    }
}
