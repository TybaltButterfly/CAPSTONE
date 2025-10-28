package com.kapston.CTU_DB_API.service.implementation

import com.kapston.CTU_DB_API.CustomException.SectionNotFoundException
import com.kapston.CTU_DB_API.CustomException.StudentAlreadyEnrolledException
import com.kapston.CTU_DB_API.CustomException.StudentNotFoundException
import com.kapston.CTU_DB_API.CustomException.UserAlreadyExistsException
import com.kapston.CTU_DB_API.domain.dto.request.CreateStudentRequest
import com.kapston.CTU_DB_API.domain.dto.request.EnrollmentRequest
import com.kapston.CTU_DB_API.domain.dto.request.MoveStudentRequest
import com.kapston.CTU_DB_API.domain.dto.request.UpdateStudentRequest
import com.kapston.CTU_DB_API.domain.dto.response.StudentResponse
import com.kapston.CTU_DB_API.domain.entity.ProfileEntity
import com.kapston.CTU_DB_API.domain.entity.SectionEntity
import com.kapston.CTU_DB_API.domain.entity.UserEntity
import com.kapston.CTU_DB_API.repository.SectionRepository
import com.kapston.CTU_DB_API.repository.UserRepository
import com.kapston.CTU_DB_API.service.abstraction.ClassEnrollmentService
import com.kapston.CTU_DB_API.service.abstraction.ProfileService
import com.kapston.CTU_DB_API.service.abstraction.StudentService
import com.kapston.CTU_DB_API.service.abstraction.UserService
import com.kapston.CTU_DB_API.utility.HashUtils.hashPassword
import org.slf4j.LoggerFactory
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class StudentServiceImplementation(
    private val userService: UserService,
    private val profileService: ProfileService,
    private val classEnrollmentService: ClassEnrollmentService,
    private val userRepository: UserRepository,
    private val sectionRepository: SectionRepository
) : StudentService {

    private val logger = LoggerFactory.getLogger(StudentServiceImplementation::class.java)

    @Transactional
    override fun createStudentWithEnrollment(request: CreateStudentRequest): StudentResponse {
        logger.info("Creating student with enrollment: ${request.email}")

        try {
            // Step 1: Create user account
            val registerRequest = com.kapston.CTU_DB_API.domain.dto.request.RegisterRequest(
                email = request.email,
                password = request.password.hashPassword(),
                role = request.role
            )

            val userId = UUID.fromString(userService.create(registerRequest).substringAfter("User created successfully with ID: "))
            logger.info("✅ User account created with ID: $userId")

            // Step 2: Create profile
            val profile = ProfileEntity(
                userEntity = UserEntity(id = userId),
                firstName = request.firstName,
                lastName = request.lastName,
                middleName = request.middleName ?: "",
                gender = com.kapston.CTU_DB_API.domain.Enums.Gender.valueOf(request.gender.uppercase()),
                birthDate = java.time.LocalDate.parse(request.birthDate),
                contactNumber = request.standardizedContactNumber,
                address = request.address,
                parentName = request.parentName,
                parentContact = request.standardizedParentContact,
                gradeLevel = null // Will be set from section
            )

            val savedProfileId = profileService.saveOrUpdate(profile)
            val savedProfile = profileService.getProfileEntityById(UUID.fromString(savedProfileId.substringAfter("Profile saved with ID: ")))!!
            logger.info("✅ Profile created with ID: ${savedProfile.id}")

            // Step 3: Validate section and enroll student
            val section = sectionRepository.findById(request.sectionId)
                .orElseThrow { SectionNotFoundException("Section not found with id: ${request.sectionId}") }

            // Check section capacity
            if (!validateSectionCapacity(request.sectionId)) {
                throw IllegalStateException("Section ${section.name} has reached maximum capacity")
            }

            val enrollmentRequest = EnrollmentRequest(
                studentId = userId,
                sectionId = request.sectionId,
                schoolYear = request.schoolYear,
                quarter = request.quarter
            )

            classEnrollmentService.assignStudentToSection(enrollmentRequest)
            logger.info("✅ Student enrolled in section: ${section.name}")

            // Step 4: Update profile with grade level from section
            val updatedProfile = ProfileEntity(
                id = savedProfile.id,
                userEntity = savedProfile.userEntity,
                firstName = savedProfile.firstName,
                lastName = savedProfile.lastName,
                middleName = savedProfile.middleName,
                gradeLevel = section.gradeLevel,
                gender = savedProfile.gender,
                birthDate = savedProfile.birthDate,
                contactNumber = savedProfile.contactNumber,
                address = savedProfile.address
            )
            profileService.saveOrUpdate(updatedProfile)

            // Step 5: Return response
            return StudentResponse(
                studentId = userId,
                userId = userId,
                profileId = savedProfile.id,
                email = request.email,
                firstName = request.firstName,
                lastName = request.lastName,
                middleName = request.middleName,
                gradeLevel = section.gradeLevel.toString(),
                sectionId = request.sectionId,
                sectionName = section.name,
                schoolYear = request.schoolYear,
                quarter = request.quarter,
                enrolledAt = java.time.LocalDateTime.now(),
                isActive = true,
                hasCompleteProfile = true
            )

        } catch (e: Exception) {
            logger.error("❌ Failed to create student with enrollment: ${e.message}", e)
            throw e // Transaction will rollback automatically
        }
    }

    @Transactional
    override fun updateStudentWithEnrollment(studentId: UUID, request: UpdateStudentRequest): StudentResponse {
        logger.info("Updating student with enrollment: $studentId")

        try {
            val user = userService.getUserWithEnrollments(studentId)
                ?: throw StudentNotFoundException("Student not found with id: $studentId")

            // --- Update profile if provided ---
            if (request.firstName != null || request.lastName != null || request.middleName != null ||
                request.gender != null || request.birthDate != null || request.contactNumber != null ||
                request.address != null || request.parentName != null || request.parentContact != null) {
                val profile = user.profile ?: throw IllegalStateException("Student profile not found")
                val updatedProfile = profile.apply {
                    if (request.firstName != null) firstName = request.firstName
                    if (request.lastName != null) lastName = request.lastName
                    if (request.middleName != null) middleName = request.middleName
                    if (request.gender != null) gender = com.kapston.CTU_DB_API.domain.Enums.Gender.valueOf(request.gender.uppercase())
                    if (request.birthDate != null) birthDate = java.time.LocalDate.parse(request.birthDate)
                    if (request.contactNumber != null) contactNumber = request.standardizedContactNumber
                    if (request.address != null) address = request.address
                    if (request.parentName != null) parentName = request.parentName
                    if (request.parentContact != null) parentContact = request.standardizedParentContact
                }
                profileService.saveOrUpdate(updatedProfile)
                logger.info("✅ Student profile updated")
            }

            // --- Update email if provided ---
            if (request.email != null && request.email != user.email) {
                userService.updateUser(studentId, request.email, null, null)
                logger.info("✅ Student email updated")
            }

            // --- Handle section change or first-time enrollment ---
            if (request.newSectionId != null) {
                val currentEnrollment = user.enrollments.firstOrNull()

                if (currentEnrollment != null && currentEnrollment.section.id != request.newSectionId) {
                    // Move existing enrollment
                    if (!validateSectionCapacity(request.newSectionId)) {
                        throw IllegalStateException("New section has reached maximum capacity")
                    }

                    val moveRequest = MoveStudentRequest(
                        studentId = studentId,
                        newSectionId = request.newSectionId,
                        schoolYear = request.schoolYear ?: currentEnrollment.schoolYear,
                        quarter = request.quarter ?: currentEnrollment.quarter
                    )
                    classEnrollmentService.moveStudentToSection(moveRequest)
                    logger.info("✅ Student moved to new section")

                } else if (currentEnrollment == null) {
                    // First-time assignment
                    val enrollmentRequest = EnrollmentRequest(
                        studentId = studentId,
                        sectionId = request.newSectionId,
                        schoolYear = request.schoolYear ?: "2025-2026",
                        quarter = request.quarter ?: com.kapston.CTU_DB_API.domain.Enums.Quarter.Q1
                    )
                    classEnrollmentService.assignStudentToSection(enrollmentRequest)
                    logger.info("✅ Student assigned to new section")
                }

                // --- Update profile grade level to match new section ---
                val updatedUser = userService.getUserWithEnrollments(studentId)
                    ?: throw StudentNotFoundException("Student not found after update")
                val enrollment = updatedUser.enrollments.firstOrNull()
                val profile = updatedUser.profile

                if (profile != null && enrollment != null) {
                    val updatedProfile = ProfileEntity(
                        id = profile.id,
                        userEntity = profile.userEntity,
                        firstName = profile.firstName,
                        lastName = profile.lastName,
                        middleName = profile.middleName,
                        gradeLevel = enrollment.section.gradeLevel, // latest grade
                        gender = profile.gender,
                        birthDate = profile.birthDate,
                        contactNumber = profile.contactNumber,
                        address = profile.address,
                        parentName = profile.parentName,
                        parentContact = profile.parentContact
                    )
                    profileService.saveOrUpdate(updatedProfile)
                    logger.info("✅ Profile grade level updated to match section")
                }
            }

            // --- Return updated student details ---
            return getStudentDetails(studentId)

        } catch (e: Exception) {
            logger.error("❌ Failed to update student with enrollment: ${e.message}", e)
            throw e
        }
    }

    override fun getStudentDetails(studentId: UUID): StudentResponse {
        val user = userService.getUserWithEnrollments(studentId)
            ?: throw StudentNotFoundException("Student not found with id: $studentId")

        val enrollment = user.enrollments.firstOrNull()
        val profile = user.profile

        return StudentResponse(
            studentId = studentId,
            userId = studentId,
            profileId = profile?.id,
            email = user.email,
            firstName = profile?.firstName ?: "",
            lastName = profile?.lastName ?: "",
            middleName = profile?.middleName,
            gradeLevel = profile?.gradeLevel?.toString(),
            sectionId = enrollment?.section?.id,
            sectionName = enrollment?.section?.name,
            schoolYear = enrollment?.schoolYear,
            quarter = enrollment?.quarter,
            enrolledAt = enrollment?.enrolledAt,
            isActive = user.status.toString() == "ACTIVE",
            hasCompleteProfile = profile?.firstName?.isNotBlank() == true && profile?.lastName?.isNotBlank() == true
        )
    }

    override fun getAllStudentsWithEnrollmentStatus(page: Int, size: Int): Pair<List<StudentResponse>, Long> {
        // Fetch all students with their enrollments
        val students = userRepository.findByRoleWithEnrollments(com.kapston.CTU_DB_API.domain.Enums.Role.STUDENT)

        // Apply manual pagination since repository returns List<UserEntity>
        val startIndex = page * size
        val endIndex = (startIndex + size).coerceAtMost(students.size)
        val pagedStudents = if (startIndex < students.size) students.subList(startIndex, endIndex) else emptyList()

        // Convert each user to StudentResponse, filtering out users with null IDs
        val studentResponses = pagedStudents.mapNotNull { user -> user.id?.let { getStudentDetails(it) } }

        return Pair(studentResponses, students.size.toLong())
    }

    override fun validateSectionCapacity(sectionId: UUID): Boolean {
        val section = sectionRepository.findById(sectionId)
            .orElseThrow { SectionNotFoundException("Section not found with id: $sectionId") }

        // For now, we'll assume unlimited capacity. In a real implementation,
        // you'd check against a capacity field in the SectionEntity
        // TODO: Add capacity field to SectionEntity and implement proper validation
        return true
    }

    override fun checkAdviserConflicts(userId: UUID): List<String> {
        val user = userService.getUserWithEnrollments(userId)
            ?: throw StudentNotFoundException("User not found with id: $userId")

        val profile = user.profile ?: return emptyList()

        // Check if this profile is assigned as adviser to any sections
        val adviserSections = sectionRepository.findByAdviserId(profile.id!!)

        return adviserSections.map { section ->
            "Section ${section.gradeLevel}-${section.name}"
        }.toList()
    }
}
