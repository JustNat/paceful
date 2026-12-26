package com.g3tech.paceful.data.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.g3tech.paceful.data.db.entities.Study
import com.g3tech.paceful.data.db.entities.StudyStatus
import com.g3tech.paceful.data.db.entities.Subject
import com.g3tech.paceful.data.db.entities.Topic
import com.g3tech.paceful.domain.model.UnarchiveSubjectAction
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class ArchiveDaoTest {
    private lateinit var db: AppDatabase
    private val studyDao get() = db.studyDao()
    private val subjectDao get() = db.subjectDao()
    private val soon = LocalDate.now().plusDays(2)
    private val past = LocalDate.now().minusDays(3)

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        db.studyStatusDao().insertAll(
            listOf(
                StudyStatus(1, "PENDING"),
                StudyStatus(2, "IN PROGRESS"),
                StudyStatus(3, "DONE"),
                StudyStatus(4, "SCHEDULED"),
            )
        )
    }

    @After
    fun tearDown() = db.close()

    private fun getStudies(subjectId: Long? = null) = runBlocking {
        studyDao.getStudies(listOf(1, 2, 3, 4), null, null, null, subjectId, 50, 0)
    }

    private fun subject(id: Long, archived: Boolean = false) = runBlocking {
        subjectDao.insertSubject(
            Subject(id, "S$id", null, LocalDate.now().plusDays(10), archived)
        )
    }

    private fun study(id: Long, subject: Long?, deadline: LocalDate = soon, archived: Boolean = false) =
        runBlocking {
            studyDao.insertStudy(Study(id, "St$id", 1, subject, deadline, archived = archived))
        }

    private fun topic(id: Long, studyId: Long, archived: Boolean = false) = runBlocking {
        studyDao.insertTopic(Topic(id, "T$id", studyId, null, archived))
    }

    @Test
    fun archivedStudyIsHiddenFromEveryStudyRead() = runBlocking {
        subject(1)
        study(1, 1)
        study(2, 1, archived = true)
        study(3, null, archived = true)
        study(4, 1, deadline = past)
        study(5, 1, deadline = past, archived = true)

        assertEquals(listOf(1L, 4L), getStudies().map { it.study.id }.sorted())
        assertEquals(listOf(1L), studyDao.getUrgentStudies().map { it.study.id })
        assertEquals(listOf(4L), studyDao.getOverdueStudies().map { it.study.id })
        assertEquals(listOf(1L, 4L), studyDao.getStudiesWithSubjects(listOf(1)).map { it.study.id }.sorted())
        assertTrue(studyDao.getStudiesWithoutSubjects().isEmpty())
        assertEquals(2, studyDao.getStudiesSummaryNumbers().sumOf { it.value })
        assertEquals(1, studyDao.getStudiesDueThisWeekCount())
        assertNull(studyDao.getStudyDetails(2))
        assertEquals(1L, studyDao.getStudyDetails(1)?.details?.study?.id)
    }

    @Test
    fun archivedTopicIsHiddenButActiveOnesStay() = runBlocking {
        study(1, null)
        topic(1, 1)
        topic(2, 1, archived = true)

        assertEquals(listOf(1L), studyDao.getStudyDetails(1)!!.topics.map { it.id })
        assertEquals(listOf(1L), getStudies().single().topics!!.map { it.id })
        assertEquals(listOf(1L), studyDao.getUrgentStudies().single().topics!!.map { it.id })
    }

    @Test
    fun archiveStudyArchivesItsTopics() = runBlocking {
        study(1, null)
        study(2, null)
        topic(1, 1)
        topic(2, 2)
        studyDao.archiveStudy(1)

        assertEquals(listOf(2L), getStudies().map { it.study.id })
        assertTrue(studyDao.getActiveTopics(listOf(1)).isEmpty())
        assertEquals(1, studyDao.getActiveTopics(listOf(2)).size)
    }

    @Test
    fun deleteTopicRemovesTheRow() = runBlocking {
        study(1, null)
        topic(1, 1)
        topic(2, 1)
        studyDao.deleteTopic(1)
        assertEquals(listOf(2L), studyDao.getStudyDetails(1)!!.topics.map { it.id })
        assertTrue(studyDao.getActiveTopics(listOf(1), archived = true).isEmpty())
    }

    @Test
    fun archivedSubjectIsHiddenFromEverySubjectRead() = runBlocking {
        subject(1)
        subject(2, archived = true)
        study(1, 2)

        assertEquals(listOf(1L), subjectDao.getSubjects(false, null, null, null, 50, 0).map { it.id })
        assertEquals(listOf(1L), subjectDao.getSubjectsToSelect().map { it.id })
        assertTrue(subjectDao.getSummarySubjects().isEmpty())
        assertNull(subjectDao.getSubjectById(2))
        val range = LocalDate.now() to LocalDate.now().plusDays(30)
        assertEquals(1, subjectDao.countSubjectsDueBetween(range.first, range.second))
    }

    @Test
    fun subjectWithOnlyArchivedStudiesStaysListedWithZeroCounts() = runBlocking {
        subject(1)
        study(1, 1, archived = true)
        topic(1, 1, archived = true)

        val s = subjectDao.getSubjects(false, null, null, null, 50, 0).single()
        assertEquals(0, s.totalStudies)
        assertEquals(0, s.pendingStudies)
        assertEquals(0, s.topicsCount)
        assertNull(s.nextStudyDeadline)
        assertEquals(0, subjectDao.getSubjectById(1)!!.totalStudies)
        assertTrue(subjectDao.getSummarySubjects().isEmpty())
    }

    @Test
    fun archiveSubjectDetachingKeepsStudiesWithoutSubject() = runBlocking {
        subject(1)
        study(1, 1)
        topic(1, 1)
        subjectDao.archiveSubject(1, archiveStudies = false)

        assertNull(subjectDao.getSubjectById(1))
        val study = getStudies().single()
        assertNull(study.study.subject)
        assertEquals(1, study.topics!!.size)
    }

    @Test
    fun archiveSubjectWithStudiesArchivesStudiesAndTopics() = runBlocking {
        subject(1)
        subject(2)
        study(1, 1)
        study(2, 2)
        topic(1, 1)
        topic(2, 2)
        subjectDao.archiveSubject(1, archiveStudies = true)

        assertNull(subjectDao.getSubjectById(1))
        assertEquals(listOf(2L), getStudies().map { it.study.id })
        assertTrue(studyDao.getActiveTopics(listOf(1)).isEmpty())
        assertEquals(1, studyDao.getActiveTopics(listOf(2)).size)
    }

    private fun archivedStudies(query: String? = null) = runBlocking {
        studyDao.getStudies(listOf(1, 2, 3, 4), query, null, null, null, 50, 0, archived = true)
    }

    @Test
    fun archivedListsOnlyBringArchivedAndFilterByText() = runBlocking {
        study(1, null)
        study(2, null, archived = true)
        study(3, null, archived = true)
        topic(1, 2, archived = true)

        assertEquals(listOf(2L, 3L), archivedStudies().map { it.study.id }.sorted())
        assertEquals(listOf(3L), archivedStudies("St3").map { it.study.id })
        assertEquals(listOf(1L), archivedStudies().first { it.study.id == 2L }.topics!!.map { it.id })
        assertEquals(listOf(1L), getStudies().map { it.study.id })

        subject(1)
        subject(2, archived = true)
        assertEquals(listOf(2L), subjectDao.getSubjects(true, null, null, null, 50, 0).map { it.id })
        assertEquals(emptyList<Long>(), subjectDao.getSubjects(true, "zzz", null, null, 50, 0).map { it.id })
        assertNull(subjectDao.getSubjectById(1, archived = true))
        assertEquals(2L, subjectDao.getSubjectById(2, archived = true)!!.id)
    }

    @Test
    fun unarchiveStudyRestoresItsTopics() = runBlocking {
        study(1, null)
        topic(1, 1)
        topic(2, 1)
        studyDao.archiveStudy(1)
        assertNull(studyDao.getStudyDetails(1))
        assertEquals(2, studyDao.getStudyDetails(1, archived = true)!!.topics.size)

        studyDao.unarchiveStudy(1)
        assertEquals(listOf(1L, 2L), studyDao.getStudyDetails(1)!!.topics.map { it.id })
        assertNull(studyDao.getStudyDetails(1, archived = true))
    }

    @Test
    fun unarchiveSubjectRestoresLinkedStudiesAndTheirTopicsOnly() = runBlocking {
        subject(1)
        study(1, 1)
        study(2, 1)
        study(3, 1)
        topic(1, 1)
        topic(2, 2)
        topic(3, 3)
        // study 3 was archived on its own and detached from the subject before the subject went away
        studyDao.archiveStudy(3)
        studyDao.updateSubject(3, null)
        subjectDao.archiveSubject(1, archiveStudies = true)
        assertTrue(getStudies().isEmpty())

        subjectDao.unarchiveSubject(1)
        assertEquals(1L, subjectDao.getSubjectById(1)!!.id)
        assertEquals(listOf(1L, 2L), getStudies().map { it.study.id }.sorted())
        assertEquals(1, studyDao.getActiveTopics(listOf(1)).size)
        assertEquals(1, studyDao.getActiveTopics(listOf(2)).size)
        assertEquals(listOf(3L), archivedStudies().map { it.study.id })
        assertTrue(studyDao.getActiveTopics(listOf(3)).isEmpty())
    }

    @Test
    fun unarchiveStudyWithSubjectActionUnarchive() = runBlocking {
        subject(1)
        study(1, 1)
        study(2, 1)
        subjectDao.archiveSubject(1, archiveStudies = true)

        studyDao.unarchiveStudy(1, UnarchiveSubjectAction.UNARCHIVE_SUBJECT)
        assertEquals(1L, subjectDao.getSubjectById(1)!!.id)
        assertEquals(listOf(1L), getStudies().map { it.study.id })
        assertEquals(listOf(2L), archivedStudies().map { it.study.id })
    }

    @Test
    fun unarchiveStudyWithSubjectActionDetach() = runBlocking {
        subject(1)
        study(1, 1)
        subjectDao.archiveSubject(1, archiveStudies = true)

        studyDao.unarchiveStudy(1, UnarchiveSubjectAction.DETACH)
        assertNull(getStudies().single().study.subject)
        assertNull(subjectDao.getSubjectById(1))
        assertEquals(1L, subjectDao.getSubjectById(1, archived = true)!!.id)
    }
}
