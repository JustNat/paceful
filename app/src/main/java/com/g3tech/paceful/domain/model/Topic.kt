package com.g3tech.paceful.domain.model

import java.time.LocalDate

data class Topic(
    val id: Long,
    val name: String,
    val deadline: LocalDate? = null,
)
