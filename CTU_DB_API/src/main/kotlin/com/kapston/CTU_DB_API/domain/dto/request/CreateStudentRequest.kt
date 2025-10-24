package com.kapston.CTU_DB_API.domain.dto.request

import com.kapston.CTU_DB_API.domain.Enums.Role
import java.util.UUID

data class CreateStudentRequest(
    val email: String,
    val password: String,
    val firstName: String,
    val lastName: String,
    val middleName: String? = null,
    val sectionId: UUID,
    val schoolYear: String = "2024-2025",
    val semester: String = "1"
) {
    val role: Role = Role.STUDENT
}
