package com.sic.core.inventory;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller managing interrogation rooms and per-room inventory assignments.
 *
 * @brief Endpoints under /api/v1/rooms.
 */
@RestController
@RequestMapping("/api/v1/rooms")
public class RoomController {

    private final RoomService roomService;

    /**
     * Constructs the room controller.
     *
     * @brief Inject RoomService.
     * @param roomService Business service for rooms and room inventory.
     */
    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    /**
     * Lists all interrogation rooms.
     *
     * @brief Handle GET /api/v1/rooms.
     * @return List of RoomResponse DTOs.
     */
    @GetMapping
    public List<RoomResponse> getAllRooms() {
        return roomService.findAllRooms();
    }

    /**
     * Retrieves one interrogation room by ID.
     *
     * @brief Handle GET /api/v1/rooms/{id}.
     * @param id Room ID.
     * @return RoomResponse DTO.
     */
    @GetMapping("/{id}")
    public RoomResponse getRoomById(@PathVariable Long id) {
        return roomService.findRoomById(id);
    }

    /**
     * Creates a new interrogation room.
     *
     * @brief Handle POST /api/v1/rooms.
     * @param request Validated room payload.
     * @return Created RoomResponse DTO.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomResponse createRoom(@Valid @RequestBody RoomRequest request) {
        return roomService.createRoom(request);
    }

    /**
     * Updates an existing interrogation room.
     *
     * @brief Handle PUT /api/v1/rooms/{id}.
     * @param id Room ID.
     * @param request Validated room payload.
     * @return Updated RoomResponse DTO.
     */
    @PutMapping("/{id}")
    public RoomResponse updateRoom(@PathVariable Long id, @Valid @RequestBody RoomRequest request) {
        return roomService.updateRoom(id, request);
    }

    /**
     * Deletes an interrogation room.
     *
     * @brief Handle DELETE /api/v1/rooms/{id}.
     * @param id Room ID.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
    }

    /**
     * Lists equipment assigned to a specific interrogation room.
     *
     * @brief Handle GET /api/v1/rooms/{roomId}/inventory.
     * @param roomId Target room ID.
     * @return List of RoomInventoryResponse DTOs.
     */
    @GetMapping("/{roomId}/inventory")
    public List<RoomInventoryResponse> getRoomInventory(@PathVariable Long roomId) {
        return roomService.findRoomInventory(roomId);
    }

    /**
     * Assigns an inventory item to an interrogation room.
     *
     * @brief Handle POST /api/v1/rooms/{roomId}/inventory.
     * @param roomId Target room ID.
     * @param request Validated assignment payload.
     * @return Created RoomInventoryResponse DTO.
     */
    @PostMapping("/{roomId}/inventory")
    @ResponseStatus(HttpStatus.CREATED)
    public RoomInventoryResponse assignItem(
            @PathVariable Long roomId, @Valid @RequestBody RoomInventoryRequest request) {
        return roomService.assignItemToRoom(roomId, request);
    }

    /**
     * Updates quantity, inspection date, or condition for a room inventory assignment.
     *
     * @brief Handle PUT /api/v1/rooms/{roomId}/inventory/{itemId}.
     * @param roomId Target room ID.
     * @param itemId Target item ID.
     * @param request Validated update payload.
     * @return Updated RoomInventoryResponse DTO.
     */
    @PutMapping("/{roomId}/inventory/{itemId}")
    public RoomInventoryResponse updateAssignment(
            @PathVariable Long roomId,
            @PathVariable Long itemId,
            @Valid @RequestBody RoomInventoryUpdateRequest request) {
        return roomService.updateRoomInventory(roomId, itemId, request);
    }

    /**
     * Removes an inventory item assignment from a room.
     *
     * @brief Handle DELETE /api/v1/rooms/{roomId}/inventory/{itemId}.
     * @param roomId Target room ID.
     * @param itemId Target item ID.
     */
    @DeleteMapping("/{roomId}/inventory/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeAssignment(@PathVariable Long roomId, @PathVariable Long itemId) {
        roomService.removeItemFromRoom(roomId, itemId);
    }
}
