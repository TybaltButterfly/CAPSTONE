package com.kapston.CTU_DB_API.domain.dto.response

import com.kapston.CTU_DB_API.domain.Enums.Role
import com.kapston.CTU_DB_API.domain.entity.UserEntity
import java.util.UUID

data class UserResponse(val email: String, val membershipCode: String, val role: Role, val id: UUID) {
    companion object {
        fun fromEntity(entity: UserEntity): UserResponse {
            return UserResponse(
                email = entity.email,
                membershipCode = entity.membershipCode ?: "",
                role = entity.role,
                id = entity.id!!
            )
        }
    }
}
