package com.offlinecodefixer.domain.engine

import com.offlinecodefixer.domain.model.DiffLine
import com.offlinecodefixer.domain.model.DiffType
import kotlin.math.max

object DiffGenerator {
    fun diff(oldText: String, newText: String): List<DiffLine> {
        val oldLines = if (oldText.isEmpty()) emptyList() else oldText.split('\n')
        val newLines = if (newText.isEmpty()) emptyList() else newText.split('\n')
        val m = oldLines.size
        val n = newLines.size
        val dp = Array(m + 1) { IntArray(n + 1) }

        for (i in m - 1 downTo 0) {
            for (j in n - 1 downTo 0) {
                dp[i][j] = if (oldLines[i] == newLines[j]) dp[i + 1][j + 1] + 1
                else max(dp[i + 1][j], dp[i][j + 1])
            }
        }

        val result = mutableListOf<DiffLine>()
        var i = 0
        var j = 0
        while (i < m && j < n) {
            when {
                oldLines[i] == newLines[j] -> {
                    result.add(DiffLine(DiffType.UNCHANGED, i + 1, j + 1, oldLines[i]))
                    i++; j++
                }
                dp[i + 1][j] >= dp[i][j + 1] -> {
                    result.add(DiffLine(DiffType.REMOVED, i + 1, null, oldLines[i]))
                    i++
                }
                else -> {
                    result.add(DiffLine(DiffType.ADDED, null, j + 1, newLines[j]))
                    j++
                }
            }
        }
        while (i < m) { result.add(DiffLine(DiffType.REMOVED, i + 1, null, oldLines[i])); i++ }
        while (j < n) { result.add(DiffLine(DiffType.ADDED, null, j + 1, newLines[j])); j++ }
        return result
    }
}
