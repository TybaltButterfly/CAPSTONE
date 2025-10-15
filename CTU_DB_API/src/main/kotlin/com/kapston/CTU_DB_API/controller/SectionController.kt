package com.kapston.CTU_DB_API.controller

import com.kapston.CTU_DB_API.domain.dto.request.CreateSectionRequest
import com.kapston.CTU_DB_API.domain.dto.request.UpdateSectionRequest
import com.kapston.CTU_DB_API.domain.dto.response.SectionResponse
import com.kapston.CTU_DB_API.domain.dto.response.SectionDependencyResponse
import com.kapston.CTU_DB_API.domain.entity.SectionEntity
import com.kapston.CTU_DB_API.service.abstraction.ProfileService
import com.kapston.CTU_DB_API.service.abstraction.SectionService
import com.kapston.CTU_DB_API.service.abstraction.UserService
import jakarta.validation.Valid
import org.hibernate.sql.Update
import org.springframework.data.domain.Page
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.CookieValue
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/sections")
class SectionController(
    private val sectionService: SectionService,
    private val userService: UserService,
    private val profileService: ProfileService
) {

    @PostMapping
    fun create(
        @CookieValue("jwt") jwt: String,
        @Valid @RequestBody sectionRequest: CreateSectionRequest
    ): ResponseEntity<String> {
        val user = profileService.findName(sectionRequest.adviser)
        val response = user?.let { sectionService.create(sectionRequest.toEntity(it)) }

        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @GetMapping
    fun search(
        @RequestParam(required = false) name: String?,
        @RequestParam(required = false) gradeLevel: String?,
        @RequestParam(required = false) adviserName: String?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
    ): Page<SectionResponse> {
        return sectionService.search(
            gradeLevel,
            name,
            adviserName,
            page,
            size
        )
    }

    @PostMapping("/{id}")
    fun update(
        @PathVariable id: UUID,
        @Valid @RequestBody sectionRequest: UpdateSectionRequest
    ): ResponseEntity<String> {
        val user = profileService.findName(sectionRequest.adviser)
        val response = user?.let { sectionService.update(sectionRequest.toEntity(it)) }

        return ResponseEntity.status(
            HttpStatus.OK
        ).body(response)
    }

    @DeleteMapping("/{id}")
    fun delete(
        @PathVariable id: UUID,
        @RequestParam(defaultValue = "false") forceDelete: Boolean
    ): ResponseEntity<String> {
        val response = sectionService.delete(id, forceDelete)
        return ResponseEntity.status(HttpStatus.OK).body(response)
    }

    @GetMapping("/{id}/dependencies")
    fun getDependencies(@PathVariable id: UUID): ResponseEntity<SectionDependencyResponse> {
        val dependencies = sectionService.getDependencies(id)
        return ResponseEntity.status(HttpStatus.OK).body(dependencies)
    }
}
