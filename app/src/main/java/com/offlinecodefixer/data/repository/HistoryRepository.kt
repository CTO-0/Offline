package com.offlinecodefixer.data.repository

import com.offlinecodefixer.data.local.HistoryDao
import com.offlinecodefixer.data.local.HistoryEntity
import com.offlinecodefixer.domain.model.Language
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HistoryRepository @Inject constructor(
    private val dao: HistoryDao
) {
    fun observeHistory(): Flow<List<HistoryEntity>> = dao.observeRecent()

    suspend fun recordSnapshot(fileName: String, language: Language, code: String, issueCount: Int) {
        dao.insert(
            HistoryEntity(
                fileName = fileName,
                language = language.name,
                codePreview = code.lineSequence().take(2).joinToString(" ").take(120),
                fullCode = code.take(200_000),
                issueCount = issueCount,
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun clear() = dao.clearAll()
}
