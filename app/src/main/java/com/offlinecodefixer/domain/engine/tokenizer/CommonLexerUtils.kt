package com.offlinecodefixer.domain.engine.tokenizer

import com.offlinecodefixer.domain.engine.Token
import com.offlinecodefixer.domain.engine.TokenType

object CommonLexerUtils {
    fun scanCLike(
        code: String,
        keywords: Set<String>,
        builtins: Set<String>,
        boolNulls: Set<String>,
        allowBacktickStrings: Boolean = false
    ): List<Token> {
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
            val c = code[i]
            val start = i
            val startLine = line
            val startCol = col

            when {
                c.isWhitespace() -> {
                    while (i < n && code[i].isWhitespace()) advance()
                    tokens.add(Token(TokenType.WHITESPACE, code.substring(start, i), start, i, startLine, startCol))
                }
                c == '/' && i + 1 < n && code[i + 1] == '/' -> {
                    while (i < n && code[i] != '\n') advance()
                    tokens.add(Token(TokenType.COMMENT, code.substring(start, i), start, i, startLine, startCol))
                }
                c == '/' && i + 1 < n && code[i + 1] == '*' -> {
                    advance(2)
                    while (i + 1 < n && !(code[i] == '*' && code[i + 1] == '/')) advance()
                    if (i + 1 < n) advance(2) else advance(n - i)
                    tokens.add(Token(TokenType.COMMENT, code.substring(start, i), start, i, startLine, startCol))
                }
                c == '"' || c == '\'' || (allowBacktickStrings && c == '`') -> {
                    val quote = c
                    advance()
                    while (i < n) {
                        val ch = code[i]
                        if (ch == '\\' && i + 1 < n) advance(2)
                        else if (ch == quote) { advance(); break }
                        else if (ch == '\n' && quote != '`') break
                        else advance()
                    }
                    tokens.add(Token(TokenType.STRING, code.substring(start, i), start, i, startLine, startCol))
                }
                c.isDigit() -> {
                    while (i < n && (code[i].isLetterOrDigit() || code[i] == '.' || code[i] == '_')) advance()
                    tokens.add(Token(TokenType.NUMBER, code.substring(start, i), start, i, startLine, startCol))
                }
                c.isLetter() || c == '_' || c == '$' -> {
                    while (i < n && (code[i].isLetterOrDigit() || code[i] == '_' || code[i] == '$')) advance()
                    val word = code.substring(start, i)
                    val type = when {
                        word in boolNulls -> TokenType.BOOLEAN_OR_NULL
                        word in keywords -> TokenType.KEYWORD
                        word in builtins -> TokenType.BUILTIN
                        else -> TokenType.IDENTIFIER
                    }
                    tokens.add(Token(type, word, start, i, startLine, startCol))
                }
                c in "()[]{};:,." -> {
                    advance()
                    tokens.add(Token(TokenType.DELIMITER, code.substring(start, i), start, i, startLine, startCol))
                }
                else -> {
                    advance()
                    tokens.add(Token(TokenType.OPERATOR, code.substring(start, i), start, i, startLine, startCol))
                }
            }
        }
        return tokens
    }
}
