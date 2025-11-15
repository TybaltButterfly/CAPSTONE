package com.kapston.CTU_DB_API.repository

import com.kapston.CTU_DB_API.domain.entity.ScheduleEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.time.LocalDateTime
import java.util.UUID

interface ScheduleRepository: JpaRepository<ScheduleEntity, UUID> {
    @Query("""
    SELECT COUNT(s) 
    FROM ScheduleEntity s 
    WHERE s.teacher.id = :teacherId
    GROUP BY s.teacher.id
    """)
    fun countTeacherSchedules(teacherId: UUID): Int?

    @Query("""
    SELECT s 
    FROM ScheduleEntity s 
    WHERE s.teacher.id = :teacherId
    AND s.days = :days
    ORDER BY s.startTime
    """)
    fun findTeacherSchedulesByDay(teacherId: UUID, days: String): List<ScheduleEntity>

    @Query(
        """
    SELECT s FROM ScheduleEntity s
    WHERE s.teacher.id = :teacherId
      AND s.days = :days
      AND (s.startTime < :endTime AND s.endTime > :startTime)
    """
    )
    fun findConflictingSchedules(
        teacherId: UUID,
        days: String,
        startTime: LocalDateTime,
        endTime: LocalDateTime
    ): List<ScheduleEntity>

    @Query(
        """
    SELECT s FROM ScheduleEntity s
    WHERE s.section.id = :sectionId
      AND s.days = :days
      AND (
        (s.startTime < :endTime AND s.endTime > :startTime)
        OR EXISTS (
            SELECT 1 FROM ScheduleEntity s2
            WHERE s2.section.id = s.section.id
            AND s2.days = s.days
            AND s2.startTime = s.startTime
            AND s2.subject.id != s.subject.id
        )
        OR EXISTS (
            SELECT 1 FROM ScheduleEntity s3
            WHERE s3.teacher.id = s.teacher.id
            AND s3.days = s.days
            AND s3.section.id != s.section.id
            AND (s3.startTime < :endTime AND s3.endTime > :startTime)
        )
        OR (
            SELECT COUNT(s4) FROM ScheduleEntity s4
            WHERE s4.teacher.id = s.teacher.id
            AND s4.days = s.days
        ) >= 6
        OR EXISTS (
            SELECT 1 FROM ScheduleEntity s5
            WHERE s5.teacher.id = s.teacher.id
            AND s5.days = s.days
            AND (
                (s5.endTime > s.startTime
                AND FUNCTION('TIMESTAMPDIFF', MINUTE, s5.endTime, s.startTime) < 15)
                OR
                (s.endTime > s5.startTime
                AND FUNCTION('TIMESTAMPDIFF', MINUTE, s.endTime, s5.startTime) < 15)
            )
        )
      )
      AND (:excludeTeacherId IS NULL OR s.teacher.id != :excludeTeacherId)
    """
    )
    fun findSectionTimeConflicts(
        sectionId: UUID,
        days: String,
        startTime: LocalDateTime,
        endTime: LocalDateTime,
        excludeTeacherId: UUID? = null
    ): List<ScheduleEntity>

    @Query(
        """
    SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END
    FROM ScheduleEntity s
    WHERE s.section.id = :sectionId
      AND s.days = :days
      AND (s.startTime = :startTime AND s.endTime = :endTime)
      AND s.teacher.id != :excludeTeacherId
    """
    )
    fun hasExactTimeConflict(
        sectionId: UUID,
        days: String,
        startTime: LocalDateTime,
        endTime: LocalDateTime,
        excludeTeacherId: UUID
    ): Boolean

    @Query(
        """
    SELECT s FROM ScheduleEntity s
    WHERE s.subject.id = :subjectId
      AND s.section.id = :sectionId
      AND s.days = :days
    """
    )
    fun findSubjectSectionConflicts(
        subjectId: UUID,
        sectionId: UUID,
        days: String
    ): List<ScheduleEntity>

    @Query(
        """
    SELECT s FROM ScheduleEntity s
    WHERE s.days = :days
      AND (s.startTime < :endTime AND s.endTime > :startTime)
    """
    )
    fun findTimeSlotConflicts(
        days: String,
        startTime: LocalDateTime,
        endTime: LocalDateTime
    ): List<ScheduleEntity>

    @Query("SELECT s FROM ScheduleEntity s LEFT JOIN FETCH s.teacher LEFT JOIN FETCH s.subject LEFT JOIN FETCH s.section")
    fun findAllWithDetails(): List<ScheduleEntity>

    @Query("SELECT s FROM ScheduleEntity s LEFT JOIN FETCH s.teacher LEFT JOIN FETCH s.subject LEFT JOIN FETCH s.section WHERE s.id = :id")
    fun findByIdWithDetails(id: UUID): ScheduleEntity?

    @Query(
        """
    SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END
    FROM ScheduleEntity s
    WHERE s.teacher.id = :teacherId
      AND s.subject.name = :subjectName
      AND s.section.name = :sectionName
      AND s.startTime = :startTime
      AND s.endTime = :endTime
    """
    )
    fun hasScheduleExists(
        teacherId: UUID,
        subjectName: String,
        sectionName: String,
        startTime: LocalDateTime,
        endTime: LocalDateTime
    ): Boolean

    @Query("""
        SELECT s FROM ScheduleEntity s
        LEFT JOIN FETCH s.teacher
        LEFT JOIN FETCH s.subject
        LEFT JOIN FETCH s.section
        WHERE s.teacher.id = :teacherId
        ORDER BY s.days, s.startTime
    """)
    fun findTeacherSchedules(teacherId: UUID): List<ScheduleEntity>

    @Query("""
        SELECT s FROM ScheduleEntity s
        LEFT JOIN FETCH s.teacher
        LEFT JOIN FETCH s.subject
        LEFT JOIN FETCH s.section
        WHERE s.teacher.id = :teacherId
        AND (:quarter IS NULL OR EXISTS (
            SELECT 1 FROM SchoolYearQuarter q
            WHERE q.schoolYear.id = (
                SELECT sy.id FROM SchoolYear sy WHERE sy.isActive = true
            )
            AND q.quarter = :quarter
            AND CAST(s.startTime AS LocalDate) >= q.startDate
            AND CAST(s.endTime AS LocalDate) <= q.endDate
            AND (:customMonths IS NULL OR
                 MONTH(s.startTime) IN :customMonths OR
                 MONTH(s.endTime) IN :customMonths)
        ))
        ORDER BY s.days, s.startTime
    """)
    fun findTeacherSchedulesByQuarter(
        teacherId: UUID,
        quarter: String?,
        customMonths: Set<Int>?
    ): List<ScheduleEntity>
}
