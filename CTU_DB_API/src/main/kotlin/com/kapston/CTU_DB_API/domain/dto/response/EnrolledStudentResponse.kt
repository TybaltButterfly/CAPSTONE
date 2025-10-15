package com.kapston.CTU_DB_API.domain.dto.response

import java.time.LocalDateTime
import java.util.UUID

data class EnrolledStudentResponse(
    val enrollmentId: UUID,
    val studentId: UUID,
    val studentName: String,
    val email: String,
    val gradeLevel: String,
    val sectionName: String,
    val parentName: String?,
    val parentContact: String?,
    val enrolledAt: LocalDateTime,
    val schoolYear: String?,
    val semester: String?
)
