package com.offlinecodefixer.domain.engine

import kotlin.math.abs
import kotlin.math.min

object Levenshtein {
    fun distance(a: String, b: String, maxDistance: Int = 2): Int {
        if (a == b) return 0
        if (abs(a.length - b.length) > maxDistance) return maxDistance + 1
        val m = a.length
        val n = b.length
        var prev = IntArray(n + 1) { it }
        var curr = IntArray(n + 1)
        for (i in 1..m) {
            curr[0] = i
            var rowMin = curr[0]
            for (j in 1..n) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = min(
                    min(curr[j - 1] + 1, prev[j] + 1),
                    prev[j - 1] + cost
                )
                if (curr[j] < rowMin) rowMin = curr[j]
            }
            if (rowMin > maxDistance) return maxDistance + 1
            val tmp = prev
            prev = curr
            curr = tmp
        }
        return prev[n]
    }

    fun closestMatch(word: String, candidates: Set<String>, maxDist: Int = 2): String? {
        if (word.length < 3 || word in candidates) return null
        var best: String? = null
        var bestDist = maxDist + 1
        var tie = false
        for (candidate in candidates) {
            val d = distance(word, candidate, maxDist)
            if (d < bestDist) {
                bestDist = d
                best = candidate
                tie = false
            } else if (d == bestDist && d <= maxDist) {
                tie = true
            }
        }
        return if (!tie && bestDist <= maxDist) best else null
    }
}
