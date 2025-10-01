package com.example.tftguide.util

object FuzzyMatch {
    fun bestMatch(input: String, candidates: Collection<String>, tolerance: Int = 2): String? {
        val normalized = input.lowercase()
        var best: String? = null
        var bestScore = Int.MAX_VALUE
        for (candidate in candidates) {
            val score = distance(normalized, candidate.lowercase())
            if (score < bestScore) {
                bestScore = score
                best = candidate
            }
        }
        return if (bestScore <= tolerance) best else null
    }

    fun distance(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        return dp[a.length][b.length]
    }
}
