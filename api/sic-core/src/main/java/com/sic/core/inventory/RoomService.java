package com.sic.core.inventory;

import com.sic.common.exception.ConflictException;
import com.sic.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business service managing interrogation rooms and their assigned equipment inventory.
 *
 * @brief Service implementing CRUD for interrogation rooms and room_inventory assignments.
 */
@Service
public class RoomService {

    private final InterrogationRoomRepository roomRepository;
    private final InventoryItemRepository itemRepository;
    private final RoomInventoryRepository roomInventoryRepository;

    /**
     * Constructs the room service.
     *
     * @brief Inject repositories for rooms, equipment items, and room-item assignments.
     * @param roomRepository Repository for InterrogationRoom entities.
     * @param itemRepository Repository for InventoryItem entities.
     * @param roomInventoryRepository Repository for RoomInventory join entities.
     */
    public RoomService(
            InterrogationRoomRepository roomRepository,
            InventoryItemRepository itemRepository,
            RoomInventoryRepository roomInventoryRepository) {
        this.roomRepository = roomRepository;
        this.itemRepository = itemRepository;
        this.roomInventoryRepository = roomInventoryRepository;
    }

    /**
     * Lists all interrogation rooms ordered by ID.
     *
     * @brief Retrieve all interrogation rooms.
     * @return List of RoomResponse DTOs.
     */
    @Transactional(readOnly = true)
    public List<RoomResponse> findAllRooms() {
        return roomRepository.findAllByOrderByIdAsc().stream()
                .map(RoomResponse::fromEntity)
                .toList();
    }

    /**
     * Finds a single interrogation room by ID.
     *
     * @brief Retrieve one room by ID or throw 404.
     * @param id Room ID.
     * @return RoomResponse DTO.
     */
    @Transactional(readOnly = true)
    public RoomResponse findRoomById(Long id) {
        return RoomResponse.fromEntity(getRoomOrThrow(id));
    }

    /**
     * Creates a new interrogation room while enforcing unique room numbers.
     *
     * @brief Create an InterrogationRoom.
     * @param request Validated room payload.
     * @return Created RoomResponse DTO.
     */
    @Transactional
    public RoomResponse createRoom(RoomRequest request) {
        String normalizedNumber = request.roomNumber().trim();
        if (roomRepository.findByRoomNumberIgnoreCase(normalizedNumber).isPresent()) {
            throw new ConflictException("Room number already exists: " + normalizedNumber);
        }
        InterrogationRoom room = new InterrogationRoom();
        applyRoomFields(room, request, normalizedNumber);
        return RoomResponse.fromEntity(roomRepository.save(room));
    }

