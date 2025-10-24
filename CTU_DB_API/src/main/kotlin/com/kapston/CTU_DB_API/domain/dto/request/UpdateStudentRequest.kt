package com.kapston.CTU_DB_API.domain.dto.request

import java.util.UUID

data class UpdateStudentRequest(
    val firstName: String? = null,
    val lastName: String? = null,
    val middleName: String? = null,
    val email: String? = null,
    val newSectionId: UUID? = null,
    val schoolYear: String? = null,
    val semester: String? = null
)
