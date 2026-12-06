package com.sic.core.heretic;

/**
 * Flat response payload representing a cataloged sin entry.
 *
 * @brief Flat response DTO for /api/v1/sins endpoints.
 * @param id Sin database ID.
 * @param heresyType Unique heresy type label.
 * @param severityLevel Severity classification.
 * @param description Optional description.
 */
public record SinResponse(
        Long id,
        String heresyType,
        SeverityLevel severityLevel,
        String description
) {

    /**
     * Maps a Sin entity to its flat response DTO.
     *
     * @brief Convert Sin entity to SinResponse.
     * @param sin Source Sin entity.
     * @return Flat SinResponse record.
     */
    public static SinResponse fromEntity(Sin sin) {
        return new SinResponse(
                sin.getId(),
                sin.getHeresyType(),
                sin.getSeverityLevel(),
                sin.getDescription()
        );
    }
}
