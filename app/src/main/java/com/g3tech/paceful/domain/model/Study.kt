package com.g3tech.paceful.domain.model

import java.time.LocalDate

data class Study(
    val id: Long,
    val name: String,
    val status: StudyStatus,
    val deadline: LocalDate,
    val startDate: LocalDate = LocalDate.now()
)
