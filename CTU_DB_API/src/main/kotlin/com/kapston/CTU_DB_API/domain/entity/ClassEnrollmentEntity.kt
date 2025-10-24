package com.kapston.CTU_DB_API.domain.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "class_enrollments")
class ClassEnrollmentEntity(

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    val student: UserEntity,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id", nullable = false)
    var section: SectionEntity,  // <- changed from val to var

    @Column(name = "school_year")
    val schoolYear: String? = null,

    @Column(name = "semester")
    val semester: String? = null,

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @CreationTimestamp
    @Column(name = "enrolled_at", updatable = false)
    val enrolledAt: LocalDateTime = LocalDateTime.now()
)
