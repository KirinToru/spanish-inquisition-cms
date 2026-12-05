package com.sic.core.heretic;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload for quickly updating a heretic's verdict.
 *
 * @brief Request DTO for PATCH /api/v1/heretics/{id}/verdict.
 * @param verdict New verdict label.
 * @param status Optional updated case status.
 */
public record VerdictUpdateRequest(
        @NotBlank @Size(max = 100) String verdict,
        HereticStatus status
) {
}
