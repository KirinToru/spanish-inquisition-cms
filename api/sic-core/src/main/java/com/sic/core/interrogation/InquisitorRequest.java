package com.sic.core.interrogation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload for creating or updating an inquisitor profile.
 *
 * @brief Request DTO for POST and PUT /api/v1/inquisitors.
 * @param userId Optional unique user account ID to link.
 * @param fullName Inquisitor full name.
 * @param rank Official rank in the Inquisition.
 * @param title Optional honorific title.
 */
public record InquisitorRequest(
        Long userId,
        @NotBlank @Size(max = 150) String fullName,
        @NotBlank @Size(max = 100) String rank,
        @Size(max = 100) String title
) {
}
