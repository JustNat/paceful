package com.g3tech.paceful.data.db.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.g3tech.paceful.data.db.entities.StudiesSummaryNumbers
import com.g3tech.paceful.data.db.entities.Study
import com.g3tech.paceful.data.db.entities.StudyDetails
import com.g3tech.paceful.data.db.entities.StudyDetailsWithTopics
import com.g3tech.paceful.data.db.entities.StudyWithSubject
import com.g3tech.paceful.data.db.entities.SummaryStudy
import com.g3tech.paceful.data.db.entities.Topic
import com.g3tech.paceful.domain.model.UnarchiveSubjectAction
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
    @Query("SELECT * FROM study WHERE id = :id AND archived = :archived")
    suspend fun queryStudyDetails(id: Long, archived: Boolean): StudyDetails?

    @Transaction
    suspend fun getStudyDetails(id: Long, archived: Boolean = false): StudyDetailsWithTopics? {
        val details = queryStudyDetails(id, archived) ?: return null
        return StudyDetailsWithTopics(details, getActiveTopics(listOf(id), archived))
    }

    @Query("SELECT * FROM topic WHERE study_id IN (:studyIds) AND archived = :archived ORDER BY id")
    suspend fun getActiveTopics(studyIds: List<Long>, archived: Boolean = false): List<Topic>

    suspend fun List<StudyWithSubject>.withActiveTopics(archived: Boolean = false): List<SummaryStudy> {
        if (isEmpty()) return emptyList()
        val topicsByStudy = getActiveTopics(map { it.study.id }, archived).groupBy { it.studyId }
        return map { SummaryStudy(it.study, topicsByStudy[it.study.id].orEmpty(), it.subject) }
    }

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

    @Query("UPDATE study SET archived = 1 WHERE id = :id")
    suspend fun markStudyArchived(id: Long)

    @Query("UPDATE topic SET archived = 1 WHERE study_id = :studyId")
    suspend fun markTopicsArchivedByStudy(studyId: Long)

    /** Archives the study and, with it, all of its topics. */
    @Transaction
    suspend fun archiveStudy(id: Long) {
        markStudyArchived(id)
        markTopicsArchivedByStudy(id)
    }

    @Query("UPDATE study SET archived = 0 WHERE id = :id")
    suspend fun markStudyUnarchived(id: Long)

    @Query("UPDATE topic SET archived = 0 WHERE study_id = :studyId")
    suspend fun markTopicsUnarchivedByStudy(studyId: Long)

    @Query("UPDATE subject SET archived = 0 WHERE id = (SELECT subject FROM study WHERE id = :id)")
    suspend fun unarchiveSubjectOfStudy(id: Long)

    @Query("UPDATE study SET subject = NULL WHERE id = :id")
    suspend fun detachStudyFromSubject(id: Long)

    /**
     * Restores the study and all of its topics. [subjectAction] decides what happens when the
     * study's subject is still archived: restore only that subject row, or drop the link.
     */
    @Transaction
    suspend fun unarchiveStudy(id: Long, subjectAction: UnarchiveSubjectAction = UnarchiveSubjectAction.NONE) {
        when (subjectAction) {
            UnarchiveSubjectAction.NONE -> Unit
            UnarchiveSubjectAction.UNARCHIVE_SUBJECT -> unarchiveSubjectOfStudy(id)
            UnarchiveSubjectAction.DETACH -> detachStudyFromSubject(id)
        }
        markStudyUnarchived(id)
        markTopicsUnarchivedByStudy(id)
    }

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
        AND archived = 0
        """
    )
    suspend fun queryUrgentStudies(): List<StudyWithSubject>

    @Transaction
    suspend fun getUrgentStudies(): List<SummaryStudy> = queryUrgentStudies().withActiveTopics()

    @Transaction
    @Query("""
        SELECT * FROM study
        WHERE deadline < DATE('now')
        AND status IN (SELECT id FROM study_status WHERE name != 'DONE')
        AND archived = 0
    """)
    suspend fun queryOverdueStudies(): List<StudyWithSubject>

    @Transaction
    suspend fun getOverdueStudies(): List<SummaryStudy> = queryOverdueStudies().withActiveTopics()

    @Transaction
    suspend fun getStudiesWithSubjects(subjectsIds: List<Long>): List<SummaryStudy> =
        coroutineScope {
            val deferredStudies = subjectsIds.map { subjectsId ->
                async {
                    getStudyWithSubject(subjectsId)
                }
            }
            deferredStudies.awaitAll().flatten().withActiveTopics()
        }

    @Transaction
    @Query(
        """
        SELECT * FROM study WHERE subject = :subjectId AND archived = 0 LIMIT 5
    """
    )
    suspend fun getStudyWithSubject(subjectId: Long): List<StudyWithSubject>

    @Transaction
    @Query("""SELECT * FROM study WHERE subject IS NULL AND archived = 0 LIMIT 5""")
    suspend fun queryStudiesWithoutSubjects(): List<StudyWithSubject>

    @Transaction
    suspend fun getStudiesWithoutSubjects(): List<SummaryStudy> =
        queryStudiesWithoutSubjects().withActiveTopics()

    @Transaction
    @Query("""
        SELECT * FROM study
        WHERE status IN (:statusIds)
        AND archived = :archived
        AND (:searchQuery IS NULL OR name LIKE '%' || :searchQuery || '%')
        AND (:startDate IS NULL OR deadline >= :startDate)
        AND (:endDate IS NULL OR deadline <= :endDate)
        AND (:subjectId IS NULL OR subject = :subjectId)
        ORDER BY deadline ASC
        LIMIT :limit OFFSET :offset
    """)
    suspend fun queryStudies(
        archived: Boolean,
        statusIds: List<Long>,
        searchQuery: String?,
        startDate: String?,
        endDate: String?,
        subjectId: Long?,
        limit: Int,
        offset: Int,
    ): List<StudyWithSubject>

    @Transaction
    suspend fun getStudies(
        statusIds: List<Long>,
        searchQuery: String?,
        startDate: String?,
        endDate: String?,
        subjectId: Long?,
        limit: Int,
        offset: Int,
        archived: Boolean = false,
    ): List<SummaryStudy> = queryStudies(
        archived, statusIds, searchQuery, startDate, endDate, subjectId, limit, offset
    ).withActiveTopics(archived)

    @Query(
        """
        SELECT COUNT(*) as value, status FROM study
        WHERE archived = 0
        GROUP BY status
    """
    )
    suspend fun getStudiesSummaryNumbers(): List<StudiesSummaryNumbers>

    @Query(
        """
        SELECT COUNT(*) FROM study
        WHERE deadline BETWEEN DATE('now') AND DATE('now', '+7 days')
        AND status != 3
        AND archived = 0
        """
    )
    suspend fun getStudiesDueThisWeekCount(): Int
}
