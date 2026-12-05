package com.offlinecodefixer

import com.offlinecodefixer.TestHelpers.assertDetectsNonFixable
import com.offlinecodefixer.TestHelpers.assertFixes
import com.offlinecodefixer.domain.engine.rules.common.UnbalancedBracketsRule
import com.offlinecodefixer.domain.engine.rules.common.UnclosedQuotesRule
import com.offlinecodefixer.domain.engine.rules.python.*
import com.offlinecodefixer.domain.engine.tokenizer.PythonTokenizer
import com.offlinecodefixer.domain.model.Language
import org.junit.Test

class PythonRulesTest {
    private val py = Language.PYTHON
    private val tok = PythonTokenizer()

    @Test fun bracketsRule() {
        val r = UnbalancedBracketsRule(py, tok)
        assertFixes(r, py, "print((1 + 2)", "print((1 + 2))")
        assertFixes(r, py, "arr = [1, 2)", "arr = [1, 2]")
        assertFixes(r, py, "x = 1)", "x = 1")
    }

    @Test fun quotesRule() {
        val r = UnclosedQuotesRule(py, tok)
        assertFixes(r, py, "s = \"hello", "s = \"hello\"")
        assertFixes(r, py, "s = 'world", "s = 'world'")
        assertFixes(r, py, "doc = \"\"\"abc", "doc = \"\"\"abc\"\"\"")
    }

    @Test fun missingColonRule() {
        val r = PythonMissingColonRule()
        assertFixes(r, py, "def foo()\n    pass", "def foo():\n    pass")
        assertFixes(r, py, "if x > 0\n    print(x)", "if x > 0:\n    print(x)")
        assertFixes(r, py, "for i in range(3)\n    print(i)", "for i in range(3):\n    print(i)")
    }

    @Test fun indentationRule() {
        val r = PythonIndentationRule()
        assertFixes(r, py, "def f():\n\treturn 1", "def f():\n    return 1")
        assertFixes(r, py, "if True:\nprint(1)", "if True:\n    print(1)")
        assertFixes(r, py, "if True:\n   x = 1", "if True:\n    x = 1")
    }

    @Test fun keywordTypoRule() {
        val r = PythonKeywordTypoRule()
        assertFixes(r, py, "dfe f():\n    pass", "def f():\n    pass")
        assertFixes(r, py, "    retrun 1", "    return 1")
        assertFixes(r, py, "pirnt(1)", "print(1)")
    }

    @Test fun assignmentInConditionRule() {
        val r = PythonAssignmentInConditionRule()
        assertFixes(r, py, "if x = 1:", "if x == 1:")
        assertFixes(r, py, "elif name = 'a':", "elif name == 'a':")
        assertFixes(r, py, "while count = 0:", "while count == 0:")
    }

    @Test fun unusedImportAndVarRule() {
        val r = PythonUnusedOrUndefinedRule()
        assertFixes(r, py, "import os\nprint(1)", "print(1)")
        assertFixes(r, py, "import sys\nx = 2\nprint(x)", "x = 2\nprint(x)")
        assertFixes(r, py, "import json\ny = 3", "y = 3")
        assertDetectsNonFixable(r, py, "unused_var = 42\nprint(1)")
    }

    @Test fun unreachableCodeRule() {
        val r = PythonUnreachableCodeRule()
        assertDetectsNonFixable(r, py, "def f():\n    return 1\n    x = 2")
        assertDetectsNonFixable(r, py, "def g():\n    raise ValueError()\n    print(1)")
        assertDetectsNonFixable(r, py, "for i in [1]:\n    break\n    print(i)")
    }
}
