package com.example.data

enum class LoveLevel(val key: String) {
    MACAAN("macaan"),
    WAALI("waali"),
    QOSOL("qosol");

    companion object {
        fun fromKey(key: String?): LoveLevel =
            entries.firstOrNull { it.key == key } ?: WAALI
    }
}

enum class ThemeMode(val key: String) {
    DARK("dark"),
    LIGHT("light"),
    AUTO("auto");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: DARK
    }
}

enum class ReplyCategory(val key: String) {
    LOVE("love"),
    SMART("smart"),
    STUDY("study"),
    WRITE("write");

    companion object {
        fun fromKey(key: String?): ReplyCategory =
            entries.firstOrNull { it.key == key } ?: LOVE
    }
}

enum class AppTab {
    HOME,
    CHAT,
    HISTORY,
    SETTINGS
}

data class AiReplyResult(
    val text: String,
    val category: ReplyCategory,
    val isSample: Boolean
)
