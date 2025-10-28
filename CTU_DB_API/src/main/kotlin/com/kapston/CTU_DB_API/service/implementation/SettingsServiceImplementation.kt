package com.kapston.CTU_DB_API.service.implementation

import com.kapston.CTU_DB_API.model.*
import com.kapston.CTU_DB_API.repository.*
import com.kapston.CTU_DB_API.service.abstraction.SettingsService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class SettingsServiceImplementation(
    private val schoolYearRepo: SchoolYearRepository,
    private val schoolProfileRepo: SchoolProfileRepository,
    private val securitySettingsRepo: SecuritySettingsRepository,
    private val notificationTemplateRepo: NotificationTemplateRepository,
    private val backupPointRepo: BackupPointRepository
) : SettingsService {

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
            throw IllegalArgumentException("School year must span exactly one academic year")
        }

        if (schoolYear.isActive) {
            // Deactivate current active year if any
            schoolYearRepo.findByIsActive(true)?.let {
                schoolYearRepo.save(it.copy(isActive = false))
            }
        }
        return schoolYearRepo.save(schoolYear)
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

    // School Profile Management
    override fun getSchoolProfile(): SchoolProfile =
        schoolProfileRepo.findFirstByOrderByUpdatedAtDesc()
            ?: schoolProfileRepo.save(SchoolProfile(
                name = "Academia de San Martin",
                address = "Daanbantayan, Cebu",
                contactInfo = "info@adsm.com",
                email = null,
                officeHours = null,
                logoUrl = null,
                themeColors = mapOf()
            ))

    override fun updateSchoolProfile(profile: SchoolProfile): SchoolProfile {
        val existing = getSchoolProfile()
        return schoolProfileRepo.save(existing.copy(
            name = profile.name,
            address = profile.address,
            contactInfo = profile.contactInfo,
            email = profile.email,
            officeHours = profile.officeHours,
            logoUrl = profile.logoUrl,
            themeColors = profile.themeColors,
            updatedAt = LocalDateTime.now()
        ))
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
