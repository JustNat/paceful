package com.g3tech.paceful.domain.repositories

import com.g3tech.paceful.domain.model.SubjectSummary
import com.g3tech.paceful.domain.model.input.GetSubjectsQueryParams
import com.g3tech.paceful.domain.model.input.subject.Subject
import com.g3tech.paceful.domain.model.input.subject.SubjectToSelect

import java.time.LocalDate

interface SubjectRepository {
    suspend fun registerSubject(subject: Subject): Result<Unit>
    suspend fun getSubjectsToSelect(): Result<List<SubjectToSelect>>
    suspend fun getSubjects(params: GetSubjectsQueryParams): Result<List<SubjectSummary>>
    suspend fun getSubjectsDueCount(startDate: LocalDate, endDate: LocalDate): Result<Int>
    suspend fun getSubject(id: Long, archived: Boolean = false): Result<SubjectSummary>
    suspend fun updateSubjectName(id: Long, name: String): Result<Unit>
    suspend fun updateSubjectDescription(id: Long, description: String?): Result<Unit>
    suspend fun updateSubjectDeadline(id: Long, deadline: LocalDate): Result<Unit>
    suspend fun archiveSubject(id: Long, archiveStudies: Boolean): Result<Unit>
    suspend fun unarchiveSubject(id: Long): Result<Unit>
}
