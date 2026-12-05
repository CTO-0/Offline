package com.offlinecodefixer.domain.engine.tokenizer

import com.offlinecodefixer.domain.engine.Token
import com.offlinecodefixer.domain.engine.TokenType
import com.offlinecodefixer.domain.engine.Tokenizer

class PythonTokenizer : Tokenizer {
    companion object {
        val KEYWORDS = setOf(
            "def", "class", "if", "elif", "else", "for", "while", "break", "continue",
            "return", "import", "from", "as", "pass", "raise", "try", "except",
            "finally", "with", "yield", "lambda", "in", "is", "not", "and", "or",
            "global", "nonlocal", "assert", "del", "async", "await"
        )
        val BUILTINS = setOf(
            "print", "len", "range", "int", "str", "float", "list", "dict", "set",
            "tuple", "bool", "input", "open", "enumerate", "zip", "map", "filter",
            "sum", "min", "max", "abs", "sorted", "type", "isinstance", "super"
        )
        val BOOL_NULL = setOf("True", "False", "None")
    }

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
            val c = code[i]
            val start = i
            val startLine = line
            val startCol = col

            when {
                c.isWhitespace() -> {
                    while (i < n && code[i].isWhitespace()) advance()
                    tokens.add(Token(TokenType.WHITESPACE, code.substring(start, i), start, i, startLine, startCol))
                }
                c == '#' -> {
                    while (i < n && code[i] != '\n') advance()
                    tokens.add(Token(TokenType.COMMENT, code.substring(start, i), start, i, startLine, startCol))
                }
                c == '"' || c == '\'' -> {
                    val triple = i + 2 < n && code[i + 1] == c && code[i + 2] == c
                    if (triple) {
                        advance(3)
                        while (i + 2 < n && !(code[i] == c && code[i + 1] == c && code[i + 2] == c)) {
                            if (code[i] == '\\' && i + 1 < n) advance(2) else advance()
                        }
                        if (i + 2 < n) advance(3) else advance(n - i)
                    } else {
                        advance()
                        while (i < n) {
                            if (code[i] == '\\' && i + 1 < n) advance(2)
                            else if (code[i] == c) { advance(); break }
                            else if (code[i] == '\n') break
                            else advance()
                        }
                    }
                    tokens.add(Token(TokenType.STRING, code.substring(start, i), start, i, startLine, startCol))
                }
                c.isDigit() -> {
                    while (i < n && (code[i].isLetterOrDigit() || code[i] == '.' || code[i] == '_')) advance()
                    tokens.add(Token(TokenType.NUMBER, code.substring(start, i), start, i, startLine, startCol))
                }
                c.isLetter() || c == '_' -> {
                    while (i < n && (code[i].isLetterOrDigit() || code[i] == '_')) advance()
                    val word = code.substring(start, i)
                    val type = when {
                        word in BOOL_NULL -> TokenType.BOOLEAN_OR_NULL
                        word in KEYWORDS -> TokenType.KEYWORD
                        word in BUILTINS -> TokenType.BUILTIN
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
