package com.offlinecodefixer.domain.model

enum class Language(val displayName: String, val extensions: List<String>) {
    PYTHON("Python", listOf("py")),
    JAVASCRIPT("JavaScript", listOf("js", "mjs", "cjs")),
    JAVA("Java", listOf("java")),
    KOTLIN("Kotlin", listOf("kt", "kts")),
    JSON("JSON", listOf("json")),
    HTML("HTML", listOf("html", "htm"));

    companion object {
        fun fromExtension(ext: String?): Language? {
            if (ext.isNullOrBlank()) return null
            val clean = ext.trim().lowercase().removePrefix(".")
            return entries.firstOrNull { clean in it.extensions }
        }
    }
}
