package com.kapston.CTU_DB_API.domain.dto.request

import com.kapston.CTU_DB_API.domain.Enums.Quarter
import com.kapston.CTU_DB_API.utility.ContactNumberUtils
import java.util.UUID

data class UpdateStudentRequest(
    val firstName: String? = null,
    val lastName: String? = null,
    val middleName: String? = null,
    val gender: String? = null,
    val birthDate: String? = null,
    val contactNumber: String? = null,
    val address: String? = null,
    val parentName: String? = null,
    val parentContact: String? = null,
    val email: String? = null,
    val newSectionId: UUID? = null,
    val schoolYear: String? = null,
    val quarter: Quarter? = null
) {
    // Validate contact numbers if provided
    init {
        if (contactNumber != null) {
            require(ContactNumberUtils.isValidContactNumber(contactNumber)) {
                "Contact number must be in format 09XX XXX XXXX or 09XXXXXXXXX"
            }
        }
        if (parentContact != null) {
            require(ContactNumberUtils.isValidContactNumber(parentContact)) {
                "Parent contact number must be in format 09XX XXX XXXX or 09XXXXXXXXX"
            }
        }
    }

    // Standardized contact numbers
    val standardizedContactNumber: String? = contactNumber?.let { ContactNumberUtils.standardizeContactNumber(it) }
    val standardizedParentContact: String? = parentContact?.let { ContactNumberUtils.standardizeContactNumber(it) }
}
