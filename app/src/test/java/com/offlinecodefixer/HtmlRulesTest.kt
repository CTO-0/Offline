package com.offlinecodefixer

import com.offlinecodefixer.TestHelpers.assertDetectsNonFixable
import com.offlinecodefixer.TestHelpers.assertFixes
import com.offlinecodefixer.domain.engine.rules.html.*
import com.offlinecodefixer.domain.model.Language
import org.junit.Test

class HtmlRulesTest {
    private val html = Language.HTML

    @Test fun unclosedTags() {
        val r = HtmlUnclosedTagRule()
        assertFixes(r, html, "<div><p>hi</div>", "<div><p>hi</p>")
        assertFixes(r, html, "<span>hello", "<span>hello</span>")
        assertFixes(r, html, "<div></div></div>", "<div></div>")
    }

    @Test fun unquotedAttributes() {
        val r = HtmlUnquotedAttributeRule()
        assertFixes(r, html, "<div class=box></div>", "<div class=\"box\"></div>")
        assertFixes(r, html, "<a href=index.html></a>", "<a href=\"index.html\"></a>")
        assertFixes(r, html, "<input type=text>", "<input type=\"text\">")
    }

    @Test fun deprecatedTags() {
        val r = HtmlDeprecatedTagRule()
        assertDetectsNonFixable(r, html, "<center>Title</center>")
        assertDetectsNonFixable(r, html, "<font color=\"red\">Hi</font>")
        assertDetectsNonFixable(r, html, "<marquee>News</marquee>")
    }
}
