package com.offlinecodefixer.domain.engine.tokenizer

import com.offlinecodefixer.domain.engine.Token
import com.offlinecodefixer.domain.engine.Tokenizer

class JavaTokenizer : Tokenizer {
    companion object {
        val KEYWORDS = setOf(
            "public", "private", "protected", "class", "interface", "enum", "extends", "implements",
            "static", "final", "void", "int", "long", "double", "float", "boolean", "char", "byte",
            "if", "else", "for", "while", "do", "switch", "case", "default", "break", "continue",
            "return", "try", "catch", "finally", "throw", "throws", "new", "import", "package", "this", "super"
        )
        val BUILTINS = setOf("String", "System", "List", "Map", "Set", "ArrayList", "HashMap", "Override")
        val BOOL_NULL = setOf("true", "false", "null")
    }
    override fun tokenize(code: String): List<Token> =
        CommonLexerUtils.scanCLike(code, KEYWORDS, BUILTINS, BOOL_NULL)
}
