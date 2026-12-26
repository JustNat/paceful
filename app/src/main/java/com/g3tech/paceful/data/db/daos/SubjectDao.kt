package com.g3tech.paceful.data.db.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.g3tech.paceful.data.db.entities.Subject
import com.g3tech.paceful.data.db.entities.SubjectWithStats
import com.g3tech.paceful.domain.model.input.subject.PartialSubject
import com.g3tech.paceful.domain.model.input.subject.SubjectToSelect
import java.time.LocalDate

@Dao
interface SubjectDao {
    @Insert
    suspend fun insertSubject(subject: Subject)

    @Query(
        """
        SELECT subject.id, subject.name, subject.description
        FROM subject
        INNER JOIN study ON subject.id = study.subject
        GROUP BY subject.id
        LIMIT 3
        """
    )
    suspend fun getSummarySubjects(): List<PartialSubject>

    @Query("""
        SELECT id, name, deadline,
            CASE WHEN DATE(deadline) = DATE('now', '+1 day') THEN 1 ELSE 0 END AS isDueDateNear
        FROM subject
        WHERE deadline > DATE('now')
    """)
    suspend fun getSubjectsToSelect(): List<SubjectToSelect>

    @Query(
        """
        SELECT subject.id, subject.name, subject.description, subject.deadline,
            COUNT(DISTINCT study.id) AS totalStudies,
            COUNT(DISTINCT CASE WHEN study.status = 3 THEN study.id END) AS doneStudies,
            COUNT(DISTINCT CASE WHEN study.status != 3 THEN study.id END) AS pendingStudies,
            COUNT(DISTINCT topic.id) AS topicsCount,
            MIN(CASE WHEN study.status != 3 AND study.deadline >= DATE('now') THEN study.deadline END) AS nextStudyDeadline
        FROM subject
        LEFT JOIN study ON study.subject = subject.id
        LEFT JOIN topic ON topic.study_id = study.id
        WHERE (:searchQuery IS NULL OR subject.name LIKE '%' || :searchQuery || '%')
        AND (:startDate IS NULL OR subject.deadline >= :startDate)
        AND (:endDate IS NULL OR subject.deadline <= :endDate)
        GROUP BY subject.id
        ORDER BY (subject.deadline < DATE('now')) ASC, subject.deadline ASC, subject.id ASC
        LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getSubjects(
        searchQuery: String?,
        startDate: String?,
        endDate: String?,
        limit: Int,
        offset: Int,
    ): List<SubjectWithStats>

    @Query(
        """
        SELECT subject.id, subject.name, subject.description, subject.deadline,
            COUNT(DISTINCT study.id) AS totalStudies,
            COUNT(DISTINCT CASE WHEN study.status = 3 THEN study.id END) AS doneStudies,
            COUNT(DISTINCT CASE WHEN study.status != 3 THEN study.id END) AS pendingStudies,
            COUNT(DISTINCT topic.id) AS topicsCount,
            MIN(CASE WHEN study.status != 3 AND study.deadline >= DATE('now') THEN study.deadline END) AS nextStudyDeadline
        FROM subject
        LEFT JOIN study ON study.subject = subject.id
        LEFT JOIN topic ON topic.study_id = study.id
        WHERE subject.id = :id
        GROUP BY subject.id
        """
    )
    suspend fun getSubjectById(id: Long): SubjectWithStats?

    @Query("UPDATE subject SET name = :name WHERE id = :id")
    suspend fun updateName(id: Long, name: String)

    @Query("UPDATE subject SET description = :description WHERE id = :id")
    suspend fun updateDescription(id: Long, description: String?)

    @Query("UPDATE subject SET deadline = :deadline WHERE id = :id")
    suspend fun updateDeadline(id: Long, deadline: LocalDate)

    @Query("SELECT COUNT(*) FROM subject WHERE deadline BETWEEN :startDate AND :endDate")
    suspend fun countSubjectsDueBetween(startDate: LocalDate, endDate: LocalDate): Int

    @Query("DELETE FROM subject WHERE id = :id")
    suspend fun deleteSubject(id: Long)

    @Query("DELETE FROM study WHERE subject = :subjectId")
    suspend fun deleteStudiesBySubject(subjectId: Long)

    @Transaction
    suspend fun deleteSubjectWithStudies(id: Long) {
        deleteStudiesBySubject(id)
        deleteSubject(id)
    }
}
