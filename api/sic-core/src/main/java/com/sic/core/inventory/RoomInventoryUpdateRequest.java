package com.sic.core.inventory;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Request payload for updating an existing room inventory assignment.
 *
 * @brief Request DTO for PUT /api/v1/rooms/{roomId}/inventory/{itemId}.
 * @param quantityAssigned Positive quantity assigned to the room (> 0 per V2 CHECK constraint).
 * @param lastInspected Optional updated inspection date.
 * @param condition Optional updated equipment condition on the underlying item.
 */
public record RoomInventoryUpdateRequest(
        @NotNull @Min(1) Integer quantityAssigned,
        LocalDate lastInspected,
        ItemCondition condition
) {
}
