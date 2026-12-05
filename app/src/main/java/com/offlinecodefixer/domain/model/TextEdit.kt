package com.offlinecodefixer.domain.model

data class TextEdit(
    val startOffset: Int,
    val endOffset: Int,
    val replacement: String,
    val description: String = ""
)
