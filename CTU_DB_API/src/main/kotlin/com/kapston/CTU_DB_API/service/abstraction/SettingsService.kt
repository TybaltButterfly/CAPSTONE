package com.kapston.CTU_DB_API.service.abstraction

import com.kapston.CTU_DB_API.model.*

interface SettingsService {
    // School Year Management
    fun getActiveSchoolYear(): SchoolYear?
    fun getAllSchoolYears(): List<SchoolYear>
    fun createSchoolYear(schoolYear: SchoolYear): SchoolYear
    fun activateSchoolYear(id: Long): SchoolYear
    fun archiveSchoolYear(id: Long): SchoolYear
    fun deleteSchoolYear(id: Long)

    // School Profile Management
    fun getSchoolProfile(): SchoolProfile
    fun updateSchoolProfile(profile: SchoolProfile): SchoolProfile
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
