package com.sic.core.interrogation;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

/**
 * Request payload for scheduling or updating an interrogation session.
 *
 * @brief Request DTO for POST and PUT /api/v1/interrogations.
 * @param hereticId Target heretic ID.
 * @param inquisitorId Presiding inquisitor ID.
 * @param roomId Assigned interrogation room ID.
 * @param sessionNumber Optional positive session number (auto-incremented per heretic when omitted).
 * @param startTime Session start timestamp (UTC).
 * @param endTime Optional session end timestamp (must be >= startTime when provided).
 * @param methods Optional interrogation methods description.
 * @param confessionObtained Optional confession flag (defaults to false).
 * @param outcome Optional session verdict/outcome stored in interrogations.verdict.
 * @param transcript Optional initial transcript recorded in interrogation_records.
 */
public record InterrogationRequest(
        @NotNull Long hereticId,
        @NotNull Long inquisitorId,
        @NotNull Long roomId,
        @Min(1) Integer sessionNumber,
        @NotNull Instant startTime,
        Instant endTime,
        @Size(max = 255) String methods,
        Boolean confessionObtained,
        @Size(max = 100) String outcome,
        String transcript
) {
}
