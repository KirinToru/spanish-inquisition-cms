package com.sic.core.inventory;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Request payload for assigning an inventory item to an interrogation room.
 *
 * @brief Request DTO for POST /api/v1/rooms/{roomId}/inventory.
 * @param itemId Target inventory item ID.
 * @param quantityAssigned Positive quantity assigned to the room (> 0 per V2 CHECK constraint).
 * @param lastInspected Optional last inspection date.
 */
public record RoomInventoryRequest(
        @NotNull Long itemId,
        @NotNull @Min(1) Integer quantityAssigned,
        LocalDate lastInspected
) {
}
