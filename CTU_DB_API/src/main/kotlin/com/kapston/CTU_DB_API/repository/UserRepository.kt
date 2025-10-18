package com.kapston.CTU_DB_API.repository

import com.kapston.CTU_DB_API.domain.Enums.Role
import com.kapston.CTU_DB_API.domain.entity.UserEntity
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface UserRepository: JpaRepository<UserEntity, UUID> {
    fun existsByEmail(email: String): Boolean
    fun findByEmail(email: String): UserEntity?

    // Search methods for user management
    fun findByEmailContainingAndRole(email: String, role: Role, pageable: Pageable): Page<UserEntity>
    fun findByEmailContaining(email: String, pageable: Pageable): Page<UserEntity>
    fun findByRole(role: Role, pageable: Pageable): Page<UserEntity>
}
