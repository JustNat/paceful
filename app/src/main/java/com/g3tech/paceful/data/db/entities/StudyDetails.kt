package com.g3tech.paceful.data.db.entities

import androidx.room.Embedded
import androidx.room.Relation
import com.g3tech.paceful.domain.model.StudyDetails as ModelStudyDetails

data class StudyDetails(
    @Embedded val study: Study,

    @Relation(
        parentColumn = "subject",
        entityColumn = "id"
    ) val subject: Subject?,

    @Relation(
        parentColumn = "status",
        entityColumn = "id"
    ) val status: StudyStatus,
)

/** Study details with only active topics, assembled by the DAO. */
data class StudyDetailsWithTopics(
    val details: StudyDetails,
    val topics: List<Topic>,
) {
    fun toModel(): ModelStudyDetails {
        return ModelStudyDetails(
            study = details.study.toModel(),
            subject = details.subject?.toPartialSubject(),
            topics = topics.map { it.toModel() }
        )
    }
}