package com.kapston.CTU_DB_API.model

import com.kapston.CTU_DB_API.domain.Enums.Quarter
import java.time.LocalDate
import java.time.LocalDateTime

data class SchoolYearQuarterDto(
    val id: Long,
    val quarter: Quarter,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val status: QuarterStatus,
    val customMonths: Set<Int>,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime?
)
