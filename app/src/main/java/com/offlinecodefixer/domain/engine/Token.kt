package com.offlinecodefixer.domain.engine

enum class TokenType {
    KEYWORD,
    BUILTIN,
    BOOLEAN_OR_NULL,
    IDENTIFIER,
    STRING,
    NUMBER,
    COMMENT,
    OPERATOR,
    DELIMITER,
    HTML_TAG,
    WHITESPACE,
    UNKNOWN
}

data class Token(
    val type: TokenType,
    val text: String,
    val start: Int,
    val end: Int,
    val line: Int,
    val column: Int
)

interface Tokenizer {
    fun tokenize(code: String): List<Token>
}
