package com.sic.core.heretic;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload for creating a new cataloged sin / heresy type.
 *
 * @brief Flat request DTO for POST /api/v1/sins.
 * @param heresyType Unique heresy type label.
 * @param severityLevel Optional severity level (defaults to MODERATE when omitted).
 * @param description Optional free-text description of the heresy.
 */
public record SinCreateRequest(
        @NotBlank @Size(max = 100) String heresyType,
        SeverityLevel severityLevel,
        @Size(max = 2000) String description
) {
}
