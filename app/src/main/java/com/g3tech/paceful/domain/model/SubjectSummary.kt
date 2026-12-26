package com.g3tech.paceful.domain.model

import java.time.LocalDate

data class SubjectSummary(
    val id: Long,
    val name: String,
    val description: String?,
    val deadline: LocalDate,
    val totalStudies: Int,
    val doneStudies: Int,
    val pendingStudies: Int,
    val topicsCount: Int,
    val nextStudyDeadline: LocalDate?,
) {
    val progress: Float
        get() = if (totalStudies == 0) 0f else doneStudies.toFloat() / totalStudies
}
