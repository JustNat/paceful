package com.g3tech.paceful.domain.model

import com.g3tech.paceful.domain.model.input.subject.PartialSubject

data class StudyDetails(
    val study: Study,
    val subject: PartialSubject?,
    val topics: List<Topic>
)
