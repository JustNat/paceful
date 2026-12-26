package com.g3tech.paceful.domain.model.settings

enum class AppLanguage(val tag: String?) {
    SYSTEM(null),
    PORTUGUESE("pt"),
    ENGLISH("en");

    companion object {
        fun fromTag(tag: String?): AppLanguage =
            entries.firstOrNull { it.tag != null && tag != null && tag.startsWith(it.tag) } ?: SYSTEM
    }
}
