package com.g3tech.paceful.domain.repositories

import com.g3tech.paceful.domain.model.StudiesSummary
import com.g3tech.paceful.domain.model.StudyDetails
import com.g3tech.paceful.domain.model.StudySummary
import com.g3tech.paceful.domain.model.StudyStatus
import com.g3tech.paceful.domain.model.Topic
import com.g3tech.paceful.domain.model.UnarchiveSubjectAction
import com.g3tech.paceful.domain.model.input.CreateTopic
import java.time.LocalDate
import com.g3tech.paceful.domain.model.input.CreateStudy
import com.g3tech.paceful.domain.model.input.GetStudiesQueryParams

interface StudyRepository {
    suspend fun registerStudy(study: CreateStudy): Result<Unit>
    suspend fun getStudiesSummary(): Result<StudiesSummary>
    suspend fun getStudies(params: GetStudiesQueryParams): Result<List<StudySummary>>
    suspend fun getStudiesDueThisWeekCount(): Result<Int>
    suspend fun getStudy(id: Long, archived: Boolean = false): Result<StudyDetails>
    suspend fun updateStudyName(id: Long, name: String): Result<Unit>
    suspend fun updateStudyDeadline(id: Long, deadline: LocalDate): Result<Unit>
    suspend fun updateStudyStartDate(id: Long, startDate: LocalDate): Result<Unit>
    suspend fun updateStudyStatus(id: Long, status: StudyStatus): Result<Unit>
    suspend fun updateStudySubject(id: Long, subjectId: Long?): Result<Unit>
    suspend fun archiveStudy(id: Long): Result<Unit>
    suspend fun addTopic(studyId: Long, topic: CreateTopic): Result<Topic>
    suspend fun updateTopicName(id: Long, name: String): Result<Unit>
    suspend fun updateTopicDeadline(id: Long, deadline: LocalDate?): Result<Unit>
    suspend fun deleteTopic(id: Long): Result<Unit>
    suspend fun unarchiveStudy(id: Long, subjectAction: UnarchiveSubjectAction = UnarchiveSubjectAction.NONE): Result<Unit>
}
