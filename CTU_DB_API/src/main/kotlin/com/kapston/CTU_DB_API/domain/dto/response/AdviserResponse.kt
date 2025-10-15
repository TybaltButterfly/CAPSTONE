package com.kapston.CTU_DB_API.domain.dto.response

import java.util.UUID

data class AdviserResponse(
    val id: UUID,
    val firstName: String,
    val lastName: String,
    val fullName: String
)
