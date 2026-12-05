package com.offlinecodefixer.domain.engine.tokenizer

import com.offlinecodefixer.domain.engine.Token
import com.offlinecodefixer.domain.engine.Tokenizer

class KotlinTokenizer : Tokenizer {
    companion object {
        val KEYWORDS = setOf(
            "fun", "val", "var", "class", "object", "interface", "data", "sealed", "enum",
            "if", "else", "when", "for", "while", "do", "return", "break", "continue",
            "try", "catch", "finally", "throw", "import", "package", "private", "public",
            "internal", "protected", "override", "open", "abstract", "companion", "suspend", "in", "is", "as"
        )
        val BUILTINS = setOf("println", "print", "listOf", "mutableListOf", "mapOf", "setOf", "String", "Int", "Boolean", "Unit")
        val BOOL_NULL = setOf("true", "false", "null")
    }
    override fun tokenize(code: String): List<Token> =
        CommonLexerUtils.scanCLike(code, KEYWORDS, BUILTINS, BOOL_NULL)
}
