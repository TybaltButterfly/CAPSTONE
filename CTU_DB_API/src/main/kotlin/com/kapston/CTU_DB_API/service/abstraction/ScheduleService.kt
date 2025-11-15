package com.kapston.CTU_DB_API.service.abstraction

import com.kapston.CTU_DB_API.domain.dto.request.CreateScheduleByIdRequest
import com.kapston.CTU_DB_API.domain.dto.request.ScheduleRequest
import com.kapston.CTU_DB_API.domain.dto.request.UpdateScheduleByIdRequest
import com.kapston.CTU_DB_API.domain.dto.response.ScheduleResponse
import java.util.UUID

interface ScheduleService {
    fun save(scheduleRequest: ScheduleRequest): String
    fun saveByIds(scheduleRequest: CreateScheduleByIdRequest): String
    fun getAllSchedules(): List<ScheduleResponse>
    fun getScheduleById(id: UUID): ScheduleResponse?
    fun updateSchedule(id: UUID, scheduleRequest: ScheduleRequest): ScheduleResponse
    fun updateScheduleByIds(id: UUID, scheduleRequest: UpdateScheduleByIdRequest): ScheduleResponse
    fun deleteSchedule(id: UUID): String
    fun getTeacherSchedules(teacherId: UUID): List<ScheduleResponse>
    fun getTeacherSchedulesByQuarter(teacherId: UUID, quarter: String?): List<ScheduleResponse>
}
