package com.offlinecodefixer.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fileName: String,
    val language: String,
    val codePreview: String,
    val fullCode: String,
    val issueCount: Int,
    val timestampMillis: Long
)
