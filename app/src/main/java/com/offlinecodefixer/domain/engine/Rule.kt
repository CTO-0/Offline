package com.offlinecodefixer.domain.engine

import com.offlinecodefixer.domain.model.Issue
import com.offlinecodefixer.domain.model.Language
import com.offlinecodefixer.domain.model.SourceFile
import com.offlinecodefixer.domain.model.TextEdit

interface Rule {
    val id: String
    val language: Language
    val title: String get() = id
    val description: String get() = ""
    fun check(source: SourceFile): List<Issue>
    fun fix(source: SourceFile, issue: Issue): TextEdit?
}
