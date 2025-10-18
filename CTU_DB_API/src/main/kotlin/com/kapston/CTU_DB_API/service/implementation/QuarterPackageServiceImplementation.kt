package com.kapston.CTU_DB_API.service.implementation

import com.kapston.CTU_DB_API.domain.Enums.PackageStatus
import com.kapston.CTU_DB_API.domain.Enums.Quarter
import com.kapston.CTU_DB_API.domain.dto.response.QuarterPackageResponse
import com.kapston.CTU_DB_API.domain.entity.QuarterPackageEntity
import com.kapston.CTU_DB_API.repository.QuarterPackageRepository
import com.kapston.CTU_DB_API.repository.SectionRepository
import com.kapston.CTU_DB_API.service.abstraction.QuarterPackageService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.*

@Service
class QuarterPackageServiceImplementation(
    private val quarterPackageRepository: QuarterPackageRepository,
    private val sectionRepository: SectionRepository
) : QuarterPackageService {

    override fun getAllQuarterPackages(): List<QuarterPackageResponse> {
        return quarterPackageRepository.findAll().map { it.toResponse() }
    }

    override fun getQuarterPackageById(id: UUID): QuarterPackageResponse? {
        return quarterPackageRepository.findById(id).orElse(null)?.toResponse()
    }

    override fun getQuarterPackagesBySectionId(sectionId: UUID): List<QuarterPackageResponse> {
        return quarterPackageRepository.findBySectionId(sectionId).map { it.toResponse() }
    }

    override fun getQuarterPackagesByAdviserId(adviserId: UUID): List<QuarterPackageResponse> {
        return quarterPackageRepository.findByAdviserId(adviserId).map { it.toResponse() }
    }

    override fun getQuarterPackagesByStatus(status: String): List<QuarterPackageResponse> {
        return quarterPackageRepository.findByStatus(status).map { it.toResponse() }
    }

    @Transactional
    override fun createQuarterPackage(sectionId: UUID, quarter: String): QuarterPackageResponse {
        val section = sectionRepository.findById(sectionId)
            .orElseThrow { IllegalArgumentException("Section not found") }

        // Check if package already exists for this section and quarter
        val existingPackage = quarterPackageRepository.findBySectionIdAndQuarter(sectionId, quarter)
        if (existingPackage != null) {
            throw IllegalArgumentException("Quarter package already exists for this section and quarter")
        }

        val quarterEnum = Quarter.valueOf(quarter.uppercase())

        val quarterPackage = QuarterPackageEntity(
            section = section,
            quarter = quarterEnum,
            adviser = section.adviser
        )

        return quarterPackageRepository.save(quarterPackage).toResponse()
    }

    @Transactional
    override fun submitQuarterPackage(id: UUID): QuarterPackageResponse {
        val quarterPackage = quarterPackageRepository.findById(id)
            .orElseThrow { IllegalArgumentException("Quarter package not found") }

        if (quarterPackage.status != PackageStatus.PENDING) {
            throw IllegalStateException("Quarter package can only be submitted when in PENDING status")
        }

        quarterPackage.status = PackageStatus.SUBMITTED
        quarterPackage.submittedAt = LocalDateTime.now()

        return quarterPackageRepository.save(quarterPackage).toResponse()
    }

    @Transactional
    override fun updateQuarterPackageStatus(id: UUID, status: String): QuarterPackageResponse {
        val quarterPackage = quarterPackageRepository.findById(id)
            .orElseThrow { IllegalArgumentException("Quarter package not found") }

        val statusEnum = PackageStatus.valueOf(status.uppercase())
        quarterPackage.status = statusEnum

        if (statusEnum == PackageStatus.SUBMITTED && quarterPackage.submittedAt == null) {
            quarterPackage.submittedAt = LocalDateTime.now()
        }

        return quarterPackageRepository.save(quarterPackage).toResponse()
    }

    @Transactional
    override fun deleteQuarterPackage(id: UUID) {
        val quarterPackage = quarterPackageRepository.findById(id)
            .orElseThrow { IllegalArgumentException("Quarter package not found") }

        quarterPackageRepository.delete(quarterPackage)
    }
}
