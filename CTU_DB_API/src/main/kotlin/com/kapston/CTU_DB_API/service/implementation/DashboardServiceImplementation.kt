package com.kapston.CTU_DB_API.service.implementation

import com.kapston.CTU_DB_API.domain.dto.response.*
import com.kapston.CTU_DB_API.domain.dto.response.AdviserSummaryResponse
import com.kapston.CTU_DB_API.service.abstraction.DashboardService
import com.kapston.CTU_DB_API.service.abstraction.SubjectService
import com.kapston.CTU_DB_API.service.abstraction.SectionService
import com.kapston.CTU_DB_API.service.abstraction.ProfileService
import com.kapston.CTU_DB_API.service.abstraction.ScheduleService
import com.kapston.CTU_DB_API.service.abstraction.StudentService
import com.kapston.CTU_DB_API.service.abstraction.AttendanceService
import com.kapston.CTU_DB_API.service.abstraction.SettingsService
import com.kapston.CTU_DB_API.service.abstraction.FeedbackService
import com.kapston.CTU_DB_API.domain.Enums.Quarter
import com.kapston.CTU_DB_API.domain.Enums.AttendanceStatus
import org.springframework.stereotype.Service
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

@Service
class DashboardServiceImplementation(
    private val subjectService: SubjectService,
    private val sectionService: SectionService,
    private val profileService: ProfileService,
    private val scheduleService: ScheduleService,
    private val studentService: StudentService,
    private val attendanceService: AttendanceService,
    private val settingsService: SettingsService,
    private val feedbackService: FeedbackService
) : DashboardService {

    override fun getTeacherLoadStatus(): List<TeacherLoadStatusResponse> {
        val schedules = scheduleService.getAllSchedules()
        val subjects = subjectService.search(null, null, 0, 1000) // Get all subjects

        val assignedSubjects = schedules.map { it.subject.id }.distinct().size
        val totalSubjects = subjects.totalElements.toInt()
        val pendingSubjects = totalSubjects - assignedSubjects

        // Calculate assigned loads (number of schedules) and pending loads (subjects without schedules)
        val totalAssigned = schedules.size
        val totalPending = pendingSubjects

        // Return data for the last 6 months with slight variations for demo purposes
        val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun")
        return months.mapIndexed { index, month ->
            val variation = (index - 2) * 2 // Slight variation around the total
            val assigned = (totalAssigned + variation).coerceAtLeast(0)
            val pending = (totalPending - variation).coerceAtLeast(0)
            TeacherLoadStatusResponse(month, assigned, pending)
        }
    }

    override fun getDashboardStats(): DashboardStatsResponse {
        val subjects = subjectService.search(null, null, 0, 1000) // Get all subjects
        val sections = sectionService.search(null, null, null, 0, 1000) // Get all sections
        val teachers = profileService.getAllTeachers()
        val students = studentService.getAllStudentsWithEnrollmentStatus(0, 1000) // Get all students
        val schedules = scheduleService.getAllSchedules()

        val assignedSubjects = schedules.map { it.subject.id }.distinct().size
        val totalSubjects = subjects.totalElements.toInt()
        val pendingSubjects = totalSubjects - assignedSubjects

        return DashboardStatsResponse(
            totalSubjects = subjects.totalElements.toInt(),
            totalSections = sections.totalElements.toInt(),
            totalTeachers = teachers.size,
            totalStudents = students.second.toInt(),
            assignedLoads = assignedSubjects,
            pendingLoads = pendingSubjects
        )
    }

    override fun getSubjectsOverview(): List<SubjectOverviewResponse> {
        val subjects = subjectService.search(null, null, 0, 1000) // Get all subjects
        val sections = sectionService.search(null, null, null, 0, 1000) // Get all sections
        val schedules = scheduleService.getAllSchedules()

        return subjects.content.map { subject ->
            val subjectSchedules = schedules.filter { it.subject.id == subject.id }
            val subjectSections = subjectSchedules.map { it.section }.distinctBy { it.id }
            val teachers = subjectSchedules.map { it.teacher }.distinctBy { it.id }

            val primaryTeacher = teachers.firstOrNull() ?: subjectSchedules.firstOrNull()?.teacher
            val estimatedStudents = subjectSections.size * 25 // Rough estimate

            SubjectOverviewResponse(
                id = subject.id.toString(),
                subject = subject.name,
                grade = if (subjectSections.size == 1) subjectSections.first().gradeLevel else "Multiple",
                teacher = primaryTeacher?.let {
                    AdviserSummaryResponse(it.id.toString(), it.firstName, it.lastName)
                } ?: AdviserSummaryResponse("", "Unassigned", ""),
                sections = subjectSections.size,
                students = estimatedStudents
            )
        }
    }

    override fun getTeacherLoadsOverview(): List<TeacherLoadOverviewResponse> {
        val schedules = scheduleService.getAllSchedules()

        return schedules.map { schedule ->
            TeacherLoadOverviewResponse(
                id = schedule.id.toString(),
                teacher = AdviserSummaryResponse(
                    schedule.teacher.id.toString(),
                    schedule.teacher.firstName,
                    schedule.teacher.lastName
                ),
                subject = schedule.subject.name,
                section = schedule.section.name,
                schedule = "${schedule.startTime} - ${schedule.endTime}",
                status = "Assigned"
            )
        }
    }

    override fun getSectionsOverview(): List<SectionOverviewResponse> {
        val sections = sectionService.search(null, null, null, 0, 1000) // Get all sections

        return sections.content.map { section ->
            // Get actual student count for this section - using a placeholder for now
            val studentsInSection = 0 // TODO: Implement when student service has section-based queries

            SectionOverviewResponse(
                id = section.id.toString(),
                section = section.name,
                grade = section.gradeLevel,
                adviser = AdviserSummaryResponse(
                    section.adviserId?.toString() ?: "",
                    section.adviserName ?: "Unassigned",
                    "" // lastName not available in SectionResponse
                ),
                students = studentsInSection,
                status = "Active"
            )
        }
    }

    override fun getSubjectsByGrade(): List<SubjectsByGradeResponse> {
        val subjects = subjectService.search(null, null, 0, 1000) // Get all subjects
        val schedules = scheduleService.getAllSchedules()

        val gradeGroups = mutableMapOf<String, MutableSet<String>>()

        schedules.forEach { schedule ->
            val grade = schedule.section.gradeLevel
            gradeGroups.getOrPut(grade) { mutableSetOf() }.add(schedule.subject.name)
        }

        return gradeGroups.map { (grade, subjectSet) ->
            SubjectsByGradeResponse(grade, subjectSet.size)
        }
    }

    override fun getStudentsPerSection(): List<StudentsPerSectionResponse> {
        val sections = sectionService.search(null, null, null, 0, 5) // Get first 5 sections for chart

        val colors = listOf("#8884d8", "#82ca9d", "#ffc658", "#ff7300", "#00ff00")

        return sections.content.mapIndexed { index, section ->
            val studentCount = 0 // TODO: Implement when student service has section-based queries

            StudentsPerSectionResponse(
                name = section.name,
                value = studentCount,
                fill = colors.getOrElse(index) { "#8884d8" }
            )
        }
    }

    override fun getStudentDashboardData(studentId: UUID): StudentDashboardResponse {
        // Get student details
        val student = studentService.getStudentDetails(studentId)

        // Get active quarter
        val activeQuarter = settingsService.getActiveQuarter()?.quarter ?: Quarter.Q1

        // Get attendance summary
        val attendanceRecords = attendanceService.getStudentAttendance(
            studentId,
            student.sectionId!!,
            activeQuarter.toString()
        )
        val presentDays = attendanceRecords.count { it.status == AttendanceStatus.PRESENT }
        val totalDays = attendanceRecords.size
        val attendanceRate = if (totalDays > 0) (presentDays.toDouble() / totalDays) * 100 else 0.0

        val attendanceSummary = AttendanceSummary(
            currentQuarter = activeQuarter.toString(),
            presentDays = presentDays,
            totalDays = totalDays,
            attendanceRate = attendanceRate
        )

        // Get feedback status (pending replies)
        val feedback = feedbackService.getFeedbackForStudent(
            studentId,
            student.sectionId!!,
            activeQuarter.toString()
        )
        val pendingFeedbackReplies = if (feedback != null && feedback.studentResponse.isNullOrEmpty()) 1 else 0

        // Correction requests status (placeholder for now)
        val correctionRequestsStatus = CorrectionRequestsStatus(
            pending = 0,
            approved = 0,
            rejected = 0
        )

        // Student profile info
        val profile = StudentProfileInfo(
            firstName = student.firstName,
            lastName = student.lastName,
            gradeLevel = student.gradeLevel ?: "",
            sectionName = student.sectionName ?: "",
            adviserName = "Unassigned", // TODO: Get adviser name from section
            profileImage = null // TODO: Add profile image support
        )

        return StudentDashboardResponse(
            attendanceSummary = attendanceSummary,
            pendingFeedbackReplies = pendingFeedbackReplies,
            correctionRequestsStatus = correctionRequestsStatus,
            profile = profile
        )
    }
}
