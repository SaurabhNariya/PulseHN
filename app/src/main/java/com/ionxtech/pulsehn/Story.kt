package com.ionxtech.pulsehn

// Single story item from the Hacker News Algolia front-page response.
data class Story(
    val id: String,
    val rank: Int,
    val title: String,
    val url: String,
    val domain: String,
    val author: String,
    val points: Int,
    val commentCount: Int,
    val createdAtSeconds: Long
) {
    // Converts Unix timestamp (seconds) into a short label like "15m ago" or "2h ago".
    fun formatTimeAgo(nowSeconds: Long = System.currentTimeMillis() / 1000L): String {
        val elapsed = (nowSeconds - createdAtSeconds).coerceAtLeast(0L)
        return when {
            elapsed < 60L -> "just now"
            elapsed < 3600L -> "${elapsed / 60L}m ago"
            elapsed < 86400L -> "${elapsed / 3600L}h ago"
            else -> "${elapsed / 86400L}d ago"
        }
    }
}
