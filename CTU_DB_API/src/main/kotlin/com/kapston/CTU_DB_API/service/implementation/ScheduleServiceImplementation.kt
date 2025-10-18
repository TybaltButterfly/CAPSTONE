package com.kapston.CTU_DB_API.service.implementation

import com.kapston.CTU_DB_API.CustomException.ScheduleConflictError
import com.kapston.CTU_DB_API.CustomException.ScheduleNotFoundError
import com.kapston.CTU_DB_API.CustomException.ScheduleSaveError
import com.kapston.CTU_DB_API.domain.dto.request.CreateScheduleByIdRequest
import com.kapston.CTU_DB_API.domain.dto.request.ScheduleRequest
import com.kapston.CTU_DB_API.domain.dto.request.UpdateScheduleByIdRequest
import com.kapston.CTU_DB_API.domain.dto.response.ScheduleResponse
import com.kapston.CTU_DB_API.domain.entity.ProfileEntity
import com.kapston.CTU_DB_API.domain.entity.ScheduleEntity
import com.kapston.CTU_DB_API.domain.entity.SectionEntity
import com.kapston.CTU_DB_API.domain.entity.SubjectEntity
import com.kapston.CTU_DB_API.repository.ProfileRepository
import com.kapston.CTU_DB_API.repository.ScheduleRepository
import com.kapston.CTU_DB_API.repository.SectionRepository
import com.kapston.CTU_DB_API.repository.SubjectRepository
import com.kapston.CTU_DB_API.service.abstraction.ScheduleService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.UUID

