package com.offlinecodefixer

import com.offlinecodefixer.domain.engine.DiffGenerator
import com.offlinecodefixer.domain.engine.formatter.*
import com.offlinecodefixer.domain.model.DiffType
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.ui.main.UndoRedoManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormatterAndUndoRedoTest {
    @Test fun formattersProduceCleanIndentation() {
        assertEquals("def f():\n  return 1", PythonFormatter().format("def f():\n\treturn 1", 2))
        assertEquals("{\n  \"a\": 1\n}", JsonFormatter().format("""{"a":1}""", 2))
        assertEquals("fun a() {\n    val x = 1\n}", BraceLanguageFormatter(Language.KOTLIN).format("fun a() {\nval x = 1\n}", 4))
        assertEquals("<div>\n  <p>hi</p>\n</div>", HtmlFormatter().format("<div>\n<p>hi</p>\n</div>", 2))
    }

    @Test fun undoRedoAndDiffWork() {
        val mgr = UndoRedoManager()
        mgr.recordBeforeChange("v1")
        mgr.recordBeforeChange("v2")
        assertEquals("v2", mgr.undo("v3"))
        assertEquals("v1", mgr.undo("v2"))
        assertEquals("v2", mgr.redo("v1"))

        val diff = DiffGenerator.diff("a\nb", "a\nc")
        assertTrue(diff.any { it.type == DiffType.REMOVED && it.text == "b" })
        assertTrue(diff.any { it.type == DiffType.ADDED && it.text == "c" })
    }
}
