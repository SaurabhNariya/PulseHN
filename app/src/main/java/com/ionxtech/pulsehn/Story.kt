package com.ionxtech.pulsehn

/**
 * Represents one front-page story returned by the Hacker News Algolia API.
 */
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
