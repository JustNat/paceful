package com.g3tech.paceful.data.db.entities

import com.g3tech.paceful.domain.model.SubjectSummary
import java.time.LocalDate

data class SubjectWithStats(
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
    fun toModel() = SubjectSummary(
        id = id,
        name = name,
        description = description,
        deadline = deadline,
        totalStudies = totalStudies,
        doneStudies = doneStudies,
        pendingStudies = pendingStudies,
        topicsCount = topicsCount,
        nextStudyDeadline = nextStudyDeadline,
    )
}
