package com.g3tech.paceful.data.db.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.g3tech.paceful.data.db.entities.StudiesSummaryNumbers
import com.g3tech.paceful.data.db.entities.Study
import com.g3tech.paceful.data.db.entities.StudyDetails
import com.g3tech.paceful.data.db.entities.SummaryStudy
import com.g3tech.paceful.data.db.entities.Topic
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.time.LocalDate

@Dao
interface StudyDao {
    @Insert
    suspend fun insertStudy(study: Study): Long

    @Insert
    suspend fun insertTopics(topics: List<Topic>)

    @Transaction
    suspend fun insertStudyWithTopics(study: Study, topics: List<Topic>) {
        val studyId = insertStudy(study)
        val linkedStudies = topics.map { topic -> topic.copy(studyId = studyId) }
        insertTopics(linkedStudies)
    }

    @Transaction
    @Query("SELECT * FROM study WHERE id = :id")
    suspend fun getStudyDetails(id: Long): StudyDetails?

    @Query("UPDATE study SET name = :name WHERE id = :id")
    suspend fun updateName(id: Long, name: String)

    @Query("UPDATE study SET deadline = :deadline WHERE id = :id")
    suspend fun updateDeadline(id: Long, deadline: LocalDate)

    @Query("UPDATE study SET start_date = :startDate WHERE id = :id")
    suspend fun updateStartDate(id: Long, startDate: LocalDate)

    @Query("UPDATE study SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: Long)

    @Query("UPDATE study SET subject = :subjectId WHERE id = :id")
    suspend fun updateSubject(id: Long, subjectId: Long?)

    @Query("DELETE FROM study WHERE id = :id")
    suspend fun deleteStudy(id: Long)

    @Insert
    suspend fun insertTopic(topic: Topic): Long

    @Query("UPDATE topic SET name = :name WHERE id = :id")
    suspend fun updateTopicName(id: Long, name: String)

    @Query("UPDATE topic SET deadline = :deadline WHERE id = :id")
    suspend fun updateTopicDeadline(id: Long, deadline: LocalDate?)

    @Query("DELETE FROM topic WHERE id = :id")
    suspend fun deleteTopic(id: Long)

    @Transaction
    @Query(
        """
        SELECT * FROM study
        WHERE deadline BETWEEN DATE('now') AND DATE('now', '+7 days') 
        AND status IN (SELECT id FROM study_status WHERE name != 'DONE')
        """
    )
    suspend fun getUrgentStudies(): List<SummaryStudy>

    @Transaction
    @Query("SELECT * FROM study WHERE deadline < DATE('now') AND status IN (SELECT id FROM study_status WHERE name != 'DONE')")
    suspend fun getOverdueStudies(): List<SummaryStudy>

    @Transaction
    suspend fun getStudiesWithSubjects(subjectsIds: List<Long>): List<SummaryStudy> =
        coroutineScope {
            val deferredStudies = subjectsIds.map { subjectsId ->
                async {
                    getStudyWithSubject(subjectsId)
                }
            }
            deferredStudies.awaitAll().flatten()
        }

    @Query(
        """
        SELECT * FROM study WHERE subject = :subjectId LIMIT 5
    """
    )
    suspend fun getStudyWithSubject(subjectId: Long): List<SummaryStudy>

    @Query("""SELECT * FROM study WHERE subject IS NULL LIMIT 5""")
    suspend fun getStudiesWithoutSubjects(): List<SummaryStudy>

    @Transaction
    @Query("""
        SELECT * FROM study
        WHERE status IN (:statusIds)
        AND (:searchQuery IS NULL OR name LIKE '%' || :searchQuery || '%')
        AND (:startDate IS NULL OR deadline >= :startDate)
        AND (:endDate IS NULL OR deadline <= :endDate)
        AND (:subjectId IS NULL OR subject = :subjectId)
        ORDER BY deadline ASC
        LIMIT :limit OFFSET :offset
    """)
    suspend fun getStudies(
        statusIds: List<Long>,
        searchQuery: String?,
        startDate: String?,
        endDate: String?,
        subjectId: Long?,
        limit: Int,
        offset: Int,
    ): List<SummaryStudy>

    @Query(
        """
        SELECT COUNT(*) as value, status FROM study
        GROUP BY status
    """
    )
    suspend fun getStudiesSummaryNumbers(): List<StudiesSummaryNumbers>

    @Query(
        """
        SELECT COUNT(*) FROM study
        WHERE deadline BETWEEN DATE('now') AND DATE('now', '+7 days')
        AND status != 3
        """
    )
    suspend fun getStudiesDueThisWeekCount(): Int
}
