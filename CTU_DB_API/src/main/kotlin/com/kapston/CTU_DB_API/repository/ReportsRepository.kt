package com.kapston.CTU_DB_API.repository

import com.kapston.CTU_DB_API.domain.entity.AttendanceEntity
import com.kapston.CTU_DB_API.domain.entity.FeedbackEntity
import com.kapston.CTU_DB_API.domain.entity.GradeEntity
import com.kapston.CTU_DB_API.domain.entity.ScheduleEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.*

@Repository
interface ReportsRepository : JpaRepository<GradeEntity, UUID> {

    // Grade Reports
    @Query("""
        SELECT g.subject.name as subjectName,
               AVG(g.score) as averageGrade,
               COUNT(CASE WHEN g.score >= 75 THEN 1 END) as passingCount,
               COUNT(g) as totalCount,
               MIN(g.score) as lowestGrade,
               MAX(g.score) as highestGrade
        FROM GradeEntity g
        WHERE g.section = :sectionId
        AND g.quarter = :quarter
        GROUP BY g.subject.id, g.subject.name
        ORDER BY g.subject.name
    """)
    fun getGradeSummaryBySectionAndQuarter(
        @Param("sectionId") sectionId: UUID,
        @Param("quarter") quarter: String
    ): List<Array<Any>>

    @Query("""
        SELECT g.quarter as quarter,
               AVG(g.score) as averageGrade,
               COUNT(CASE WHEN g.score >= 75 THEN 1 END) as passingCount,
               COUNT(g) as totalCount
        FROM GradeEntity g
        WHERE g.section = :sectionId
        GROUP BY g.quarter
        ORDER BY g.quarter
    """)
    fun getGradeTrendsBySection(
        @Param("sectionId") sectionId: UUID
    ): List<Array<Any>>

    // Attendance Reports
    @Query("""
        SELECT a.student.id as studentId,
               CONCAT(a.student.firstName, ' ', a.student.lastName) as studentName,
               COUNT(CASE WHEN a.status = 'PRESENT' THEN 1 END) as presentCount,
               COUNT(CASE WHEN a.status = 'ABSENT' THEN 1 END) as absentCount,
               COUNT(CASE WHEN a.status = 'LATE' THEN 1 END) as lateCount,
               COUNT(a) as totalDays,
               ROUND((COUNT(CASE WHEN a.status = 'PRESENT' THEN 1 END) * 100.0) / COUNT(a), 2) as attendanceRate
        FROM AttendanceEntity a
        WHERE a.section = :sectionId
        AND a.quarter = :quarter
        GROUP BY a.student.id, a.student.firstName, a.student.lastName
        ORDER BY studentName
    """)
    fun getAttendanceBySectionAndQuarter(
        @Param("sectionId") sectionId: UUID,
        @Param("quarter") quarter: String
    ): List<Array<Any>>

    @Query("""
        SELECT a.attendanceDate as date,
               COUNT(CASE WHEN a.status = 'PRESENT' THEN 1 END) as presentCount,
               COUNT(CASE WHEN a.status = 'ABSENT' THEN 1 END) as absentCount,
               COUNT(CASE WHEN a.status = 'LATE' THEN 1 END) as lateCount,
               COUNT(a) as totalStudents
        FROM AttendanceEntity a
        WHERE a.section = :sectionId
        AND a.quarter = :quarter
        GROUP BY a.attendanceDate
        ORDER BY a.attendanceDate
    """)
    fun getDailyAttendanceBySectionAndQuarter(
        @Param("sectionId") sectionId: UUID,
        @Param("quarter") quarter: String
    ): List<Array<Any>>

    // Feedback Reports
    @Query("""
        SELECT f FROM FeedbackEntity f
        LEFT JOIN FETCH f.student
        LEFT JOIN FETCH f.section
        WHERE (:sectionId IS NULL OR f.section = :sectionId)
        AND (:quarter IS NULL OR f.quarter = :quarter)
        ORDER BY f.createdAt DESC
    """)
    fun getFeedbackReports(
        @Param("sectionId") sectionId: UUID?,
        @Param("quarter") quarter: String?
    ): List<FeedbackEntity>

