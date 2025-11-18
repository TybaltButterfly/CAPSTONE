package com.kapston.CTU_DB_API.service.implementation

import com.kapston.CTU_DB_API.domain.entity.SchoolProfileEntity
import com.kapston.CTU_DB_API.controller.WebSocketController
import com.kapston.CTU_DB_API.model.*
import com.kapston.CTU_DB_API.repository.*
import com.kapston.CTU_DB_API.service.abstraction.SettingsService
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class SettingsServiceImplementation(
    private val schoolYearRepo: SchoolYearRepository,
    private val schoolYearQuarterRepo: SchoolYearQuarterRepository,
    private val schoolProfileRepo: SchoolProfileRepository,
    private val securitySettingsRepo: SecuritySettingsRepository,
    private val notificationTemplateRepo: NotificationTemplateRepository,
    private val backupPointRepo: BackupPointRepository,
    private val webSocketController: WebSocketController? = null // Optional for backward compatibility
) : SettingsService {

    companion object {
        private val logger: Logger = LoggerFactory.getLogger(SettingsServiceImplementation::class.java)
    }

    // School Year Management
    override fun getActiveSchoolYear(): SchoolYear? = schoolYearRepo.findByIsActive(true)

    override fun getAllSchoolYears(): List<SchoolYear> = schoolYearRepo.findAll()

    @Transactional
    override fun createSchoolYear(schoolYear: SchoolYear): SchoolYear {
        // Validate school year dates
        if (schoolYear.endDate.isBefore(schoolYear.startDate)) {
            throw IllegalArgumentException("End date must be after start date")
        }
        if (schoolYear.endDate.year != schoolYear.startDate.year + 1) {
            throw IllegalArgumentException("School year must span exactly one academic year (e.g., 2024-2025)")
        }

        // Check for overlapping school years with more precise validation
        val overlappingYears = schoolYearRepo.findAll().filter { existing ->
            !existing.isArchived &&
            ((schoolYear.startDate.isBefore(existing.endDate) && schoolYear.endDate.isAfter(existing.startDate)) ||
             (existing.startDate.isBefore(schoolYear.endDate) && existing.endDate.isAfter(schoolYear.startDate)))
        }
        if (overlappingYears.isNotEmpty()) {
            throw IllegalArgumentException("School year dates overlap with existing school year(s): ${overlappingYears.joinToString { "${it.startDate.year}-${it.endDate.year}" }}. Please choose different dates.")
        }

        // Ensure only one active school year at a time
        if (schoolYear.isActive) {
            val currentActive = schoolYearRepo.findByIsActive(true)
            if (currentActive != null) {
                schoolYearRepo.save(currentActive.copy(isActive = false))
                logger.info("Deactivated previous active school year: ${currentActive.startDate.year}-${currentActive.endDate.year}")
            }

            // Deactivate any active quarters when activating a new school year
            val activeQuarters = schoolYearQuarterRepo.findByStatus(QuarterStatus.ACTIVE)
            if (activeQuarters.isNotEmpty()) {
                activeQuarters.forEach { quarter ->
                    schoolYearQuarterRepo.save(quarter.copy(status = QuarterStatus.CLOSED, updatedAt = LocalDateTime.now()))
                }
                logger.info("Closed ${activeQuarters.size} active quarters due to school year activation")
            }
        }

        val savedSchoolYear = schoolYearRepo.save(schoolYear)
        logger.info("Created school year: ${savedSchoolYear.startDate.year}-${savedSchoolYear.endDate.year}, active: ${savedSchoolYear.isActive}")
        return savedSchoolYear
    }

    @Transactional
    override fun activateSchoolYear(id: Long): SchoolYear {
        val schoolYear = schoolYearRepo.findById(id).orElseThrow { RuntimeException("School year not found with id: $id") }
        if (schoolYear.isArchived) {
            throw IllegalArgumentException("Cannot activate an archived school year")
        }
        // Deactivate current active year if any
        schoolYearRepo.findByIsActive(true)?.let {
            schoolYearRepo.save(it.copy(isActive = false))
        }
        // Also deactivate any active quarters when activating a new school year
        schoolYearQuarterRepo.findByStatus(QuarterStatus.ACTIVE).forEach { quarter ->
            schoolYearQuarterRepo.save(quarter.copy(status = QuarterStatus.CLOSED, updatedAt = LocalDateTime.now()))
        }
        return schoolYearRepo.save(schoolYear.copy(isActive = true))
    }

    @Transactional
    override fun archiveSchoolYear(id: Long): SchoolYear {
        val schoolYear = schoolYearRepo.findById(id).orElseThrow { RuntimeException("School year not found with id: $id") }
        return schoolYearRepo.save(schoolYear.copy(
            isArchived = !schoolYear.isArchived,
            archivedAt = if (!schoolYear.isArchived) LocalDateTime.now() else null
        ))
    }

    override fun deleteSchoolYear(id: Long) = schoolYearRepo.deleteById(id)

    // School Year Quarter Management
    override fun getActiveQuarter(): SchoolYearQuarter? = schoolYearQuarterRepo.findFirstByStatusOrderByCreatedAtDesc(QuarterStatus.ACTIVE)

    override fun getQuartersBySchoolYear(schoolYearId: Long): List<SchoolYearQuarterDto> = schoolYearQuarterRepo.findQuartersAsDtoBySchoolYearId(schoolYearId)

    @Transactional
    override fun createQuarter(quarter: SchoolYearQuarter): SchoolYearQuarter {
        logger.info("Creating quarter: ${quarter.quarter} for school year ID: ${quarter.schoolYear.id}")

        // Load the full school year entity from database to ensure data integrity
        val schoolYear = schoolYearRepo.findById(quarter.schoolYear.id)
            .orElseThrow { IllegalArgumentException("School year with id ${quarter.schoolYear.id} not found") }

        logger.debug("Loaded school year: ${schoolYear.startDate.year}-${schoolYear.endDate.year}")

        // Validate quarter dates
        if (quarter.endDate.isBefore(quarter.startDate)) {
            throw IllegalArgumentException("End date must be after start date")
        }

        // Validate custom months if provided
        if (quarter.customMonths.isNotEmpty()) {
            if (quarter.customMonths.any { it !in 1..12 }) {
                throw IllegalArgumentException("Custom months must be between 1 and 12")
            }
            // Check for overlapping custom months within the same school year
            val schoolYearQuarters = schoolYearQuarterRepo.findBySchoolYearId(schoolYear.id)
            val overlappingMonths = schoolYearQuarters.flatMap { it.customMonths }.intersect(quarter.customMonths)
            if (overlappingMonths.isNotEmpty()) {
                throw IllegalArgumentException("Custom months ${overlappingMonths.joinToString()} are already assigned to another quarter in this school year")
            }
        }

        // Ensure no duplicate quarters for the same school year
        val existing = schoolYearQuarterRepo.findBySchoolYearIdAndQuarter(schoolYear.id, quarter.quarter)
        if (existing != null) {
            throw IllegalArgumentException("Quarter ${quarter.quarter} already exists for this school year")
        }

        // Create the quarter with the properly loaded school year
        val quarterToCreate = quarter.copy(schoolYear = schoolYear)
        val savedQuarter = schoolYearQuarterRepo.save(quarterToCreate)

        logger.info("Successfully created quarter: ${savedQuarter.quarter} with ID: ${savedQuarter.id}")
        return savedQuarter
    }

    @Transactional
    override fun activateQuarter(id: Long): SchoolYearQuarter {
        val quarter = schoolYearQuarterRepo.findById(id).orElseThrow { RuntimeException("Quarter not found with id: $id") }

        // Deactivate current active quarter if any
        schoolYearQuarterRepo.findByStatus(QuarterStatus.ACTIVE).forEach {
            schoolYearQuarterRepo.save(it.copy(status = QuarterStatus.CLOSED, updatedAt = LocalDateTime.now()))
        }

        val updatedQuarter = schoolYearQuarterRepo.save(quarter.copy(status = QuarterStatus.ACTIVE, updatedAt = LocalDateTime.now()))

        // Broadcast the update via WebSocket
        webSocketController?.broadcastQuarterUpdate(updatedQuarter)

        return updatedQuarter
    }

    @Transactional
    override fun closeQuarter(id: Long): SchoolYearQuarter {
        val quarter = schoolYearQuarterRepo.findById(id).orElseThrow { RuntimeException("Quarter not found with id: $id") }
        return schoolYearQuarterRepo.save(quarter.copy(status = QuarterStatus.CLOSED, updatedAt = LocalDateTime.now()))
    }

    @Transactional
    override fun updateQuarterStatus(id: Long, status: QuarterStatus): SchoolYearQuarter {
        val quarter = schoolYearQuarterRepo.findById(id).orElseThrow { RuntimeException("Quarter not found with id: $id") }

        if (status == QuarterStatus.ACTIVE) {
            // Deactivate current active quarter if any
            schoolYearQuarterRepo.findByStatus(QuarterStatus.ACTIVE).forEach {
                schoolYearQuarterRepo.save(it.copy(status = QuarterStatus.CLOSED, updatedAt = LocalDateTime.now()))
            }
        }

        return schoolYearQuarterRepo.save(quarter.copy(status = status, updatedAt = LocalDateTime.now()))
    }

    @Transactional
    override fun updateQuarterMonths(id: Long, customMonths: Set<Int>): SchoolYearQuarter {
        val quarter = schoolYearQuarterRepo.findById(id).orElseThrow { RuntimeException("Quarter not found with id: $id") }

        // Validate custom months
        if (customMonths.any { it !in 1..12 }) {
            throw IllegalArgumentException("Custom months must be between 1 and 12")
        }

        // Check for overlapping custom months within the same school year
        val schoolYearQuarters = schoolYearQuarterRepo.findBySchoolYearId(quarter.schoolYear.id).filter { it.id != id }
        val overlappingMonths = schoolYearQuarters.flatMap { it.customMonths }.intersect(customMonths)
        if (overlappingMonths.isNotEmpty()) {
            throw IllegalArgumentException("Custom months ${overlappingMonths.joinToString()} are already assigned to another quarter in this school year")
        }

        val updatedQuarter = schoolYearQuarterRepo.save(quarter.copy(customMonths = customMonths, updatedAt = LocalDateTime.now()))

        // Broadcast the update via WebSocket if the quarter is active
        if (updatedQuarter.status == QuarterStatus.ACTIVE) {
            webSocketController?.broadcastQuarterUpdate(updatedQuarter)
        }

        return updatedQuarter
    }

    override fun getCurrentQuarterMonths(): Set<Int>? {
        val activeQuarter = getActiveQuarter()
        return activeQuarter?.customMonths?.takeIf { it.isNotEmpty() }
    }

    // School Profile Management
    override fun getSchoolProfile(): SchoolProfileEntity =
        schoolProfileRepo.findFirstByOrderByUpdatedAtDesc()
            ?: schoolProfileRepo.save(
                SchoolProfileEntity(
                    name = "Academia de San Martin",
                    address = "Daanbantayan, Cebu",
                    contactInfo = "info@adsm.com",
                    email = null,
                    officeHours = null,
                    logoUrl = null,
                    themeColors = mapOf()
                )
            )

    override fun updateSchoolProfile(profile: SchoolProfileEntity): SchoolProfileEntity {
        val existing = getSchoolProfile()
        return schoolProfileRepo.save(
            existing.copy(
                name = profile.name,
                address = profile.address,
                contactInfo = profile.contactInfo,
                email = profile.email,
                officeHours = profile.officeHours,
                logoUrl = profile.logoUrl,
                themeColors = profile.themeColors,
                updatedAt = LocalDateTime.now()
            )
        )
    }

    override fun deleteSchoolProfile(id: Long) = schoolProfileRepo.deleteById(id)

    // Security Settings
    override fun getSecuritySettings(): SecuritySettings =
        securitySettingsRepo.findFirstByOrderByUpdatedAtDesc()
            ?: securitySettingsRepo.save(SecuritySettings())

    override fun updateSecuritySettings(settings: SecuritySettings): SecuritySettings {
        // Validate security settings
        if (settings.passwordMinLength < 6 || settings.passwordMinLength > 128) {
            throw IllegalArgumentException("Password minimum length must be between 6 and 128 characters")
        }
        if (settings.passwordExpirationDays < 30 || settings.passwordExpirationDays > 365) {
            throw IllegalArgumentException("Password expiration must be between 30 and 365 days")
        }
        return securitySettingsRepo.save(settings)
    }

    override fun deleteSecuritySettings(id: Long) = securitySettingsRepo.deleteById(id)

    // Notification Templates
    override fun getAllTemplates(): List<NotificationTemplate> =
        notificationTemplateRepo.findAll()

    override fun getTemplatesByCategory(category: String): List<NotificationTemplate> =
        notificationTemplateRepo.findByCategory(category)

    override fun createTemplate(template: NotificationTemplate): NotificationTemplate =
        notificationTemplateRepo.save(template)

    override fun updateTemplate(id: Long, template: NotificationTemplate): NotificationTemplate {
        val existing = notificationTemplateRepo.findById(id).orElseThrow { RuntimeException("Notification template not found with id: $id") }
        return notificationTemplateRepo.save(template.copy(
            id = existing.id,
            createdAt = existing.createdAt,
            updatedAt = LocalDateTime.now()
        ))
    }

    override fun deleteTemplate(id: Long) = notificationTemplateRepo.deleteById(id)

    // Data Backup & Retention
    override fun getAllBackups(): List<BackupPoint> =
        backupPointRepo.findAll()

    override fun getRecentBackups(): List<BackupPoint> =
        backupPointRepo.findTop10ByOrderByDateDesc()

    @Transactional
    override fun createBackup(): BackupPoint {
        // Create pending backup entry
        val backup = backupPointRepo.save(BackupPoint(
            date = LocalDateTime.now(),
            size = 0,
            status = BackupStatus.IN_PROGRESS,
            filePath = null
        ))

        // TODO: Implement actual backup logic here
        // This would involve:
        // 1. Creating a database dump
        // 2. Compressing the dump
        // 3. Storing it in a secure location
        // 4. Updating the backup record with final size and status

        return backup
    }

    override fun completeBackup(id: Long, size: Long, filePath: String): BackupPoint {
        val backup = backupPointRepo.findById(id).orElseThrow { RuntimeException("Backup point not found with id: $id") }
        if (size <= 0) {
            throw IllegalArgumentException("Backup size must be positive")
        }
        if (filePath.isBlank()) {
            throw IllegalArgumentException("File path cannot be blank")
        }
        return backupPointRepo.save(backup.copy(
            size = size,
            status = BackupStatus.COMPLETED,
            filePath = filePath
        ))
    }

    override fun failBackup(id: Long): BackupPoint {
        val backup = backupPointRepo.findById(id).orElseThrow { RuntimeException("Backup point not found with id: $id") }
        return backupPointRepo.save(backup.copy(
            status = BackupStatus.FAILED
        ))
    }

    override fun restoreBackup(id: Long): BackupPoint {
        val backup = backupPointRepo.findById(id).orElseThrow { RuntimeException("Backup point not found with id: $id") }

        // TODO: Implement actual restore logic here
        // This would involve:
        // 1. Validating the backup file exists
        // 2. Creating a temporary backup of current state
        // 3. Restoring the database from the backup file
        // 4. Verifying the restore was successful

        return backupPointRepo.save(backup.copy(
            status = BackupStatus.RESTORED,
            restoredAt = LocalDateTime.now()
        ))
    }
}
