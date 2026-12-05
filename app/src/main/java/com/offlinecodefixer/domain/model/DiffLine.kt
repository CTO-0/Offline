package com.offlinecodefixer.domain.model

enum class DiffType { UNCHANGED, ADDED, REMOVED }

data class DiffLine(
    val type: DiffType,
    val oldLineNumber: Int?,
    val newLineNumber: Int?,
    val text: String
)