    // Teacher Load Reports
    @Query("""
        SELECT s.teacher.id as teacherId,
               CONCAT(s.teacher.firstName, ' ', s.teacher.lastName) as teacherName,
               COUNT(s) as subjectCount,
               STRING_AGG(DISTINCT s.subject.name, ', ') as subjects,
               STRING_AGG(DISTINCT s.section.name, ', ') as sections
        FROM ScheduleEntity s
        INNER JOIN SchoolYearQuarter q ON q.schoolYear.id = (
            SELECT sy.id FROM SchoolYear sy WHERE sy.isActive = true
        )
        WHERE (:teacherId IS NULL OR s.teacher.id = :teacherId)
        AND q.quarter = :quarter
        AND s.startTime >= q.startDate
        AND s.endTime <= q.endDate
        AND (:customMonths IS NULL OR
             MONTH(s.startTime) IN :customMonths OR
             MONTH(s.endTime) IN :customMonths)
        GROUP BY s.teacher.id, s.teacher.firstName, s.teacher.lastName
        ORDER BY teacherName
    """)
    fun getTeacherLoadSummary(
        @Param("teacherId") teacherId: UUID?,
        @Param("quarter") quarter: String,
        @Param("customMonths") customMonths: Set<Int>?
    ): List<Array<Any>>

    @Query("""
        SELECT s.teacher.id as teacherId,
               CONCAT(s.teacher.firstName, ' ', s.teacher.lastName) as teacherName,
               COUNT(s) as subjectCount,
               STRING_AGG(DISTINCT s.subject.name, ', ') as subjects,
               STRING_AGG(DISTINCT s.section.name, ', ') as sections
        FROM ScheduleEntity s
        INNER JOIN SchoolYearQuarter q ON q.schoolYear.id = (
            SELECT sy.id FROM SchoolYear sy WHERE sy.isActive = true
        )
        WHERE (:teacherId IS NULL OR s.teacher.id = :teacherId)
        AND q.quarter = :quarter
        AND CAST(s.startTime AS LocalDate) >= q.startDate
        AND CAST(s.endTime AS LocalDate) <= q.endDate
        AND (:customMonths IS NULL OR
             MONTH(s.startTime) IN :customMonths OR
             MONTH(s.endTime) IN :customMonths)
        GROUP BY s.teacher.id, s.teacher.firstName, s.teacher.lastName
        ORDER BY teacherName
    """)
    fun getTeacherLoadSummaryByQuarter(
        @Param("teacherId") teacherId: UUID?,
        @Param("quarter") quarter: String,
        @Param("customMonths") customMonths: Set<Int>?
    ): List<Array<Any>>

    // Usage Statistics (simplified - would need audit logs for full implementation)
    @Query("""
        SELECT COUNT(DISTINCT g.student.id) as activeStudents,
               COUNT(DISTINCT g.section.id) as activeSections,
               COUNT(g) as totalGrades
        FROM GradeEntity g
        WHERE g.updatedAt >= :startDate
    """)
    fun getBasicUsageStats(
        @Param("startDate") startDate: LocalDate
    ): Array<Long>

    // Additional helper queries
    @Query("SELECT DISTINCT g.quarter FROM GradeEntity g ORDER BY g.quarter")
    fun getAvailableQuarters(): List<String>

    @Query("SELECT DISTINCT YEAR(g.createdAt) FROM GradeEntity g ORDER BY YEAR(g.createdAt) DESC")
    fun getAvailableYears(): List<Int>

    // Sections list for reports
    @Query("""
        SELECT s.id as sectionId,
               s.name as sectionName,
               s.gradeLevel as gradeLevel,
               CONCAT(s.adviser.firstName, ' ', s.adviser.lastName) as adviserName,
               s.adviser.id as adviserId
        FROM SectionEntity s
        LEFT JOIN s.adviser
        ORDER BY s.gradeLevel, s.name
    """)
    fun getAllSectionsForReports(): List<Array<Any>>
}
