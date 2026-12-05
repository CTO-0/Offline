package com.offlinecodefixer

import com.offlinecodefixer.domain.engine.LanguageDetector
import com.offlinecodefixer.domain.engine.Levenshtein
import com.offlinecodefixer.domain.model.Language
import org.junit.Assert.assertEquals
import org.junit.Test

class LevenshteinAndDetectorTest {
    @Test fun levenshteinMatchesTypos() {
        assertEquals("return", Levenshtein.closestMatch("retrun", setOf("return", "raise", "range")))
        assertEquals("function", Levenshtein.closestMatch("functoin", setOf("function", "finally")))
        assertEquals("public", Levenshtein.closestMatch("pubilc", setOf("public", "private")))
    }

    @Test fun detectsAllLanguages() {
        assertEquals(Language.PYTHON, LanguageDetector.detect("def foo():\n    return 1"))
        assertEquals(Language.JAVASCRIPT, LanguageDetector.detect("const x = 1;\nconsole.log(x);"))
        assertEquals(Language.JAVA, LanguageDetector.detect("public class A { public static void main(String[] a){} }"))
        assertEquals(Language.KOTLIN, LanguageDetector.detect("fun main() { val x = 1 }"))
        assertEquals(Language.JSON, LanguageDetector.detect("""{"a": 1}"""))
        assertEquals(Language.HTML, LanguageDetector.detect("<div><span>hi</span></div>"))
    }
}
