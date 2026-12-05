package com.sic.core.inventory;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request payload for creating or updating a central inventory tool item.
 *
 * @brief Request DTO for POST and PUT /api/v1/inventory/items.
 * @param itemName Unique equipment item name.
 * @param category Equipment category.
 * @param condition Optional physical condition (defaults to GOOD).
 * @param quantity Non-negative stock quantity.
 */
public record InventoryItemRequest(
        @NotBlank @Size(max = 150) String itemName,
        @NotBlank @Size(max = 100) String category,
        ItemCondition condition,
        @NotNull @Min(0) Integer quantity
) {
}
