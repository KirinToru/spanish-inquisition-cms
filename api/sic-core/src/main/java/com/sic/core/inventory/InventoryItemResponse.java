package com.sic.core.inventory;

/**
 * Flat response DTO representing a central inventory equipment item.
 *
 * @brief Flat response DTO for /api/v1/inventory/items endpoints.
 * @param id Item database ID.
 * @param itemName Unique item name.
 * @param category Equipment category.
 * @param condition Physical condition.
 * @param quantity Total stock quantity.
 */
public record InventoryItemResponse(
        Long id,
        String itemName,
        String category,
        ItemCondition condition,
        Integer quantity
) {

    /**
     * Maps an InventoryItem entity to its flat response DTO.
     *
     * @brief Convert InventoryItem entity to InventoryItemResponse.
     * @param item Source InventoryItem entity.
     * @return Flat InventoryItemResponse record.
     */
    public static InventoryItemResponse fromEntity(InventoryItem item) {
        return new InventoryItemResponse(
                item.getId(),
                item.getItemName(),
                item.getCategory(),
                item.getCondition(),
                item.getQuantity()
        );
    }
}
