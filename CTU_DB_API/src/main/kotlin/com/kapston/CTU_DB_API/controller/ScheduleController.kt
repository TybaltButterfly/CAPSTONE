package com.kapston.CTU_DB_API.controller

import com.kapston.CTU_DB_API.domain.dto.request.CreateScheduleByIdRequest
import com.kapston.CTU_DB_API.domain.dto.request.ScheduleRequest
import com.kapston.CTU_DB_API.domain.dto.request.UpdateScheduleByIdRequest
import com.kapston.CTU_DB_API.domain.dto.response.ScheduleResponse
import com.kapston.CTU_DB_API.service.abstraction.ScheduleService
import com.kapston.CTU_DB_API.utility.JwtUtils
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/schedules")
class ScheduleController(
    private val scheduleService: ScheduleService,
    private val jwtUtils: JwtUtils
) {
    @PostMapping
    fun save(
        @CookieValue("jwt") jwt: String,
        @Valid @RequestBody(required = true) scheduleRequest: ScheduleRequest
    ): ResponseEntity<String> {
        jwtUtils.validateAccessToken(jwt)
        val scheduleResponse = scheduleService.save(scheduleRequest)

        return ResponseEntity.status(HttpStatus.OK).body(scheduleResponse)
    }

    @PostMapping("/create-by-ids")
    fun saveByIds(
        @CookieValue("jwt") jwt: String,
        @Valid @RequestBody(required = true) scheduleRequest: CreateScheduleByIdRequest
    ): ResponseEntity<String> {
        jwtUtils.validateAccessToken(jwt)
        val scheduleResponse = scheduleService.saveByIds(scheduleRequest)

        return ResponseEntity.status(HttpStatus.OK).body(scheduleResponse)
    }

    @GetMapping
    fun getAllSchedules(
        @CookieValue("jwt") jwt: String
    ): ResponseEntity<List<ScheduleResponse>> {
        jwtUtils.validateAccessToken(jwt)
        val schedules = scheduleService.getAllSchedules()

        return ResponseEntity.ok(schedules)
    }

    @GetMapping("/{id}")
    fun getScheduleById(
        @CookieValue("jwt") jwt: String,
        @PathVariable id: UUID
    ): ResponseEntity<ScheduleResponse> {
        jwtUtils.validateAccessToken(jwt)
        val schedule = scheduleService.getScheduleById(id)

        return if (schedule != null) {
            ResponseEntity.ok(schedule)
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @PutMapping("/{id}")
    fun updateSchedule(
        @CookieValue("jwt") jwt: String,
        @PathVariable id: UUID,
        @Valid @RequestBody(required = true) scheduleRequest: ScheduleRequest
    ): ResponseEntity<ScheduleResponse> {
        jwtUtils.validateAccessToken(jwt)
        val updatedSchedule = scheduleService.updateSchedule(id, scheduleRequest)

        return ResponseEntity.ok(updatedSchedule)
    }

    @PutMapping("/{id}/update-by-ids")
    fun updateScheduleByIds(
        @CookieValue("jwt") jwt: String,
        @PathVariable id: UUID,
        @Valid @RequestBody(required = true) scheduleRequest: UpdateScheduleByIdRequest
    ): ResponseEntity<ScheduleResponse> {
        jwtUtils.validateAccessToken(jwt)
        val updatedSchedule = scheduleService.updateScheduleByIds(id, scheduleRequest)

        return ResponseEntity.ok(updatedSchedule)
    }

    @DeleteMapping("/{id}")
    fun deleteSchedule(
        @CookieValue("jwt") jwt: String,
        @PathVariable id: UUID
    ): ResponseEntity<String> {
        jwtUtils.validateAccessToken(jwt)
        val result = scheduleService.deleteSchedule(id)

        return ResponseEntity.ok(result)
    }

    @GetMapping("/teacher/{teacherId}/quarter")
    fun getTeacherSchedulesByQuarter(
        @CookieValue("jwt") jwt: String,
        @PathVariable teacherId: UUID,
        @RequestParam(required = false) quarter: String?
    ): ResponseEntity<List<ScheduleResponse>> {
        jwtUtils.validateAccessToken(jwt)
        val schedules = scheduleService.getTeacherSchedulesByQuarter(teacherId, quarter)

        return ResponseEntity.ok(schedules)
    }
}
