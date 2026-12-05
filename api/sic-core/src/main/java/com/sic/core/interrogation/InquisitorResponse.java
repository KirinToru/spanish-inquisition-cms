package com.sic.core.interrogation;

/**
 * Flat response DTO representing a presiding inquisitor.
 *
 * @brief Flat response DTO for /api/v1/inquisitors endpoints.
 * @param id Inquisitor database ID.
 * @param userId Optional linked user account ID.
 * @param fullName Full name.
 * @param rank Official rank.
 * @param title Optional honorific title.
 */
public record InquisitorResponse(
        Long id,
        Long userId,
        String fullName,
        String rank,
        String title
) {

    /**
     * Maps an Inquisitor entity to its flat response DTO.
     *
     * @brief Convert Inquisitor entity to InquisitorResponse.
     * @param inquisitor Source Inquisitor entity.
     * @return Flat InquisitorResponse record.
     */
    public static InquisitorResponse fromEntity(Inquisitor inquisitor) {
        return new InquisitorResponse(
                inquisitor.getId(),
                inquisitor.getUserId(),
                inquisitor.getFullName(),
                inquisitor.getRank(),
                inquisitor.getTitle()
        );
    }
}
