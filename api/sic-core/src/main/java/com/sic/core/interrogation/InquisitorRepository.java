package com.sic.core.interrogation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data repository for presiding inquisitors.
 *
 * @brief Repository for Inquisitor entities.
 */
public interface InquisitorRepository extends JpaRepository<Inquisitor, Long> {

    /**
     * Finds an inquisitor linked to a specific user account ID.
     *
     * @brief Lookup inquisitor by linked userId.
     * @param userId User account ID.
     * @return Optional matching Inquisitor.
     */
    Optional<Inquisitor> findByUserId(Long userId);

    /**
     * Lists all inquisitors ordered by ID ascending.
     *
     * @brief Fetch all inquisitors ordered by ID.
     * @return Ordered list of inquisitors.
     */
    List<Inquisitor> findAllByOrderByIdAsc();
}
