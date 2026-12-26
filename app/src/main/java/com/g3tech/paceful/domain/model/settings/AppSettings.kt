package com.g3tech.paceful.domain.model.settings

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val studyLeadTime: NotificationLeadTime = NotificationLeadTime.ONE_DAY,
    val subjectLeadTime: NotificationLeadTime = NotificationLeadTime.ONE_DAY,
)
