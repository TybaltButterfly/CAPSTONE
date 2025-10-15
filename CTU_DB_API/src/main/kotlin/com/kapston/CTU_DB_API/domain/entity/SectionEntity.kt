package com.kapston.CTU_DB_API.domain.entity

import com.kapston.CTU_DB_API.domain.dto.response.SectionResponse
import com.kapston.CTU_DB_API.domain.dto.response.AdviserResponse
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "sections")
class SectionEntity(

    @Column(nullable = false, unique = true)
    var name: String,

    @Column(name = "grade_level", nullable = false)
    var gradeLevel: String,

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "adviser_id", nullable = false, unique = true)
    var adviser: ProfileEntity,

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    val createdAt: LocalDateTime? = LocalDateTime.now(),

    @UpdateTimestamp
    @Column(name = "updated_at")
    var updatedAt: LocalDateTime? = null
)

{
    fun toResponse(): SectionResponse = SectionResponse(
        id = id!!,
        name,
        gradeLevel,
        adviser = AdviserResponse(
            id = adviser.id!!,
            firstName = adviser.firstName,
            lastName = adviser.lastName,
            fullName = "${adviser.firstName} ${adviser.lastName}"
        )
    )
}
