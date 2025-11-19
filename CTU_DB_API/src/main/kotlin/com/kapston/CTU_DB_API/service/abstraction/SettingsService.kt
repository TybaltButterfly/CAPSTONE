package com.kapston.CTU_DB_API.service.abstraction

import com.kapston.CTU_DB_API.domain.entity.SchoolProfileEntity
import com.kapston.CTU_DB_API.model.*

interface SettingsService {
    // School Year Management
    fun getActiveSchoolYear(): SchoolYear?
    fun getAllSchoolYears(): List<SchoolYear>
    fun createSchoolYear(schoolYear: SchoolYear): SchoolYear
    fun activateSchoolYear(id: Long): SchoolYear
    fun archiveSchoolYear(id: Long): SchoolYear
    fun deleteSchoolYear(id: Long)

    // School Year Quarter Management
    fun getActiveQuarter(): SchoolYearQuarter?
    fun getQuartersBySchoolYear(schoolYearId: Long): List<SchoolYearQuarterDto>
    fun createQuarter(quarter: SchoolYearQuarter): SchoolYearQuarter
    fun activateQuarter(id: Long): SchoolYearQuarter
    fun closeQuarter(id: Long): SchoolYearQuarter
    fun updateQuarterStatus(id: Long, status: QuarterStatus): SchoolYearQuarter
    fun updateQuarterMonths(id: Long, customMonths: Set<Int>): SchoolYearQuarter
    fun getCurrentQuarterMonths(): Set<Int>?

    // School Profile Management
    fun getSchoolProfile(): SchoolProfileEntity
    fun updateSchoolProfile(profile: SchoolProfileEntity): SchoolProfileEntity
    fun deleteSchoolProfile(id: Long)

    // Security Settings
    fun getSecuritySettings(): SecuritySettings
    fun updateSecuritySettings(settings: SecuritySettings): SecuritySettings
    fun deleteSecuritySettings(id: Long)

    // Notification Templates
    fun getAllTemplates(): List<NotificationTemplate>
    fun getTemplatesByCategory(category: String): List<NotificationTemplate>
    fun createTemplate(template: NotificationTemplate): NotificationTemplate
    fun updateTemplate(id: Long, template: NotificationTemplate): NotificationTemplate
    fun deleteTemplate(id: Long)

    // Data Backup & Retention
    fun getAllBackups(): List<BackupPoint>
    fun getRecentBackups(): List<BackupPoint>
    fun createBackup(): BackupPoint
    fun completeBackup(id: Long, size: Long, filePath: String): BackupPoint
    fun failBackup(id: Long): BackupPoint
    fun restoreBackup(id: Long): BackupPoint
}
