package com.sic.core.interrogation;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for appending a protocol transcript to an interrogation session.
 *
 * @brief Request DTO for POST /api/v1/interrogations/{id}/records.
 * @param transcript Non-blank transcript content recorded by the authenticated user.
 */
public record InterrogationRecordRequest(
        @NotBlank String transcript
) {
}
