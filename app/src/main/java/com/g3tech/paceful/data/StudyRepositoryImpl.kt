package com.g3tech.paceful.data

import com.g3tech.paceful.data.db.daos.StudyDao
import com.g3tech.paceful.data.db.daos.SubjectDao
import com.g3tech.paceful.data.db.entities.toDbEntity
import com.g3tech.paceful.domain.model.StudiesSummary
import com.g3tech.paceful.domain.model.StudyDetails
import com.g3tech.paceful.domain.model.Topic
import com.g3tech.paceful.domain.model.UnarchiveSubjectAction
import com.g3tech.paceful.domain.model.input.CreateTopic
import java.time.LocalDate
import com.g3tech.paceful.domain.model.StudySummary
import com.g3tech.paceful.domain.model.StudyStatus
import com.g3tech.paceful.domain.model.input.CreateStudy
import com.g3tech.paceful.domain.model.input.GetStudiesQueryParams
import com.g3tech.paceful.domain.repositories.StudyRepository

class StudyRepositoryImpl(
    private val studyDao: StudyDao,
    private val subjectDao: SubjectDao
) : StudyRepository {

    override suspend fun registerStudy(study: CreateStudy): Result<Unit> {
        val formattedStudy = study.toDbEntity()
        val formattedTopics = study.topics?.map { it.toDbEntity() }

        try {
            if (!formattedTopics.isNullOrEmpty()) {
                studyDao.insertStudyWithTopics(formattedStudy, formattedTopics)
            } else {
                studyDao.insertStudy(formattedStudy)
            }
            return Result.success(Unit)
        } catch (err: Exception) {
            return Result.failure(err)
        }

    }

    override suspend fun getStudiesSummary(): Result<StudiesSummary> {
        try {
            val summarySubjects = subjectDao.getSummarySubjects()

            val subjectsIds = summarySubjects.map { it.id }
            val urgentStudies = studyDao.getUrgentStudies()
            val overdueStudies = studyDao.getOverdueStudies()
            val studiesWithSubject = studyDao.getStudiesWithSubjects(subjectsIds = subjectsIds)
            val studiesSummaryNumbers = studyDao.getStudiesSummaryNumbers()

            val studiesWithoutSubjects = if (studiesWithSubject.isEmpty()) {
                studyDao.getStudiesWithoutSubjects()
            } else null

            val studiesSummary = StudiesSummary(
                subjects = summarySubjects,
                urgentStudies = urgentStudies.map { it.toModel() },
                overdueStudies = overdueStudies.map { it.toModel() },
                studiesWithSubjects = studiesWithSubject.map { it.toModel() },
                studiesSummaryNumbers = studiesSummaryNumbers.map { it.toModel() },
                studiesWithoutSubjects = studiesWithoutSubjects?.map { it.toModel() }
            )
            return Result.success(studiesSummary)
        } catch (err: Exception) {
            return Result.failure(err)
        }
    }

    override suspend fun getStudies(params: GetStudiesQueryParams): Result<List<StudySummary>> {
        return try {
            val statusIds = if (params.statuses.isEmpty())
                StudyStatus.entries.map { it.id }
            else
                params.statuses.map { it.id }

            val studies = studyDao.getStudies(
                statusIds = statusIds,
                searchQuery = if (params.searchQuery.isNullOrBlank()) null else params.searchQuery,
                startDate = params.startDate?.toString(),
                endDate = params.endDate?.toString(),
                subjectId = params.subjectId,
                limit = params.pageSize,
                offset = params.page * params.pageSize,
                archived = params.archived,
            ).map { it.toModel() }
            Result.success(studies)
        } catch (err: Exception) {
            Result.failure(err)
        }
    }

    override suspend fun getStudiesDueThisWeekCount(): Result<Int> {
        return try {
            Result.success(studyDao.getStudiesDueThisWeekCount())
        } catch (err: Exception) {
            Result.failure(err)
        }
    }

    override suspend fun getStudy(id: Long, archived: Boolean): Result<StudyDetails> = runCatchingDb {
        studyDao.getStudyDetails(id, archived)?.toModel()
            ?: throw NoSuchElementException("Study $id not found")
    }

    override suspend fun updateStudyName(id: Long, name: String): Result<Unit> =
        runCatchingDb { studyDao.updateName(id, name) }

    override suspend fun updateStudyDeadline(id: Long, deadline: LocalDate): Result<Unit> =
        runCatchingDb { studyDao.updateDeadline(id, deadline) }

    override suspend fun updateStudyStartDate(id: Long, startDate: LocalDate): Result<Unit> =
        runCatchingDb { studyDao.updateStartDate(id, startDate) }

    override suspend fun updateStudyStatus(id: Long, status: StudyStatus): Result<Unit> =
        runCatchingDb { studyDao.updateStatus(id, status.id) }

    override suspend fun updateStudySubject(id: Long, subjectId: Long?): Result<Unit> =
        runCatchingDb { studyDao.updateSubject(id, subjectId) }

    override suspend fun archiveStudy(id: Long): Result<Unit> =
        runCatchingDb { studyDao.archiveStudy(id) }

    override suspend fun addTopic(studyId: Long, topic: CreateTopic): Result<Topic> = runCatchingDb {
        val entity = topic.toDbEntity().copy(studyId = studyId)
        val id = studyDao.insertTopic(entity)
        entity.copy(id = id).toModel()
    }

    override suspend fun updateTopicName(id: Long, name: String): Result<Unit> =
        runCatchingDb { studyDao.updateTopicName(id, name) }

    override suspend fun updateTopicDeadline(id: Long, deadline: LocalDate?): Result<Unit> =
        runCatchingDb { studyDao.updateTopicDeadline(id, deadline) }

    override suspend fun deleteTopic(id: Long): Result<Unit> =
        runCatchingDb { studyDao.deleteTopic(id) }

    override suspend fun unarchiveStudy(id: Long, subjectAction: UnarchiveSubjectAction): Result<Unit> =
        runCatchingDb { studyDao.unarchiveStudy(id, subjectAction) }
}
