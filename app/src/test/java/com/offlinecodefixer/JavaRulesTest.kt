package com.offlinecodefixer

import com.offlinecodefixer.TestHelpers.assertDetectsNonFixable
import com.offlinecodefixer.TestHelpers.assertFixes
import com.offlinecodefixer.domain.engine.rules.java.*
import com.offlinecodefixer.domain.model.Language
import org.junit.Test

class JavaRulesTest {
    private val java = Language.JAVA

    @Test fun missingSemicolon() {
        val r = JavaMissingSemicolonRule()
        assertFixes(r, java, "int x = 1", "int x = 1;")
        assertFixes(r, java, "return x", "return x;")
        assertFixes(r, java, "System.out.println(x)", "System.out.println(x);")
    }

    @Test fun assignmentInCondition() {
        val r = JavaAssignmentInConditionRule()
        assertFixes(r, java, "if (x = 1) {}", "if (x == 1) {}")
        assertFixes(r, java, "while (flag = true) {}", "while (flag == true) {}")
        assertFixes(r, java, "if (a = b) {}", "if (a == b) {}")
    }

    @Test fun keywordTypo() {
        val r = JavaKeywordTypoRule()
        assertFixes(r, java, "pubilc class A {}", "public class A {}")
        assertFixes(r, java, "pritave int x;", "private int x;")
        assertFixes(r, java, "retrun 0;", "return 0;")
    }

    @Test fun unusedImportAndEmptyCatch() {
        val u = JavaUnusedImportRule()
        assertFixes(u, java, "import java.util.List;\nclass A {}", "class A {}")
        assertFixes(u, java, "import java.util.Map;\nclass B {}", "class B {}")
        assertFixes(u, java, "import java.io.File;\nclass C {}", "class C {}")

        val e = JavaEmptyCatchAndUnreachableRule()
        assertDetectsNonFixable(e, java, "try { a(); } catch (Exception ex) {}")
        assertDetectsNonFixable(e, java, "try { b(); } catch (IOException ex) { }")
        assertDetectsNonFixable(e, java, "try { c(); } catch (Throwable t) {\n}")
    }
}
