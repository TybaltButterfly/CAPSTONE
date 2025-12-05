package com.kapston.CTU_DB_API.controller

import com.kapston.CTU_DB_API.domain.dto.response.*
import com.kapston.CTU_DB_API.service.abstraction.DashboardService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/dashboard")
@PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'ADVISER', 'STUDENT')")
class DashboardController(
    private val dashboardService: DashboardService
) {

    @GetMapping("/teacher-load-status")
    fun getTeacherLoadStatus(): ResponseEntity<List<TeacherLoadStatusResponse>> {
        val loadStatus = dashboardService.getTeacherLoadStatus()
        return ResponseEntity.ok(loadStatus)
    }

    @GetMapping("/stats")
    fun getDashboardStats(): ResponseEntity<DashboardStatsResponse> {
        val stats = dashboardService.getDashboardStats()
        return ResponseEntity.ok(stats)
    }

    @GetMapping("/subjects-overview")
    fun getSubjectsOverview(): ResponseEntity<List<SubjectOverviewResponse>> {
        val overview = dashboardService.getSubjectsOverview()
        return ResponseEntity.ok(overview)
    }

    @GetMapping("/teacher-loads-overview")
    fun getTeacherLoadsOverview(): ResponseEntity<List<TeacherLoadOverviewResponse>> {
        val overview = dashboardService.getTeacherLoadsOverview()
        return ResponseEntity.ok(overview)
    }

    @GetMapping("/sections-overview")
    fun getSectionsOverview(): ResponseEntity<List<SectionOverviewResponse>> {
        val overview = dashboardService.getSectionsOverview()
        return ResponseEntity.ok(overview)
    }

    @GetMapping("/subjects-by-grade")
    fun getSubjectsByGrade(): ResponseEntity<List<SubjectsByGradeResponse>> {
        val data = dashboardService.getSubjectsByGrade()
        return ResponseEntity.ok(data)
    }

    @GetMapping("/students-per-section")
    fun getStudentsPerSection(): ResponseEntity<List<StudentsPerSectionResponse>> {
        val data = dashboardService.getStudentsPerSection()
        return ResponseEntity.ok(data)
    }
}
