package com.kapston.CTU_DB_API.domain.dto.request

import java.util.UUID

data class MoveStudentRequest(
    val studentId: UUID,
    val newSectionId: UUID,
    val schoolYear: String? = null,
    val semester: String? = null
)
