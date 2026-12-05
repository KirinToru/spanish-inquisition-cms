package com.sic.core.interrogation;

import java.time.Instant;

/**
 * Flat response DTO representing an interrogation session and its latest protocol transcript.
 *
 * @brief Flat HolyC-friendly response DTO for /api/v1/interrogations endpoints.
 * @param id Interrogation database ID.
 * @param hereticId Linked heretic ID.
 * @param hereticName Full name of the heretic.
 * @param inquisitorId Linked inquisitor ID.
 * @param inquisitorName Full name of the inquisitor.
 * @param roomId Linked room ID.
 * @param roomNumber Unique room number label from interrogation_rooms.
 * @param sessionNumber Sequential session number for the heretic.
 * @param startTime Session start timestamp (UTC).
 * @param endTime Optional session end timestamp (UTC).
 * @param methods Optional interrogation methods.
 * @param confessionObtained Whether a confession was obtained.
 * @param outcome Session outcome/verdict.
 * @param latestTranscript Most recent transcript text or null if none recorded.
 */
public record InterrogationResponse(
        Long id,
        Long hereticId,
        String hereticName,
        Long inquisitorId,
        String inquisitorName,
        Long roomId,
        String roomNumber,
        Integer sessionNumber,
        Instant startTime,
        Instant endTime,
        String methods,
        boolean confessionObtained,
        String outcome,
        String latestTranscript
) {

    /**
     * Maps an Interrogation entity and latest transcript to a flat response DTO.
     *
     * @brief Convert Interrogation entity to InterrogationResponse.
     * @param interrogation Source Interrogation entity with relations loaded.
     * @param latestTranscript Latest transcript body or null.
     * @return Flat InterrogationResponse record.
     */
    public static InterrogationResponse fromEntity(Interrogation interrogation, String latestTranscript) {
        String hereticFullName = interrogation.getHeretic().getFirstName()
                + " " + interrogation.getHeretic().getLastName();
        return new InterrogationResponse(
                interrogation.getId(),
                interrogation.getHeretic().getId(),
                hereticFullName,
                interrogation.getInquisitor().getId(),
                interrogation.getInquisitor().getFullName(),
                interrogation.getRoom().getId(),
                interrogation.getRoom().getRoomNumber(),
                interrogation.getSessionNumber(),
                interrogation.getStartTime(),
                interrogation.getEndTime(),
                interrogation.getMethods(),
                interrogation.isConfessionObtained(),
                interrogation.getVerdict(),
                latestTranscript
        );
    }
}
