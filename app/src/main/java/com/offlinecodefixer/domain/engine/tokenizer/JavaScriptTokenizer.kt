package com.offlinecodefixer.domain.engine.tokenizer

import com.offlinecodefixer.domain.engine.Token
import com.offlinecodefixer.domain.engine.Tokenizer

class JavaScriptTokenizer : Tokenizer {
    companion object {
        val KEYWORDS = setOf(
            "const", "let", "var", "function", "return", "if", "else", "for", "while",
            "do", "switch", "case", "default", "break", "continue", "try", "catch",
            "finally", "throw", "class", "extends", "import", "export", "from", "new",
            "typeof", "instanceof", "async", "await", "in", "of"
        )
        val BUILTINS = setOf("console", "Math", "JSON", "Array", "Object", "String", "Number", "Promise", "parseInt", "parseFloat")
        val BOOL_NULL = setOf("true", "false", "null", "undefined")
    }
    override fun tokenize(code: String): List<Token> =
        CommonLexerUtils.scanCLike(code, KEYWORDS, BUILTINS, BOOL_NULL, allowBacktickStrings = true)
}
