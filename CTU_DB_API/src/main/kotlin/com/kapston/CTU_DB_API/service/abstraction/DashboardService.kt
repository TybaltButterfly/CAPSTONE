package com.kapston.CTU_DB_API.service.abstraction

import com.kapston.CTU_DB_API.domain.dto.response.*
import java.util.UUID

interface DashboardService {
    fun getTeacherLoadStatus(): List<TeacherLoadStatusResponse>
    fun getDashboardStats(): DashboardStatsResponse
    fun getSubjectsOverview(): List<SubjectOverviewResponse>
    fun getTeacherLoadsOverview(): List<TeacherLoadOverviewResponse>
    fun getSectionsOverview(): List<SectionOverviewResponse>
    fun getSubjectsByGrade(): List<SubjectsByGradeResponse>
    fun getStudentsPerSection(): List<StudentsPerSectionResponse>

    fun getStudentDashboardData(studentId: UUID): StudentDashboardResponse
}
