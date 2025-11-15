package com.kapston.CTU_DB_API.domain.dto.request

import com.kapston.CTU_DB_API.domain.Enums.Quarter
import com.kapston.CTU_DB_API.domain.Enums.Role
import com.kapston.CTU_DB_API.utility.ContactNumberUtils
import java.util.UUID

data class CreateStudentRequest(
    val email: String,
    val password: String,
    val firstName: String,
    val lastName: String,
    val middleName: String? = null,
    val gender: String,
    val birthDate: String,
    val contactNumber: String,
    val address: String,
    val parentName: String? = null,
    val parentContact: String? = null,
    val sectionId: UUID,
    val schoolYear: String = "2024-2025",
    val quarter: Quarter = Quarter.Q1
) {
    val role: Role = Role.STUDENT

    // Validate contact numbers on creation
    init {
        require(ContactNumberUtils.isValidContactNumber(contactNumber)) {
            "Contact number must be in format 09XX XXX XXXX or 09XXXXXXXXX"
        }
        if (parentContact != null) {
            require(ContactNumberUtils.isValidContactNumber(parentContact)) {
                "Parent contact number must be in format 09XX XXX XXXX or 09XXXXXXXXX"
            }
        }
    }

    // Standardized contact numbers
    val standardizedContactNumber: String = ContactNumberUtils.standardizeContactNumber(contactNumber) ?: contactNumber
    val standardizedParentContact: String? = parentContact?.let { ContactNumberUtils.standardizeContactNumber(it) }
}
