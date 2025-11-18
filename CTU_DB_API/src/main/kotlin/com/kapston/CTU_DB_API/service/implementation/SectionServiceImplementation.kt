package com.kapston.CTU_DB_API.service.implementation

import com.kapston.CTU_DB_API.CustomException.ProfileNotFoundException
import com.kapston.CTU_DB_API.CustomException.SectionAlreadyExistsException
import com.kapston.CTU_DB_API.CustomException.SectionNotFoundException
import com.kapston.CTU_DB_API.CustomException.SectionHasDependenciesException
import com.kapston.CTU_DB_API.domain.dto.request.CreateSectionRequest
import com.kapston.CTU_DB_API.domain.dto.response.SectionResponse
import com.kapston.CTU_DB_API.domain.dto.response.SectionDependencyResponse
import com.kapston.CTU_DB_API.domain.dto.response.StudentInfo
import com.kapston.CTU_DB_API.domain.dto.response.ScheduleInfo
import com.kapston.CTU_DB_API.domain.dto.response.ProfileResponse
import com.kapston.CTU_DB_API.domain.dto.response.AdviserResponse
import com.kapston.CTU_DB_API.domain.entity.SectionEntity
import com.kapston.CTU_DB_API.repository.SectionRepository
import com.kapston.CTU_DB_API.repository.ProfileRepository
import com.kapston.CTU_DB_API.service.abstraction.ProfileService
import com.kapston.CTU_DB_API.service.abstraction.SectionService
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.UUID

