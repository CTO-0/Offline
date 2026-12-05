package com.offlinecodefixer.domain.engine.tokenizer

import com.offlinecodefixer.domain.engine.Token
import com.offlinecodefixer.domain.engine.Tokenizer

class JsonTokenizer : Tokenizer {
    override fun tokenize(code: String): List<Token> =
        CommonLexerUtils.scanCLike(code, emptySet(), emptySet(), setOf("true", "false", "null"))
}
