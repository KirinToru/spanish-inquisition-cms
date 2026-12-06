package com.sic.core.heretic;

import java.time.LocalDate;

/**
 * Flat heretic dossier DTO designed for straightforward parsing by the HolyC client.
 *
 * @brief Flat response DTO for /api/v1/heretics endpoints without nested collections.
 * @param id Heretic database ID.
 * @param firstName Heretic first name.
 * @param lastName Heretic last name.
 * @param age Heretic age.
 * @param baptized Whether the heretic was baptized.
 * @param heresyType Comma-separated heresy types linked to this heretic (empty if none).
 * @param verdict Court verdict or null if undecided.
 * @param alias Optional known alias.
 * @param originPlace Optional place of origin.
 * @param status Case lifecycle status.
 * @param registrationDate Registration date.
 */
public record HereticResponse(
        Long id,
        String firstName,
        String lastName,
        Integer age,
        boolean baptized,
        String heresyType,
        String verdict,
        String alias,
        String originPlace,
        HereticStatus status,
        LocalDate registrationDate
) {

    /**
     * Maps a Heretic entity and its joined heresy-type string to a flat response DTO.
     *
     * @brief Build HereticResponse from entity and formatted heresy type string.
     * @param heretic Source Heretic entity.
     * @param heresyType Joined heresy types string.
     * @return Flat HereticResponse record.
     */
    public static HereticResponse fromEntity(Heretic heretic, String heresyType) {
        return new HereticResponse(
                heretic.getId(),
                heretic.getFirstName(),
                heretic.getLastName(),
                heretic.getAge(),
                heretic.isBaptized(),
                heresyType,
                heretic.getVerdict(),
                heretic.getAlias(),
                heretic.getOriginPlace(),
                heretic.getStatus(),
                heretic.getRegistrationDate()
        );
    }
}
