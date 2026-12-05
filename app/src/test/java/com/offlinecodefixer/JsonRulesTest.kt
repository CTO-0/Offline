package com.offlinecodefixer

import com.offlinecodefixer.TestHelpers.assertFixes
import com.offlinecodefixer.domain.engine.rules.json.*
import com.offlinecodefixer.domain.model.Language
import org.junit.Test

class JsonRulesTest {
    private val json = Language.JSON

    @Test fun trailingComma() {
        val r = JsonTrailingCommaRule()
        assertFixes(r, json, """{"a": 1,}""", """{"a": 1}""")
        assertFixes(r, json, """[1, 2,]""", """[1, 2]""")
        assertFixes(r, json, "{\n  \"k\": true,\n}", "{\n  \"k\": true\n}")
    }

    @Test fun singleQuotes() {
        val r = JsonSingleQuotesRule()
        assertFixes(r, json, """{'a': 1}""", """{"a": 1}""")
        assertFixes(r, json, """{"a": 'b'}""", """{"a": "b"}""")
        assertFixes(r, json, """['x', 'y']""", """["x", "y"]""")
    }

    @Test fun unquotedKeys() {
        val r = JsonUnquotedKeyRule()
        assertFixes(r, json, """{a: 1}""", """{"a": 1}""")
        assertFixes(r, json, """{name: "Bob"}""", """{"name": "Bob"}""")
        assertFixes(r, json, """{ok: true, count: 2}""", """{"ok": true, "count": 2}""")
    }

    @Test fun missingComma() {
        val r = JsonMissingCommaRule()
        assertFixes(r, json, "{\n\"a\": 1\n\"b\": 2\n}", "{\n\"a\": 1,\n\"b\": 2\n}")
        assertFixes(r, json, "[\n1\n2\n]", "[\n1,\n2\n]")
        assertFixes(r, json, "{\n\"x\": true\n\"y\": false\n}", "{\n\"x\": true,\n\"y\": false\n}")
    }
}
