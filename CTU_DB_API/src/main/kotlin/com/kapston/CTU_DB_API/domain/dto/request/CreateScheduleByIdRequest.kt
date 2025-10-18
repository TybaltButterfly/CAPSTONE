package com.kapston.CTU_DB_API.domain.dto.request

import java.time.LocalDateTime
import java.util.UUID

data class CreateScheduleByIdRequest(
    val teacherId: UUID,
    val subjectId: UUID,
    val sectionId: UUID,
    val days: String,
    val startTime: LocalDateTime,
    val endTime: LocalDateTime
)
