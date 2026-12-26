package com.g3tech.paceful.data.db.entities

import androidx.room.Embedded
import androidx.room.Relation
import com.g3tech.paceful.domain.model.StudySummary

/**
 * Topics are not a @Relation: Room cannot filter relations, so the DAO loads the
 * active topics itself and assembles this class.
 */
data class SummaryStudy(
    val study: Study,
    val topics: List<Topic>?,
    val subject: Subject?
) {
    fun toModel(): StudySummary {
        return StudySummary(
            study = study.toModel(),
            topics = topics?.map { it.toModel() },
            subject = subject?.toPartialSubject()
        )
    }
}

/** Room projection of a study and its subject; topics are added by the DAO. */
data class StudyWithSubject(
    @Embedded val study: Study,
    @Relation(parentColumn = "subject", entityColumn = "id") val subject: Subject?
)