@Service
class ScheduleServiceImplementation(
    private val scheduleRepository: ScheduleRepository,
    private val profileRepository: ProfileRepository,
    private val subjectRepository: SubjectRepository,
    private val sectionRepository: SectionRepository
): ScheduleService {

    @Transactional
    override fun save(scheduleRequest: ScheduleRequest): String {
        try {
            val teacherId = scheduleRequest.teacher.id
                ?: throw ScheduleSaveError("Teacher ID is required to create a schedule.")

            val conflictExists = scheduleRepository.hasScheduleExists(
                teacherId,
                scheduleRequest.subject.name,
                scheduleRequest.section.name,
                scheduleRequest.startTime,
                scheduleRequest.endTime
            )

            if (conflictExists) {
                throw ScheduleConflictError("The schedule cannot be created because it conflicts with an existing entry.")
            }

            scheduleRepository.save(scheduleRequest.toEntity())
            return "Schedule added successfully."
        } catch (e: Exception) {
            when (e) {
                is ScheduleSaveError, is ScheduleConflictError -> throw e
                else -> throw ScheduleSaveError("Failed to save schedule: ${e.message}")
            }
        }
    }

    @Transactional
    override fun saveByIds(scheduleRequest: CreateScheduleByIdRequest): String {
        try {
            // Fetch the entities by their IDs
            val teacher = profileRepository.findById(scheduleRequest.teacherId)
                .orElseThrow { ScheduleSaveError("Teacher with ID ${scheduleRequest.teacherId} not found.") }

            val subject = subjectRepository.findById(scheduleRequest.subjectId)
                .orElseThrow { ScheduleSaveError("Subject with ID ${scheduleRequest.subjectId} not found.") }

            val section = sectionRepository.findById(scheduleRequest.sectionId)
                .orElseThrow { ScheduleSaveError("Section with ID ${scheduleRequest.sectionId} not found.") }

            // Check for conflicts
            val conflictExists = scheduleRepository.hasScheduleExists(
                scheduleRequest.teacherId,
                subject.name,
                section.name,
                scheduleRequest.startTime,
                scheduleRequest.endTime
            )

            if (conflictExists) {
                throw ScheduleConflictError("The schedule cannot be created because it conflicts with an existing entry.")
            }

            // Create the schedule entity
            val scheduleEntity = ScheduleEntity(
                teacher = teacher,
                subject = subject,
                section = section,
                days = scheduleRequest.days,
                startTime = scheduleRequest.startTime,
                endTime = scheduleRequest.endTime
            )

            scheduleRepository.save(scheduleEntity)
            return "Schedule added successfully."
        } catch (e: Exception) {
            when (e) {
                is ScheduleSaveError, is ScheduleConflictError -> throw e
                else -> throw ScheduleSaveError("Failed to save schedule: ${e.message}")
            }
        }
    }

    @Transactional(readOnly = true)
    override fun getAllSchedules(): List<ScheduleResponse> {
        return scheduleRepository.findAllWithDetails()
            .map { ScheduleResponse.fromEntity(it) }
    }

    @Transactional(readOnly = true)
    override fun getScheduleById(id: UUID): ScheduleResponse? {
        return scheduleRepository.findByIdWithDetails(id)
            ?.let { ScheduleResponse.fromEntity(it) }
    }

    @Transactional
    override fun updateSchedule(id: UUID, scheduleRequest: ScheduleRequest): ScheduleResponse {
        try {
            val existingSchedule = scheduleRepository.findById(id)
                .orElseThrow { ScheduleNotFoundError("Schedule with ID $id not found.") }

            val teacherId = scheduleRequest.teacher.id
                ?: throw ScheduleSaveError("Teacher ID is required to update a schedule.")

            // Check for conflicts, excluding the current schedule
            val conflictExists = scheduleRepository.hasScheduleExists(
                teacherId,
                scheduleRequest.subject.name,
                scheduleRequest.section.name,
                scheduleRequest.startTime,
                scheduleRequest.endTime
            )

            if (conflictExists) {
                // Additional check to ensure it's not the same schedule
                val currentSchedule = scheduleRepository.findByIdWithDetails(id)
                    ?: throw ScheduleNotFoundError("Schedule with ID $id not found.")
                if (currentSchedule.teacher.id != teacherId ||
                    currentSchedule.subject.name != scheduleRequest.subject.name ||
                    currentSchedule.section.name != scheduleRequest.section.name ||
                    currentSchedule.startTime != scheduleRequest.startTime ||
                    currentSchedule.endTime != scheduleRequest.endTime) {
                    throw ScheduleConflictError("The schedule cannot be updated because it conflicts with an existing entry.")
                }
            }

            // Create a new ScheduleEntity with updated values instead of modifying the existing one
            val updatedScheduleEntity = scheduleRequest.toEntity(
                id = existingSchedule.id,
                createdAt = existingSchedule.createdAt
            )

            val savedEntity = scheduleRepository.save(updatedScheduleEntity)
            return ScheduleResponse.fromEntity(savedEntity)
        } catch (e: Exception) {
            when (e) {
                is ScheduleNotFoundError, is ScheduleSaveError, is ScheduleConflictError -> throw e
                is IllegalArgumentException -> throw ScheduleSaveError("Failed to update schedule: ${e.message}")
                else -> throw ScheduleSaveError("Failed to update schedule: ${e.message}")
            }
        }
    }

    @Transactional
    override fun updateScheduleByIds(id: UUID, scheduleRequest: UpdateScheduleByIdRequest): ScheduleResponse {
        try {
            val existingSchedule = scheduleRepository.findById(id)
                .orElseThrow { ScheduleNotFoundError("Schedule with ID $id not found.") }

            // Fetch the entities by their IDs
            val teacher = profileRepository.findById(scheduleRequest.teacherId)
                .orElseThrow { ScheduleSaveError("Teacher with ID ${scheduleRequest.teacherId} not found.") }

            val subject = subjectRepository.findById(scheduleRequest.subjectId)
                .orElseThrow { ScheduleSaveError("Subject with ID ${scheduleRequest.subjectId} not found.") }

            val section = sectionRepository.findById(scheduleRequest.sectionId)
                .orElseThrow { ScheduleSaveError("Section with ID ${scheduleRequest.sectionId} not found.") }

            // Check for conflicts, excluding the current schedule
            val conflictExists = scheduleRepository.hasScheduleExists(
                scheduleRequest.teacherId,
                subject.name,
                section.name,
                scheduleRequest.startTime,
                scheduleRequest.endTime
            )

            if (conflictExists) {
                // Additional check to ensure it's not the same schedule
                val currentSchedule = scheduleRepository.findByIdWithDetails(id)
                    ?: throw ScheduleNotFoundError("Schedule with ID $id not found.")
                if (currentSchedule.teacher.id != scheduleRequest.teacherId ||
                    currentSchedule.subject.name != subject.name ||
                    currentSchedule.section.name != section.name ||
                    currentSchedule.startTime != scheduleRequest.startTime ||
                    currentSchedule.endTime != scheduleRequest.endTime) {
                    throw ScheduleConflictError("The schedule cannot be updated because it conflicts with an existing entry.")
                }
            }

            // Create a new ScheduleEntity with updated values, preserving createdAt
            val updatedScheduleEntity = ScheduleEntity(
                id = existingSchedule.id,
                teacher = teacher,
                subject = subject,
                section = section,
                days = scheduleRequest.days,
                startTime = scheduleRequest.startTime,
                endTime = scheduleRequest.endTime,
                createdAt = existingSchedule.createdAt,
                updatedAt = LocalDateTime.now()
            )

            val savedEntity = scheduleRepository.save(updatedScheduleEntity)
            return ScheduleResponse.fromEntity(savedEntity)
        } catch (e: Exception) {
            when (e) {
                is ScheduleNotFoundError, is ScheduleSaveError, is ScheduleConflictError -> throw e
                is IllegalArgumentException -> throw ScheduleSaveError("Failed to update schedule: ${e.message}")
                else -> throw ScheduleSaveError("Failed to update schedule: ${e.message}")
            }
        }
    }

    @Transactional
    override fun deleteSchedule(id: UUID): String {
        try {
            val existingSchedule = scheduleRepository.findById(id)
                .orElseThrow { ScheduleNotFoundError("Schedule with ID $id not found.") }

            scheduleRepository.delete(existingSchedule)
            return "Schedule deleted successfully."
        } catch (e: Exception) {
            when (e) {
                is ScheduleNotFoundError -> throw e
                else -> throw ScheduleSaveError("Failed to delete schedule: ${e.message}")
            }
        }
    }
}
