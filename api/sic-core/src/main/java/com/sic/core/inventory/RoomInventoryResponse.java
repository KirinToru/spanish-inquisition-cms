package com.sic.core.inventory;

import java.time.LocalDate;

/**
 * Flat response DTO combining room, equipment item, assignment quantity, and availability status.
 *
 * @brief Flat HolyC-friendly response DTO for room inventory endpoints.
 * @param id Assignment ID.
 * @param roomId Interrogation room ID.
 * @param roomNumber Room number label.
 * @param roomStatus Operational room status.
 * @param itemId Inventory item ID.
 * @param itemName Inventory item name.
 * @param category Equipment category.
 * @param condition Equipment physical condition.
 * @param totalQuantity Total stock quantity of the item.
 * @param quantityAssigned Quantity assigned to this room.
 * @param lastInspected Optional last inspection date.
 * @param available Computed availability flag (room available, item usable, quantities positive).
 */
public record RoomInventoryResponse(
        Long id,
        Long roomId,
        String roomNumber,
        RoomStatus roomStatus,
        Long itemId,
        String itemName,
        String category,
        ItemCondition condition,
        Integer totalQuantity,
        Integer quantityAssigned,
        LocalDate lastInspected,
        boolean available
) {

    /**
     * Maps a RoomInventory association to its flat response DTO with computed availability.
     *
     * @brief Convert RoomInventory entity to RoomInventoryResponse.
     * @param assignment Source RoomInventory entity with room and item loaded.
     * @return Flat RoomInventoryResponse record.
     */
    public static RoomInventoryResponse fromEntity(RoomInventory assignment) {
        InterrogationRoom room = assignment.getRoom();
        InventoryItem item = assignment.getItem();
        boolean isAvailable = room.getStatus() == RoomStatus.AVAILABLE
                && item.getCondition() != ItemCondition.UNUSABLE
                && item.getQuantity() > 0
                && assignment.getQuantityAssigned() > 0;
        return new RoomInventoryResponse(
                assignment.getId(),
                room.getId(),
                room.getRoomNumber(),
                room.getStatus(),
                item.getId(),
                item.getItemName(),
                item.getCategory(),
                item.getCondition(),
                item.getQuantity(),
                assignment.getQuantityAssigned(),
                assignment.getLastInspected(),
                isAvailable
        );
    }
}
