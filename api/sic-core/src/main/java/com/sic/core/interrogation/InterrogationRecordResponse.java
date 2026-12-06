package com.sic.core.interrogation;

/**
 * Flat response DTO representing a recorded interrogation transcript entry.
 *
 * @brief Flat response DTO for /api/v1/interrogations/{id}/records endpoints.
 * @param id Record database ID.
 * @param interrogationId Parent interrogation ID.
 * @param scribeUserId User ID of the scribe who recorded the entry.
 * @param transcript Protocol text.
 */
public record InterrogationRecordResponse(
        Long id,
        Long interrogationId,
        Long scribeUserId,
        String transcript
) {

    /**
     * Maps an InterrogationRecord entity to its flat response DTO.
     *
     * @brief Convert InterrogationRecord entity to InterrogationRecordResponse.
     * @param record Source InterrogationRecord entity.
     * @return Flat InterrogationRecordResponse record.
     */
    public static InterrogationRecordResponse fromEntity(InterrogationRecord record) {
        return new InterrogationRecordResponse(
                record.getId(),
                record.getInterrogation().getId(),
                record.getScribeUserId(),
                record.getTranscript()
        );
    }
}