    /**
     * Updates an existing interrogation room.
     *
     * @brief Update an InterrogationRoom by ID.
     * @param id Target room ID.
     * @param request Validated room payload.
     * @return Updated RoomResponse DTO.
     */
    @Transactional
    public RoomResponse updateRoom(Long id, RoomRequest request) {
        InterrogationRoom room = getRoomOrThrow(id);
        String normalizedNumber = request.roomNumber().trim();
        roomRepository.findByRoomNumberIgnoreCase(normalizedNumber)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ConflictException("Room number already exists: " + normalizedNumber);
                });
        applyRoomFields(room, request, normalizedNumber);
        return RoomResponse.fromEntity(roomRepository.save(room));
    }

    /**
     * Deletes an interrogation room by ID.
     *
     * @brief Delete an InterrogationRoom by ID or throw 404.
     * @param id Target room ID.
     */
    @Transactional
    public void deleteRoom(Long id) {
        InterrogationRoom room = getRoomOrThrow(id);
        roomRepository.delete(room);
    }

    /**
     * Lists room inventory assignments with optional room and availability filtering.
     *
     * @brief Query aggregated flat room inventory view.
     * @param roomId Optional room ID filter.
     * @param availableOnly Optional flag returning only usable and available assignments.
     * @return List of flat RoomInventoryResponse DTOs.
     */
    @Transactional(readOnly = true)
    public List<RoomInventoryResponse> findInventory(Long roomId, Boolean availableOnly) {
        List<RoomInventory> rows;
        if (Boolean.TRUE.equals(availableOnly)) {
            rows = (roomId != null)
                    ? roomInventoryRepository.findAvailableByRoomId(roomId)
                    : roomInventoryRepository.findAllAvailable();
        } else {
            rows = (roomId != null)
                    ? roomInventoryRepository.findByRoomIdOrderByIdAsc(roomId)
                    : roomInventoryRepository.findAllByOrderByIdAsc();
        }
        return rows.stream().map(RoomInventoryResponse::fromEntity).toList();
    }

    /**
     * Lists equipment assigned to a single interrogation room.
     *
     * @brief Fetch inventory entries assigned to roomId.
     * @param roomId Target room ID.
     * @return List of flat RoomInventoryResponse DTOs.
     */
    @Transactional(readOnly = true)
    public List<RoomInventoryResponse> findRoomInventory(Long roomId) {
        getRoomOrThrow(roomId);
        return roomInventoryRepository.findByRoomIdOrderByIdAsc(roomId).stream()
                .map(RoomInventoryResponse::fromEntity)
                .toList();
    }

    /**
     * Assigns an equipment item to an interrogation room, rejecting duplicates with 409.
     *
     * @brief Assign an InventoryItem to an InterrogationRoom.
     * @param roomId Target room ID.
     * @param request Validated assignment payload.
     * @return Created RoomInventoryResponse DTO.
     */
    @Transactional
    public RoomInventoryResponse assignItemToRoom(Long roomId, RoomInventoryRequest request) {
        InterrogationRoom room = getRoomOrThrow(roomId);
        InventoryItem item = itemRepository.findById(request.itemId())
                .orElseThrow(() -> new ResourceNotFoundException("Inventory item not found: " + request.itemId()));
        if (roomInventoryRepository.existsByRoomIdAndItemId(roomId, request.itemId())) {
            throw new ConflictException(
                    "Item " + request.itemId() + " is already assigned to room " + roomId);
        }
        RoomInventory saved = roomInventoryRepository.save(
                new RoomInventory(room, item, request.quantityAssigned(), request.lastInspected()));
        return RoomInventoryResponse.fromEntity(saved);
    }

    /**
     * Updates the assigned quantity, inspection date, or item condition for a room assignment.
     *
     * @brief Update an existing room inventory assignment.
     * @param roomId Target room ID.
     * @param itemId Target item ID.
     * @param request Validated update payload.
     * @return Updated RoomInventoryResponse DTO.
     */
    @Transactional
    public RoomInventoryResponse updateRoomInventory(
            Long roomId, Long itemId, RoomInventoryUpdateRequest request) {
        RoomInventory assignment = roomInventoryRepository.findByRoomIdAndItemId(roomId, itemId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory assignment not found for room " + roomId + " and item " + itemId));
        assignment.setQuantityAssigned(request.quantityAssigned());
        if (request.lastInspected() != null) {
            assignment.setLastInspected(request.lastInspected());
        }
        if (request.condition() != null) {
            assignment.getItem().setCondition(request.condition());
            itemRepository.save(assignment.getItem());
        }
        return RoomInventoryResponse.fromEntity(roomInventoryRepository.save(assignment));
    }

    /**
     * Removes an item assignment from an interrogation room.
     *
     * @brief Delete a room-item inventory assignment.
     * @param roomId Target room ID.
     * @param itemId Target item ID.
     */
    @Transactional
    public void removeItemFromRoom(Long roomId, Long itemId) {
        RoomInventory assignment = roomInventoryRepository.findByRoomIdAndItemId(roomId, itemId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory assignment not found for room " + roomId + " and item " + itemId));
        roomInventoryRepository.delete(assignment);
    }

    private InterrogationRoom getRoomOrThrow(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interrogation room not found: " + id));
    }

    private static void applyRoomFields(
            InterrogationRoom room, RoomRequest request, String normalizedNumber) {
        room.setRoomNumber(normalizedNumber);
        room.setDungeonLevel(request.dungeonLevel());
        room.setCapacity(request.capacity());
        room.setStatus(request.status() != null ? request.status() : RoomStatus.AVAILABLE);
    }
}
