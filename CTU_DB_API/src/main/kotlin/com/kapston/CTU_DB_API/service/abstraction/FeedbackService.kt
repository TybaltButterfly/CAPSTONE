package com.kapston.CTU_DB_API.service.abstraction

import com.kapston.CTU_DB_API.domain.dto.response.FeedbackResponse
import java.util.*

interface FeedbackService {

    fun recordFeedback(
        studentId: UUID,
        sectionId: UUID,
        quarter: String,
        feedback: String
    ): FeedbackResponse

    fun getFeedbackForStudent(
        studentId: UUID,
        sectionId: UUID,
        quarter: String
    ): FeedbackResponse?

    fun getFeedbackForSection(
        sectionId: UUID,
        quarter: String
    ): List<FeedbackResponse>

    fun updateFeedback(
        feedbackId: UUID,
        feedback: String
    ): FeedbackResponse

    fun deleteFeedback(feedbackId: UUID)
}
