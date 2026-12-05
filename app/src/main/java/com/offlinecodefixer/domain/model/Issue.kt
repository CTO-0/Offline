package com.offlinecodefixer.domain.model

data class Issue(
    val id: String,
    val ruleId: String,
    val language: Language,
    val line: Int,
    val column: Int,
    val startOffset: Int,
    val endOffset: Int,
    val severity: Severity,
    val message: String,
    val suggestion: String,
    val isAutoFixable: Boolean,
    val metadata: Map<String, String> = emptyMap()
)
