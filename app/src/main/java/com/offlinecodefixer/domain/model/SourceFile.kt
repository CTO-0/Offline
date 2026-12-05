package com.offlinecodefixer.domain.model

data class SourceFile(
    val content: String,
    val language: Language,
    val fileName: String = "untitled"
) {
    val lines: List<String> by lazy(LazyThreadSafetyMode.NONE) {
        if (content.isEmpty()) listOf("") else content.split('\n')
    }

    val lineStartOffsets: IntArray by lazy(LazyThreadSafetyMode.NONE) {
        val list = ArrayList<Int>(lines.size)
        list.add(0)
        for (i in content.indices) {
            if (content[i] == '\n') {
                list.add(i + 1)
            }
        }
        list.toIntArray()
    }

    fun offsetToLineColumn(offset: Int): Pair<Int, Int> {
        val clamped = offset.coerceIn(0, content.length)
        val starts = lineStartOffsets
        var lo = 0
        var hi = starts.size - 1
        while (lo <= hi) {
            val mid = (lo + hi) ushr 1
            if (starts[mid] <= clamped) {
                lo = mid + 1
            } else {
                hi = mid - 1
            }
        }
        val lineIdx = hi.coerceAtLeast(0)
        val col = clamped - starts[lineIdx] + 1
        return (lineIdx + 1) to col
    }

    fun lineEndOffset(oneBasedLine: Int): Int {
        val idx = (oneBasedLine - 1).coerceIn(0, lines.lastIndex)
        return lineStartOffsets[idx] + lines[idx].length
    }

    fun lineStartOffset(oneBasedLine: Int): Int {
        val idx = (oneBasedLine - 1).coerceIn(0, lines.lastIndex)
        return lineStartOffsets[idx]
    }
}
