package com.sic.core.heretic;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data repository for the sins dictionary table.
 *
 * @brief Repository for querying and managing Sin entities.
 */
public interface SinRepository extends JpaRepository<Sin, Long> {

    /**
     * Finds a sin entry by heresy type ignoring case.
     *
     * @brief Case-insensitive lookup by heresy type.
     * @param heresyType Heresy type string to search for.
     * @return Optional matching Sin entity.
     */
    Optional<Sin> findByHeresyTypeIgnoreCase(String heresyType);

    /**
     * Returns all cataloged sins ordered by identifier ascending.
     *
     * @brief List all sins ordered by ID.
     * @return Ordered list of Sin entities.
     */
    List<Sin> findAllByOrderByIdAsc();
}