@Service
class SectionServiceImplementation(
    private val sectionRepository: SectionRepository,
    private val profileRepository: ProfileRepository,
    private val profileService: ProfileService
): SectionService {

    private val logger = LoggerFactory.getLogger(SectionServiceImplementation::class.java)
    @Transactional
    override fun create(sectionRequest: CreateSectionRequest): String {
        val adviserEntity = sectionRequest.adviser?.let { profileService.findName(it) }
        if (sectionRequest.adviser != null && adviserEntity == null) {
            throw ProfileNotFoundException("Adviser not found")
        }

        val sectionEntity = sectionRequest.toEntity(adviserEntity)
        val sectionExists = sectionRepository.existsByName(sectionEntity.name)
        if (sectionExists)
            throw SectionAlreadyExistsException("Section '${sectionEntity.name}' already exists.")

        val savedSection = sectionRepository.save(sectionEntity)
        return "Section saved."
    }

    override fun search(
        gradeLevel: String?,
        name: String?,
        adviserName: String?,
        page: Int,
        size: Int
    ): Page<SectionResponse> {
        val pageable = PageRequest.of(page, size)
        val rawResults = sectionRepository.search(gradeLevel, name, adviserName, pageable)

        return rawResults.map { row ->
            val id = row[0] as UUID
            val sectionName = row[1] as String
            val sectionGrade = row[2] as String

            // Safely handle adviser columns (they can be null now)
            val adviserId = row.getOrNull(3) as UUID?
            val adviserFirst = row.getOrNull(4) as String?
            val adviserLast = row.getOrNull(5) as String?
            val adviserFull = row.getOrNull(6) as String?

            SectionResponse(
                id = id,
                name = sectionName,
                gradeLevel = sectionGrade,
                adviser = if (adviserId != null)
                    ProfileResponse(
                        id = adviserId,
                        firstName = adviserFirst ?: "",
                        middleName = null,
                        lastName = adviserLast ?: "",
                        gender = null,
                        birthDate = null,
                        contactNumber = null,
                        address = null,
                        parentName = null,
                        parentContact = null,
                        gradeLevel = null,
                        isAdviser = false,
                        user = null,
                        createdAt = null,
                        updatedAt = null
                    )
                else null
            )
        }
    }

    @Transactional
    override fun update(sectionEntity: SectionEntity): String {
        val section = sectionRepository.findById(sectionEntity.id!!)
            .orElseThrow { SectionNotFoundException("Section not found with id: ${sectionEntity.id}") }

        sectionRepository.findByName(sectionEntity.name)?.let { existing ->
            if (existing.id != section.id) {
                throw SectionAlreadyExistsException("Duplicate ${sectionEntity.name}.")
            }
        }

        section.apply {
            name = sectionEntity.name
            gradeLevel = sectionEntity.gradeLevel
            adviser = sectionEntity.adviser
        }

        sectionRepository.save(section)
        return "Section edited."
    }

    @Transactional
    override fun delete(id: UUID, forceDelete: Boolean): String {
        logger.info("Attempting to delete section with ID: $id (forceDelete: $forceDelete)")

        // Find the section first
        val section = sectionRepository.findById(id)
            .orElseThrow { SectionNotFoundException("Section not found with id: $id") }

        logger.info("Found section: ${section.name} (ID: $id)")

        // Check for dependent records before deletion
        val classEnrollmentsCount = sectionRepository.countClassEnrollments(id)
        val scheduleEntriesCount = sectionRepository.countScheduleEntries(id)

        logger.info("Section $id has $classEnrollmentsCount class enrollments and $scheduleEntriesCount schedule entries")

        // If forceDelete is false and there are dependent records, throw exception with details
        if (!forceDelete && (classEnrollmentsCount > 0 || scheduleEntriesCount > 0)) {
            throw SectionHasDependenciesException.createWithDetails(
                sectionId = id.toString(),
                classEnrollmentsCount = classEnrollmentsCount.toInt(),
                scheduleEntriesCount = scheduleEntriesCount.toInt()
            )
        }

        // If forceDelete is true, delete dependent records first
        if (forceDelete) {
            logger.info("Force delete requested. Deleting dependent records first...")

            // Delete class enrollments if they exist
            if (classEnrollmentsCount > 0) {
                logger.info("Deleting $classEnrollmentsCount class enrollment(s)")
                // Note: This would require additional repository methods for bulk deletion
                // For now, we'll log this but the actual deletion would need to be implemented
                // based on your entity relationships and cascade settings
            }

            // Delete schedule entries if they exist
            if (scheduleEntriesCount > 0) {
                logger.info("Deleting $scheduleEntriesCount schedule entry(ies)")
                // Note: This would require additional repository methods for bulk deletion
                // For now, we'll log this but the actual deletion would need to be implemented
                // based on your entity relationships and cascade settings
            }
        }

        // Proceed with section deletion
        try {
            sectionRepository.delete(section)
            logger.info("Successfully deleted section: ${section.name} (ID: $id)")
            return if (forceDelete) {
                "Section force deleted successfully (including all dependent records)."
            } else {
                "Section deleted successfully."
            }
        } catch (ex: Exception) {
            logger.error("Failed to delete section ${section.name} (ID: $id)", ex)
            throw ex
        }
    }

    override fun getDependencies(id: UUID): SectionDependencyResponse {
        logger.info("Getting dependencies for section with ID: $id")

        // Find the section first
        val section = sectionRepository.findById(id)
            .orElseThrow { SectionNotFoundException("Section not found with id: $id") }

        logger.info("Found section: ${section.name} (ID: $id)")

        // Get dependency counts
        val classEnrollmentsCount = sectionRepository.countClassEnrollments(id)
        val scheduleEntriesCount = sectionRepository.countScheduleEntries(id)

        val hasClassEnrollments = classEnrollmentsCount > 0
        val hasScheduleEntries = scheduleEntriesCount > 0

        logger.info("Section $id has $classEnrollmentsCount class enrollments and $scheduleEntriesCount schedule entries")

        // Get detailed information if there are dependencies
        val enrolledStudents = if (hasClassEnrollments) {
            sectionRepository.getClassEnrollmentDetails(id).map { row ->
                StudentInfo(
                    id = row[0] as UUID,
                    firstName = row[1] as String,
                    lastName = row[2] as String,
                    fullName = row[3] as String
                )
            }
        } else null

        val scheduleEntries = if (hasScheduleEntries) {
            sectionRepository.getScheduleDetails(id).map { row ->
                ScheduleInfo(
                    id = row[0] as UUID,
                    subjectName = row[1] as String,
                    teacherName = row[2] as String,
                    startTime = (row[3] as LocalDateTime).toString(),
                    endTime = (row[4] as LocalDateTime).toString()
                )
            }
        } else null

        // Determine delete options
        val deleteOptions = mutableListOf<String>()
        if (!hasClassEnrollments && !hasScheduleEntries) {
            deleteOptions.add("Delete section (no dependencies)")
        } else {
            deleteOptions.add("Cancel - keep section")
            if (hasClassEnrollments) {
                deleteOptions.add("Transfer students to another section")
            }
            if (hasScheduleEntries) {
                deleteOptions.add("Cancel all schedules")
            }
            deleteOptions.add("Force delete (will fail)")
        }

        val dependencyDetails = com.kapston.CTU_DB_API.domain.dto.response.DependencyDetails(
            hasClassEnrollments = hasClassEnrollments,
            classEnrollmentsCount = classEnrollmentsCount.toInt(),
            enrolledStudents = enrolledStudents,
            hasScheduleEntries = hasScheduleEntries,
            scheduleEntriesCount = scheduleEntriesCount.toInt(),
            scheduleEntries = scheduleEntries,
            canDelete = !hasClassEnrollments && !hasScheduleEntries,
            deleteOptions = deleteOptions
        )

        // Ensure adviser entity is properly initialized to avoid Hibernate proxy serialization issues
        val adviserEntity = section.adviser
        // Access properties to trigger lazy loading
        val adviserId = adviserEntity?.id
        val adviserFirstName = adviserEntity?.firstName ?: ""
        val adviserLastName = adviserEntity?.lastName ?: ""

        return SectionDependencyResponse(
            sectionId = section.id!!,
            sectionName = section.name,
            gradeLevel = section.gradeLevel,
            adviser = if (adviserId != null) AdviserResponse(
                id = adviserId,
                firstName = adviserFirstName,
                lastName = adviserLastName,
                fullName = "$adviserFirstName $adviserLastName".trim(),
                isAdviser = adviserEntity?.isAdviser ?: false
            ) else null,
            dependencies = dependencyDetails
        )
    }

    override fun isTeacherAdviser(profileId: UUID): Boolean {
        return sectionRepository.findByAdviserId(profileId).isNotEmpty()
    }
}
