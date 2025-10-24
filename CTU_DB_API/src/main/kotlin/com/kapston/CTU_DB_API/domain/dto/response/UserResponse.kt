package com.kapston.CTU_DB_API.domain.dto.response

import com.kapston.CTU_DB_API.domain.Enums.Role
import com.kapston.CTU_DB_API.domain.entity.UserEntity
import java.util.UUID

data class UserResponse(
    val email: String,
    val membershipCode: String,
    val role: Role,
    val status: String,
    val id: UUID,
    val gradeLevel: String?,          // only for students
    val sectionName: String?,         // only for students
    val profile: ProfileResponse?     // include profile for all users
) {
    companion object {
        fun fromEntity(entity: UserEntity): UserResponse {
            val enrollment = entity.enrollments.firstOrNull()
            val section = enrollment?.section

            // Convert profile entity to ProfileResponse
            val profileResponse = entity.profile?.let { ProfileResponse.fromEntity(it) }

            return UserResponse(
                email = entity.email,
                membershipCode = entity.membershipCode ?: "",
                role = entity.role,
                status = entity.status.name,
                id = entity.id!!,
                gradeLevel = if (entity.role == Role.STUDENT) section?.gradeLevel?.toString() else null,
                sectionName = if (entity.role == Role.STUDENT) section?.name else null,
                profile = profileResponse
            )
        }
    }
}
