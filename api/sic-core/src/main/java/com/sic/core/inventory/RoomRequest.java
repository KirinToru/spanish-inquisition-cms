package com.sic.core.inventory;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request payload for creating or updating an interrogation room.
 *
 * @brief Request DTO for POST and PUT /api/v1/rooms.
 * @param roomNumber Unique chamber identifier.
 * @param dungeonLevel Dungeon floor or sublevel.
 * @param capacity Maximum room capacity (> 0).
 * @param status Optional room status (defaults to AVAILABLE).
 */
public record RoomRequest(
        @NotBlank @Size(max = 50) String roomNumber,
        @NotNull Integer dungeonLevel,
        @NotNull @Min(1) Integer capacity,
        RoomStatus status
) {
}
