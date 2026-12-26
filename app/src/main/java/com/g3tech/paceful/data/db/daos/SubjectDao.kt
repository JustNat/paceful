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
        SELECT subject.id, subject.name, subject.description, subject.archived
        FROM subject
        INNER JOIN study ON subject.id = study.subject AND study.archived = 0
        WHERE subject.archived = 0
        GROUP BY subject.id
        LIMIT 3
        """
    )
    suspend fun getSummarySubjects(): List<PartialSubject>

    @Query("""
        SELECT id, name, deadline,
            CASE WHEN DATE(deadline) = DATE('now', '+1 day') THEN 1 ELSE 0 END AS isDueDateNear
        FROM subject
        WHERE deadline > DATE('now') AND archived = 0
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
        LEFT JOIN study ON study.subject = subject.id AND study.archived = :archived
        LEFT JOIN topic ON topic.study_id = study.id AND topic.archived = :archived
        WHERE subject.archived = :archived
        AND (:searchQuery IS NULL OR subject.name LIKE '%' || :searchQuery || '%')
        AND (:startDate IS NULL OR subject.deadline >= :startDate)
        AND (:endDate IS NULL OR subject.deadline <= :endDate)
        GROUP BY subject.id
        ORDER BY (subject.deadline < DATE('now')) ASC, subject.deadline ASC, subject.id ASC
        LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getSubjects(
        archived: Boolean,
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
        LEFT JOIN study ON study.subject = subject.id AND study.archived = :archived
        LEFT JOIN topic ON topic.study_id = study.id AND topic.archived = :archived
        WHERE subject.id = :id AND subject.archived = :archived
        GROUP BY subject.id
        """
    )
    suspend fun getSubjectById(id: Long, archived: Boolean = false): SubjectWithStats?

    @Query("UPDATE subject SET name = :name WHERE id = :id")
    suspend fun updateName(id: Long, name: String)

    @Query("UPDATE subject SET description = :description WHERE id = :id")
    suspend fun updateDescription(id: Long, description: String?)

    @Query("UPDATE subject SET deadline = :deadline WHERE id = :id")
    suspend fun updateDeadline(id: Long, deadline: LocalDate)

    @Query("SELECT COUNT(*) FROM subject WHERE deadline BETWEEN :startDate AND :endDate AND archived = 0")
    suspend fun countSubjectsDueBetween(startDate: LocalDate, endDate: LocalDate): Int

    @Query("UPDATE subject SET archived = 1 WHERE id = :id")
    suspend fun markSubjectArchived(id: Long)

    @Query("UPDATE study SET archived = 1 WHERE subject = :subjectId")
    suspend fun markStudiesArchivedBySubject(subjectId: Long)

    @Query(
        """
        UPDATE topic SET archived = 1
        WHERE study_id IN (SELECT id FROM study WHERE subject = :subjectId)
        """
    )
    suspend fun markTopicsArchivedBySubject(subjectId: Long)

    @Query("UPDATE subject SET archived = 0 WHERE id = :id")
    suspend fun unarchiveSubjectOnly(id: Long)

    @Query("UPDATE study SET archived = 0 WHERE subject = :subjectId")
    suspend fun markStudiesUnarchivedBySubject(subjectId: Long)

    @Query(
        """
        UPDATE topic SET archived = 0
        WHERE study_id IN (SELECT id FROM study WHERE subject = :subjectId)
        """
    )
    suspend fun markTopicsUnarchivedBySubject(subjectId: Long)

    /** Restores the subject, the studies still linked to it and the topics of those studies. */
    @Transaction
    suspend fun unarchiveSubject(id: Long) {
        markTopicsUnarchivedBySubject(id)
        markStudiesUnarchivedBySubject(id)
        unarchiveSubjectOnly(id)
    }

    @Query("UPDATE study SET subject = NULL WHERE subject = :subjectId")
    suspend fun detachStudiesFromSubject(subjectId: Long)

    /**
     * Archives the subject. With [archiveStudies] its studies (and their topics) are archived
     * too; otherwise the studies stay active and lose their subject.
     */
    @Transaction
    suspend fun archiveSubject(id: Long, archiveStudies: Boolean) {
        if (archiveStudies) {
            markTopicsArchivedBySubject(id)
            markStudiesArchivedBySubject(id)
        } else {
            detachStudiesFromSubject(id)
        }
        markSubjectArchived(id)
    }
}
