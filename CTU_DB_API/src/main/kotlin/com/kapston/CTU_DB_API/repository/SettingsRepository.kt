package com.kapston.CTU_DB_API.repository

import com.kapston.CTU_DB_API.domain.entity.SchoolProfileEntity
import com.kapston.CTU_DB_API.domain.Enums.Quarter
import com.kapston.CTU_DB_API.model.*
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface SchoolYearRepository : JpaRepository<SchoolYear, Long> {
    fun findByIsActive(isActive: Boolean): SchoolYear?
    fun findByIsArchived(isArchived: Boolean): List<SchoolYear>
    fun findTop10ByOrderByCreatedAtDesc(): List<SchoolYear>
}

@Repository
interface SchoolYearQuarterRepository : JpaRepository<SchoolYearQuarter, Long> {
    @Query("SELECT q FROM SchoolYearQuarter q JOIN FETCH q.schoolYear WHERE q.schoolYear.id = :schoolYearId")
    fun findBySchoolYearId(schoolYearId: Long): List<SchoolYearQuarter>

    fun findQuartersAsDtoBySchoolYearId(schoolYearId: Long): List<SchoolYearQuarterDto> {
        return findBySchoolYearId(schoolYearId).map { it.toDto() }
    }

    fun findByStatus(status: QuarterStatus): List<SchoolYearQuarter>
    fun findBySchoolYearIdAndQuarter(schoolYearId: Long, quarter: Quarter): SchoolYearQuarter?
    fun findFirstByStatusOrderByCreatedAtDesc(status: QuarterStatus): SchoolYearQuarter?
}

@Repository
interface SchoolProfileRepository : JpaRepository<SchoolProfileEntity, Long> {
    fun findFirstByOrderByUpdatedAtDesc(): SchoolProfileEntity?
}

@Repository
interface SecuritySettingsRepository : JpaRepository<SecuritySettings, Long> {
    fun findFirstByOrderByUpdatedAtDesc(): SecuritySettings?
}

@Repository
interface NotificationTemplateRepository : JpaRepository<NotificationTemplate, Long> {
    fun findByCategory(category: String): List<NotificationTemplate>
    fun findByType(type: NotificationType): List<NotificationTemplate>
}

@Repository
interface BackupPointRepository : JpaRepository<BackupPoint, Long> {
    fun findByStatus(status: BackupStatus): List<BackupPoint>
    fun findByDateAfter(date: LocalDateTime): List<BackupPoint>
    fun findTop10ByOrderByDateDesc(): List<BackupPoint>
}
