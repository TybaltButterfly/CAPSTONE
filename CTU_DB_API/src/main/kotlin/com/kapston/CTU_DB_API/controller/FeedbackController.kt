package com.kapston.CTU_DB_API.controller

import com.kapston.CTU_DB_API.domain.dto.response.FeedbackResponse
import com.kapston.CTU_DB_API.service.abstraction.FeedbackService
import com.kapston.CTU_DB_API.utility.JwtUtils
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.util.*

@RestController
@RequestMapping("/api/feedback")
@PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
class FeedbackController(
    private val feedbackService: FeedbackService,
    private val jwtUtils: JwtUtils
) {

    @PostMapping
    fun recordFeedback(
        @RequestParam studentId: String,
        @RequestParam sectionId: String,
        @RequestParam quarter: String,
        @RequestParam feedback: String,
        @CookieValue("jwt") jwt: String
    ): ResponseEntity<FeedbackResponse> {
        // Verify teacher has access to this section
        val teacherId = jwtUtils.getUserIdFromToken(jwt)

        val response = feedbackService.recordFeedback(
            UUID.fromString(studentId),
            UUID.fromString(sectionId),
            quarter,
            feedback
        )
        return ResponseEntity.ok(response)
    }

    @GetMapping("/student/{studentId}/section/{sectionId}")
    fun getFeedbackForStudent(
        @PathVariable studentId: String,
        @PathVariable sectionId: String,
        @RequestParam quarter: String,
        @CookieValue("jwt") jwt: String
    ): ResponseEntity<FeedbackResponse?> {
        // Verify teacher has access to this section
        val teacherId = jwtUtils.getUserIdFromToken(jwt)

        val feedback = feedbackService.getFeedbackForStudent(
            UUID.fromString(studentId),
            UUID.fromString(sectionId),
            quarter
        )
        return ResponseEntity.ok(feedback)
    }

    @GetMapping("/section/{sectionId}")
    fun getFeedbackForSection(
        @PathVariable sectionId: String,
        @RequestParam quarter: String,
        @CookieValue("jwt") jwt: String
    ): ResponseEntity<List<FeedbackResponse>> {
        // Verify teacher has access to this section
        val teacherId = jwtUtils.getUserIdFromToken(jwt)

        val feedback = feedbackService.getFeedbackForSection(
            UUID.fromString(sectionId),
            quarter
        )
        return ResponseEntity.ok(feedback)
    }

    @PutMapping("/{feedbackId}")
    fun updateFeedback(
        @PathVariable feedbackId: String,
        @RequestParam feedback: String,
        @CookieValue("jwt") jwt: String
    ): ResponseEntity<FeedbackResponse> {
        // Verify teacher has access to this feedback record
        val teacherId = jwtUtils.getUserIdFromToken(jwt)

        val response = feedbackService.updateFeedback(
            UUID.fromString(feedbackId),
            feedback
        )
        return ResponseEntity.ok(response)
    }

    @DeleteMapping("/{feedbackId}")
    fun deleteFeedback(
        @PathVariable feedbackId: String,
        @CookieValue("jwt") jwt: String
    ): ResponseEntity<Void> {
        // Verify teacher has access to this feedback record
        val teacherId = jwtUtils.getUserIdFromToken(jwt)

        feedbackService.deleteFeedback(UUID.fromString(feedbackId))
        return ResponseEntity.noContent().build()
    }
}
