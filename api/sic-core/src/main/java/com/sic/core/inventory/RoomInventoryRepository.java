package com.sic.core.inventory;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data repository for room-to-item inventory assignments.
 *
 * @brief Repository managing RoomInventory rows with eager room/item projections.
 */
public interface RoomInventoryRepository extends JpaRepository<RoomInventory, Long> {

    /**
     * Finds a specific room-item assignment.
     *
     * @brief Lookup assignment by roomId and itemId.
     * @param roomId Room ID.
     * @param itemId Item ID.
     * @return Optional matching RoomInventory row.
     */
    @EntityGraph(attributePaths = {"room", "item"})
    Optional<RoomInventory> findByRoomIdAndItemId(Long roomId, Long itemId);

    /**
     * Checks whether an item is already assigned to a room.
     *
     * @brief Check uniqueness of (roomId, itemId).
     * @param roomId Room ID.
     * @param itemId Item ID.
     * @return True if an assignment already exists.
     */
    boolean existsByRoomIdAndItemId(Long roomId, Long itemId);

    /**
     * Lists all inventory entries assigned to a specific room.
     *
     * @brief Load room inventory for one room.
     * @param roomId Target room ID.
     * @return Ordered list of RoomInventory rows.
     */
    @EntityGraph(attributePaths = {"room", "item"})
    List<RoomInventory> findByRoomIdOrderByIdAsc(Long roomId);

    /**
     * Lists all room inventory assignments across all rooms.
     *
     * @brief Load all room inventory rows.
     * @return Ordered list of RoomInventory rows.
     */
    @EntityGraph(attributePaths = {"room", "item"})
    List<RoomInventory> findAllByOrderByIdAsc();

    /**
     * Lists all currently usable and available room inventory entries across all rooms.
     *
     * @brief Query all available room inventory entries directly in PostgreSQL.
     * @return Ordered list of available RoomInventory rows.
     */
    @Query("""
            SELECT ri FROM RoomInventory ri
            JOIN FETCH ri.room r
            JOIN FETCH ri.item i
            WHERE ri.quantityAssigned > 0
              AND i.quantity > 0
              AND i.condition <> com.sic.core.inventory.ItemCondition.UNUSABLE
              AND r.status = com.sic.core.inventory.RoomStatus.AVAILABLE
            ORDER BY ri.id ASC
            """)
    List<RoomInventory> findAllAvailable();

    /**
     * Lists currently usable and available inventory entries for a single room.
     *
     * @brief Query available room inventory entries for one room.
     * @param roomId Target room ID.
     * @return Ordered list of available RoomInventory rows for the room.
     */
    @Query("""
            SELECT ri FROM RoomInventory ri
            JOIN FETCH ri.room r
            JOIN FETCH ri.item i
            WHERE r.id = :roomId
              AND ri.quantityAssigned > 0
              AND i.quantity > 0
              AND i.condition <> com.sic.core.inventory.ItemCondition.UNUSABLE
              AND r.status = com.sic.core.inventory.RoomStatus.AVAILABLE
            ORDER BY ri.id ASC
            """)
    List<RoomInventory> findAvailableByRoomId(@Param("roomId") Long roomId);
}
