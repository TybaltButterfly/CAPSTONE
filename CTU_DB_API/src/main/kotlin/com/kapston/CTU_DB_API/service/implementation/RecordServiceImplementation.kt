package com.kapston.CTU_DB_API.service.implementation

import com.kapston.CTU_DB_API.CustomException.UnauthorizedException
import com.kapston.CTU_DB_API.domain.Enums.ApprovalAction
import com.kapston.CTU_DB_API.domain.Enums.PackageStatus
import com.kapston.CTU_DB_API.domain.dto.response.AdviserResponse
import com.kapston.CTU_DB_API.domain.dto.response.QuarterPackageResponse
import com.kapston.CTU_DB_API.domain.dto.response.RecordApprovalResponse
import com.kapston.CTU_DB_API.domain.dto.response.SectionResponse
import com.kapston.CTU_DB_API.domain.entity.QuarterPackageEntity
import com.kapston.CTU_DB_API.domain.entity.RecordApprovalEntity
import com.kapston.CTU_DB_API.repository.ProfileRepository
import com.kapston.CTU_DB_API.repository.RecordApprovalRepository
import com.kapston.CTU_DB_API.repository.RecordRepository
import com.kapston.CTU_DB_API.service.abstraction.RecordService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.*

@Service
class RecordServiceImplementation(
    private val recordRepository: RecordRepository,
    private val recordApprovalRepository: RecordApprovalRepository,
    private val profileRepository: ProfileRepository
) : RecordService {

    @Transactional(readOnly = true)
    override fun getPendingPackages(): List<QuarterPackageResponse> {
        return recordRepository.findPendingPackages().map { it.toResponse() }
    }

    @Transactional(readOnly = true)
    override fun getPublishedPackages(): List<QuarterPackageResponse> {
        return recordRepository.findPublishedPackages().map { it.toResponse() }
    }

    @Transactional(readOnly = true)
    override fun getPackageDetails(sectionId: UUID, quarter: String): QuarterPackageResponse? {
        return recordRepository.findBySectionAndQuarter(sectionId, quarter)?.toResponse()
    }

    @Transactional
    override fun approvePackage(packageId: UUID, approverId: UUID): QuarterPackageResponse {
        val packageEntity = recordRepository.findById(packageId).orElseThrow {
            IllegalArgumentException("Package not found")
        }

        if (packageEntity.status != PackageStatus.PENDING && packageEntity.status != PackageStatus.RETURNED) {
            throw IllegalStateException("Package cannot be approved in current status")
        }

        packageEntity.status = PackageStatus.APPROVED
        packageEntity.updatedAt = LocalDateTime.now()

        val savedPackage = recordRepository.save(packageEntity)

        // Create approval record
        val approver = profileRepository.findById(approverId).orElseThrow {
            IllegalArgumentException("Approver not found")
        }

        val approval = RecordApprovalEntity(
            quarterPackage = savedPackage,
            approver = approver,
            action = ApprovalAction.APPROVE
        )
        recordApprovalRepository.save(approval)

        return savedPackage.toResponse()
    }

    @Transactional
    override fun returnPackage(packageId: UUID, approverId: UUID, remarks: String): QuarterPackageResponse {
        val packageEntity = recordRepository.findById(packageId).orElseThrow {
            IllegalArgumentException("Package not found")
        }

        if (packageEntity.status != PackageStatus.PENDING && packageEntity.status != PackageStatus.APPROVED) {
            throw IllegalStateException("Package cannot be returned in current status")
        }

        packageEntity.status = PackageStatus.RETURNED
        packageEntity.updatedAt = LocalDateTime.now()

        val savedPackage = recordRepository.save(packageEntity)

        // Create approval record
        val approver = profileRepository.findById(approverId).orElseThrow {
            IllegalArgumentException("Approver not found")
        }

        val approval = RecordApprovalEntity(
            quarterPackage = savedPackage,
            approver = approver,
            action = ApprovalAction.RETURN,
            remarks = remarks
        )
        recordApprovalRepository.save(approval)

        return savedPackage.toResponse()
    }

    @Transactional
    override fun publishPackage(packageId: UUID): QuarterPackageResponse {
        val packageEntity = recordRepository.findById(packageId).orElseThrow {
            IllegalArgumentException("Package not found")
        }

        if (packageEntity.status != PackageStatus.APPROVED) {
            throw IllegalStateException("Only approved packages can be published")
        }

        packageEntity.status = PackageStatus.PUBLISHED
        packageEntity.updatedAt = LocalDateTime.now()

        val savedPackage = recordRepository.save(packageEntity)

        // TODO: Lock associated grades, attendance, feedback records

        return savedPackage.toResponse()
    }

    @Transactional(readOnly = true)
    override fun getPackageApprovals(packageId: UUID): List<RecordApprovalResponse> {
        return recordApprovalRepository.findByPackageId(packageId).map { it.toResponse() }
    }

    private fun QuarterPackageEntity.toResponse(): QuarterPackageResponse = QuarterPackageResponse(
        id = id!!,
        section = section.toResponse(),
        quarter = quarter,
        status = status,
        submittedAt = submittedAt,
        adviser = adviser?.let {
            AdviserResponse(
                id = it.id!!,
                firstName = it.firstName,
                lastName = it.lastName,
                fullName = "${it.firstName} ${it.lastName}"
            )
        },
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun RecordApprovalEntity.toResponse(): RecordApprovalResponse = RecordApprovalResponse(
        id = id!!,
        packageId = quarterPackage.id!!,
        approver = AdviserResponse(
            id = approver.id!!,
            firstName = approver.firstName,
            lastName = approver.lastName,
            fullName = "${approver.firstName} ${approver.lastName}"
        ),
        action = action,
        remarks = remarks,
        createdAt = createdAt
    )
}
