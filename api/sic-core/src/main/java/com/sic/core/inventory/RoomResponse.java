package com.sic.core.inventory;

/**
 * Flat response DTO representing an interrogation room.
 *
 * @brief Flat response DTO for /api/v1/rooms endpoints.
 * @param id Room database ID.
 * @param roomNumber Unique chamber identifier.
 * @param dungeonLevel Dungeon level.
 * @param capacity Maximum capacity.
 * @param status Operational room status.
 */
public record RoomResponse(
        Long id,
        String roomNumber,
        Integer dungeonLevel,
        Integer capacity,
        RoomStatus status
) {

    /**
     * Maps an InterrogationRoom entity to its flat response DTO.
     *
     * @brief Convert InterrogationRoom entity to RoomResponse.
     * @param room Source InterrogationRoom entity.
     * @return Flat RoomResponse record.
     */
    public static RoomResponse fromEntity(InterrogationRoom room) {
        return new RoomResponse(
                room.getId(),
                room.getRoomNumber(),
                room.getDungeonLevel(),
                room.getCapacity(),
                room.getStatus()
        );
    }
}
