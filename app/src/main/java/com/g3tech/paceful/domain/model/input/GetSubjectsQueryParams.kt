package com.g3tech.paceful.domain.model.input

import java.time.LocalDate

data class GetSubjectsQueryParams(
    val searchQuery: String? = null,
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val page: Int = 0,
    val pageSize: Int = 20,
    val archived: Boolean = false,
)
