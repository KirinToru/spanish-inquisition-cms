package com.sic.core.inventory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data repository for interrogation rooms.
 *
 * @brief Repository for InterrogationRoom entities.
 */
public interface InterrogationRoomRepository extends JpaRepository<InterrogationRoom, Long> {

    /**
     * Looks up a room by unique room number ignoring case.
     *
     * @brief Case-insensitive room lookup by room number.
     * @param roomNumber Room number string.
     * @return Optional matching InterrogationRoom.
     */
    Optional<InterrogationRoom> findByRoomNumberIgnoreCase(String roomNumber);

    /**
     * Lists all interrogation rooms ordered by ID ascending.
     *
     * @brief Fetch all rooms ordered by ID.
     * @return Ordered list of rooms.
     */
    List<InterrogationRoom> findAllByOrderByIdAsc();
}
