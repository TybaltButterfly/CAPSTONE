package com.kapston.CTU_DB_API.controller

import com.kapston.CTU_DB_API.model.*
import com.kapston.CTU_DB_API.service.abstraction.SettingsService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api")
@PreAuthorize("hasRole('ADMIN')")
class SettingsController(private val settingsService: SettingsService) {

    // School Year Endpoints
    @GetMapping("/school-year")
    fun getSchoolYears(): ResponseEntity<List<SchoolYear>> =
        ResponseEntity.ok(settingsService.getAllSchoolYears())

    @GetMapping("/school-year/active")
    fun getActiveSchoolYear(): ResponseEntity<SchoolYear?> =
        ResponseEntity.ok(settingsService.getActiveSchoolYear())

    @PostMapping("/school-year")
    fun createSchoolYear(@Valid @RequestBody schoolYear: SchoolYear): ResponseEntity<SchoolYear> =
        ResponseEntity.ok(settingsService.createSchoolYear(schoolYear))

    @PatchMapping("/school-year/{id}/activate")
    fun activateSchoolYear(@PathVariable id: Long): ResponseEntity<SchoolYear> =
        ResponseEntity.ok(settingsService.activateSchoolYear(id))

    @PatchMapping("/school-year/{id}/archive")
    fun archiveSchoolYear(@PathVariable id: Long): ResponseEntity<SchoolYear> =
        ResponseEntity.ok(settingsService.archiveSchoolYear(id))

    @DeleteMapping("/school-year/{id}")
    fun deleteSchoolYear(@PathVariable id: Long): ResponseEntity<Unit> =
        ResponseEntity.ok(settingsService.deleteSchoolYear(id))

    // School Profile Endpoints
    @GetMapping("/school-profile")
    fun getSchoolProfile(): ResponseEntity<SchoolProfile> =
        ResponseEntity.ok(settingsService.getSchoolProfile())

    @PatchMapping("/school-profile")
    fun updateSchoolProfile(@Valid @RequestBody profile: SchoolProfile): ResponseEntity<SchoolProfile> =
        ResponseEntity.ok(settingsService.updateSchoolProfile(profile))

    @DeleteMapping("/school-profile/{id}")
    fun deleteSchoolProfile(@PathVariable id: Long): ResponseEntity<Unit> =
        ResponseEntity.ok(settingsService.deleteSchoolProfile(id))

    // Security Settings Endpoints
    @GetMapping("/security/settings")
    fun getSecuritySettings(): ResponseEntity<SecuritySettings> =
        ResponseEntity.ok(settingsService.getSecuritySettings())

    @PatchMapping("/security/settings")
    fun updateSecuritySettings(@RequestBody settings: SecuritySettings): ResponseEntity<SecuritySettings> =
        ResponseEntity.ok(settingsService.updateSecuritySettings(settings))

    @DeleteMapping("/security/settings/{id}")
    fun deleteSecuritySettings(@PathVariable id: Long): ResponseEntity<Unit> =
        ResponseEntity.ok(settingsService.deleteSecuritySettings(id))

    // Notification Templates Endpoints
    @GetMapping("/notifications/templates")
    fun getAllTemplates(): ResponseEntity<List<NotificationTemplate>> =
        ResponseEntity.ok(settingsService.getAllTemplates())

    @GetMapping("/notifications/templates/category/{category}")
    fun getTemplatesByCategory(@PathVariable category: String): ResponseEntity<List<NotificationTemplate>> =
        ResponseEntity.ok(settingsService.getTemplatesByCategory(category))

    @PostMapping("/notifications/templates")
    fun createTemplate(@Valid @RequestBody template: NotificationTemplate): ResponseEntity<NotificationTemplate> =
        ResponseEntity.ok(settingsService.createTemplate(template))

    @PatchMapping("/notifications/templates/{id}")
    fun updateTemplate(
        @PathVariable id: Long,
        @RequestBody template: NotificationTemplate
    ): ResponseEntity<NotificationTemplate> =
        ResponseEntity.ok(settingsService.updateTemplate(id, template))

    @DeleteMapping("/notifications/templates/{id}")
    fun deleteTemplate(@PathVariable id: Long): ResponseEntity<Unit> =
        ResponseEntity.ok(settingsService.deleteTemplate(id))

    // Backup & Retention Endpoints
    @GetMapping("/system/backup")
    fun getBackups(): ResponseEntity<List<BackupPoint>> =
        ResponseEntity.ok(settingsService.getRecentBackups())

    @PostMapping("/system/backup")
    fun createBackup(): ResponseEntity<BackupPoint> =
        ResponseEntity.ok(settingsService.createBackup())

    @PatchMapping("/system/backup/{id}/complete")
    fun completeBackup(
        @PathVariable id: Long,
        @RequestParam size: Long,
        @RequestParam filePath: String
    ): ResponseEntity<BackupPoint> =
        ResponseEntity.ok(settingsService.completeBackup(id, size, filePath))

    @PatchMapping("/system/backup/{id}/fail")
    fun failBackup(@PathVariable id: Long): ResponseEntity<BackupPoint> =
        ResponseEntity.ok(settingsService.failBackup(id))

    @PostMapping("/system/backup/{id}/restore")
    fun restoreBackup(@PathVariable id: Long): ResponseEntity<BackupPoint> =
        ResponseEntity.ok(settingsService.restoreBackup(id))
}
