package com.g3tech.paceful.data

import com.g3tech.paceful.data.db.daos.SubjectDao
import com.g3tech.paceful.data.db.entities.toDbEntity
import com.g3tech.paceful.domain.model.SubjectSummary
import com.g3tech.paceful.domain.model.input.GetSubjectsQueryParams
import com.g3tech.paceful.domain.model.input.subject.Subject
import com.g3tech.paceful.domain.model.input.subject.SubjectToSelect
import com.g3tech.paceful.domain.repositories.SubjectRepository
import java.time.LocalDate

class SubjectRepositoryImpl(private val subjectDao: SubjectDao): SubjectRepository {

    override suspend fun registerSubject(subject: Subject): Result<Unit> {
        val subjectEntity = subject.toDbEntity()

        return try {
            Result.success(subjectDao.insertSubject(subjectEntity))
        } catch (err: Exception) {
            Result.failure(err)
        }
    }

    override suspend fun getSubjectsToSelect(): Result<List<SubjectToSelect>> {
        return try {
            val subjects = subjectDao.getSubjectsToSelect()
            Result.success(subjects)
        } catch (err: Exception) {
            Result.failure(err)
        }
    }

    override suspend fun getSubjects(params: GetSubjectsQueryParams): Result<List<SubjectSummary>> {
        return try {
            val subjects = subjectDao.getSubjects(
                archived = params.archived,
                searchQuery = if (params.searchQuery.isNullOrBlank()) null else params.searchQuery,
                startDate = params.startDate?.toString(),
                endDate = params.endDate?.toString(),
                limit = params.pageSize,
                offset = params.page * params.pageSize,
            ).map { it.toModel() }
            Result.success(subjects)
        } catch (err: Exception) {
            Result.failure(err)
        }
    }

    override suspend fun getSubjectsDueCount(startDate: LocalDate, endDate: LocalDate): Result<Int> =
        runCatchingDb { subjectDao.countSubjectsDueBetween(startDate, endDate) }

    override suspend fun getSubject(id: Long, archived: Boolean): Result<SubjectSummary> = runCatchingDb {
        subjectDao.getSubjectById(id, archived)?.toModel()
            ?: throw NoSuchElementException("Subject $id not found")
    }

    override suspend fun updateSubjectName(id: Long, name: String): Result<Unit> =
        runCatchingDb { subjectDao.updateName(id, name) }

    override suspend fun updateSubjectDescription(id: Long, description: String?): Result<Unit> =
        runCatchingDb { subjectDao.updateDescription(id, description) }

    override suspend fun updateSubjectDeadline(id: Long, deadline: LocalDate): Result<Unit> =
        runCatchingDb { subjectDao.updateDeadline(id, deadline) }

    override suspend fun archiveSubject(id: Long, archiveStudies: Boolean): Result<Unit> =
        runCatchingDb {
            subjectDao.archiveSubject(id, archiveStudies)
        }

    override suspend fun unarchiveSubject(id: Long): Result<Unit> =
        runCatchingDb { subjectDao.unarchiveSubject(id) }
}
