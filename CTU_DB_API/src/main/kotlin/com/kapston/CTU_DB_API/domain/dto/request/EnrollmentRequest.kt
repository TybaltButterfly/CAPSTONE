package com.kapston.CTU_DB_API.domain.dto.request

import java.util.UUID

data class EnrollmentRequest(
    val studentId: UUID,
    val sectionId: UUID,
    val schoolYear: String? = null,
    val semester: String? = null
)
