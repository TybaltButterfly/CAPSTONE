package com.kapston.CTU_DB_API.domain.dto.request

import com.kapston.CTU_DB_API.domain.entity.ProfileEntity
import com.kapston.CTU_DB_API.domain.entity.SectionEntity
import java.util.*

data class CreateSectionRequest(
    val id: UUID? = null,
    val name: String,
    val gradeLevel: String,
    val adviser: String? = null
) {
    fun toEntity(adviserEntity: ProfileEntity?): SectionEntity {
        return SectionEntity(
            id = this.id ?: UUID.randomUUID(), // Pass UUID directly
            name = this.name,
            gradeLevel = this.gradeLevel,
            adviser = adviserEntity
        )
    }
}
