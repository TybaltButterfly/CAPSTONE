package com.kapston.CTU_DB_API.domain.dto.response

import java.util.UUID

data class StudentWithEnrollmentResponse(
    val studentId: UUID,
    val studentName: String,
    val email: String,
    val gradeLevel: String,
    val currentSectionId: UUID?,
    val currentSectionName: String?,
    val parentName: String?,
    val parentContact: String?
)
