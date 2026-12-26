package com.g3tech.paceful.data

import com.g3tech.paceful.data.db.daos.SubjectDao
import com.g3tech.paceful.data.db.entities.toDbEntity
import com.g3tech.paceful.domain.model.SubjectSummary
import com.g3tech.paceful.domain.model.input.GetSubjectsQueryParams
import com.g3tech.paceful.domain.model.input.subject.Subject
import com.g3tech.paceful.domain.model.input.subject.SubjectToSelect
import com.g3tech.paceful.domain.repositories.SubjectRepository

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
}
