package com.kapston.CTU_DB_API.model

import com.fasterxml.jackson.annotation.JsonIgnore
import com.kapston.CTU_DB_API.domain.Enums.Quarter
import jakarta.persistence.*
import jakarta.validation.constraints.*
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(name = "school_years")
data class SchoolYear(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @field:NotNull(message = "Start date is required")
    @field:PastOrPresent(message = "Start date cannot be in the future")
    @Column(nullable = false)
    val startDate: LocalDate,

    @field:NotNull(message = "End date is required")
    @field:Future(message = "End date must be in the future")
    @Column(nullable = false)
    val endDate: LocalDate,

    @field:NotNull(message = "Term type is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val termType: TermType,

    @Column(nullable = false)
    val isActive: Boolean = false,

    @Column(nullable = false)
    val isArchived: Boolean = false,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = true)
    val archivedAt: LocalDateTime? = null
) {
    // Custom validation: end date must be after start date
    @AssertTrue(message = "End date must be after start date")
    fun isEndDateAfterStartDate(): Boolean {
        return endDate.isAfter(startDate)
    }

    // Custom validation: school year should span exactly one year
    @AssertTrue(message = "School year must span exactly one academic year")
    fun isValidAcademicYear(): Boolean {
        val startYear = startDate.year
        val endYear = endDate.year
        return endYear == startYear + 1
    }
}

@Entity
@Table(name = "school_profile")
data class SchoolProfile(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @field:NotBlank(message = "School name is required")
    @field:Size(min = 2, max = 100, message = "School name must be between 2 and 100 characters")
    @Column(nullable = false)
    val name: String,

    @field:Size(max = 500, message = "Address must not exceed 500 characters")
    @Column(nullable = true)
    val address: String?,

    @field:Size(max = 100, message = "Contact info must not exceed 100 characters")
    @Column(nullable = true)
    val contactInfo: String?,

    @field:Email(message = "Email must be a valid email address")
    @field:Size(max = 100, message = "Email must not exceed 100 characters")
    @Column(nullable = true)
    val email: String?,

    @field:Size(max = 100, message = "Office hours must not exceed 100 characters")
    @Column(nullable = true)
    val officeHours: String?,

    @field:Pattern(
        regexp = "^https?://.*",
        message = "Logo URL must be a valid HTTP or HTTPS URL",
        flags = [Pattern.Flag.CASE_INSENSITIVE]
    )
    @Column(nullable = true)
    val logoUrl: String?,

    @JsonIgnore
    @ElementCollection
    @CollectionTable(name = "theme_colors")
    val themeColors: Map<String, String> = mapOf(),

    @Column(nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

@Entity
@Table(name = "security_settings")
data class SecuritySettings(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @field:Min(value = 6, message = "Password minimum length must be at least 6 characters")
    @field:Max(value = 128, message = "Password minimum length cannot exceed 128 characters")
    @Column(nullable = false)
    val passwordMinLength: Int = 8,

    @Column(nullable = false)
    val requireNumbers: Boolean = true,

    @Column(nullable = false)
    val requireSpecialChars: Boolean = true,

    @field:Min(value = 30, message = "Password expiration must be at least 30 days")
    @field:Max(value = 365, message = "Password expiration cannot exceed 365 days")
    @Column(nullable = false)
    val passwordExpirationDays: Int = 90,

    @Column(nullable = false)
    val twoFactorEnabled: Boolean = false,

    @Column(nullable = false)
    val twoFactorRequiredForAdmins: Boolean = true,

    @Column(nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

@Entity
@Table(name = "notification_templates")
data class NotificationTemplate(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @field:NotBlank(message = "Template name is required")
    @field:Size(min = 2, max = 100, message = "Template name must be between 2 and 100 characters")
    @Column(nullable = false)
    val name: String,

    @field:NotBlank(message = "Category is required")
    @field:Size(max = 50, message = "Category must not exceed 50 characters")
    @Column(nullable = false)
    val category: String,

    @field:NotBlank(message = "Content is required")
    @field:Size(max = 2000, message = "Content must not exceed 2000 characters")
    @Column(nullable = false, length = 2000)
    val content: String,

    @field:NotNull(message = "Notification type is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val type: NotificationType,

    @ElementCollection
    @CollectionTable(name = "template_variables")
    val variables: Set<String> = setOf(),

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

@Entity
@Table(name = "backup_points")
data class BackupPoint(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @field:NotNull(message = "Backup date is required")
    @Column(nullable = false)
    val date: LocalDateTime,

    @field:Min(value = 0, message = "Backup size must be positive")
    @Column(nullable = false)
    val size: Long,

    @field:NotNull(message = "Backup status is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val status: BackupStatus,

    @field:Size(max = 500, message = "File path must not exceed 500 characters")
    @Column(nullable = true)
    val filePath: String?,

    @Column(nullable = true)
    val restoredAt: LocalDateTime? = null
)

enum class TermType {
    QUARTER, SEMESTER
}

enum class QuarterStatus {
    UPCOMING, ACTIVE, CLOSED
}

@Entity
@Table(name = "school_year_quarters")
data class SchoolYearQuarter(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_year_id", nullable = false)
    @JsonIgnore
    val schoolYear: SchoolYear,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val quarter: Quarter,

    @field:NotNull(message = "Start date is required")
    @Column(nullable = false)
    val startDate: LocalDate,

    @field:NotNull(message = "End date is required")
    @Column(nullable = false)
    val endDate: LocalDate,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val status: QuarterStatus = QuarterStatus.UPCOMING,

    @ElementCollection
    @CollectionTable(
        name = "school_year_quarter_custom_months",
        joinColumns = [JoinColumn(name = "quarter_id")]
    )
    @Column(name = "month")
    val customMonths: Set<Int> = emptySet(),

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = true)
    val updatedAt: LocalDateTime? = null
) {
    // Custom validation: end date must be after start date
    @AssertTrue(message = "End date must be after start date")
    fun isEndDateAfterStartDate(): Boolean {
        return endDate.isAfter(startDate)
    }

    // Custom validation: custom months must be valid (1-12) and non-empty if provided
    @AssertTrue(message = "Custom months must be between 1 and 12")
    fun isCustomMonthsValid(): Boolean {
        return customMonths.isEmpty() || customMonths.all { it in 1..12 }
    }

    fun toDto() = SchoolYearQuarterDto(id, quarter, startDate, endDate, status, customMonths, createdAt, updatedAt)
}



enum class NotificationType {
    SMS, EMAIL
}

enum class BackupStatus {
    COMPLETED, IN_PROGRESS, FAILED, RESTORED
}
