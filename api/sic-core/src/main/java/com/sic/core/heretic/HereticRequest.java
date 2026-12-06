package com.sic.core.heretic;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

/**
 * Request payload for registering or updating a heretic dossier.
 *
 * @brief Request DTO for POST and PUT /api/v1/heretics.
 * @param firstName Heretic first name.
 * @param lastName Heretic last name.
 * @param age Heretic age (0-150).
 * @param baptized Whether the heretic was baptized.
 * @param alias Optional alias.
 * @param originPlace Optional place of origin.
 * @param status Optional case status (defaults to UNDER_INVESTIGATION).
 * @param verdict Optional court verdict.
 * @param heresyType Optional primary heresy type string auto-linked to sins.
 * @param sinIds Optional list of existing sin IDs to associate.
 * @param reportedBy Optional name of the informant or accuser.
 * @param registrationDate Optional registration date (defaults to current date).
 */
public record HereticRequest(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotNull @Min(0) @Max(150) Integer age,
        @NotNull Boolean baptized,
        @Size(max = 100) String alias,
        @Size(max = 150) String originPlace,
        HereticStatus status,
        @Size(max = 100) String verdict,
        @Size(max = 100) String heresyType,
        List<Long> sinIds,
        @Size(max = 150) String reportedBy,
        LocalDate registrationDate
) {
}
