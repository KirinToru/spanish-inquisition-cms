package com.sic.core.heretic;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

/**
 * Spring Data repository for heretic-to-sin associations.
 *
 * @brief Repository managing HereticSin join rows and heresy-type statistics.
 */
public interface HereticSinRepository extends JpaRepository<HereticSin, Long> {

    /**
     * Fetches all sin associations for a single heretic with Sin eagerly loaded.
     *
     * @brief Load all linked sins for one heretic.
     * @param hereticId Target heretic ID.
     * @return List of HereticSin rows ordered by ID.
     */
    @EntityGraph(attributePaths = "sin")
    List<HereticSin> findByHereticIdOrderByIdAsc(Long hereticId);

    /**
     * Batch-fetches sin associations for multiple heretics to prevent N+1 queries.
     *
     * @brief Batch load linked sins for a collection of heretic IDs.
     * @param hereticIds Collection of heretic IDs.
     * @return List of HereticSin rows ordered by ID.
     */
    @EntityGraph(attributePaths = "sin")
    List<HereticSin> findByHereticIdInOrderByIdAsc(Collection<Long> hereticIds);

    /**
     * Removes all sin associations for a specific heretic.
     *
     * @brief Delete all HereticSin rows belonging to a heretic.
     * @param hereticId Target heretic ID.
     */
    void deleteByHereticId(Long hereticId);

    /**
     * Aggregates heresy accusation counts grouped by heresy type directly in PostgreSQL.
     *
     * @brief Compute heresy type counts using JPQL GROUP BY.
     * @return List of heresy type count projections ordered by count descending.
     */
    @Query("""
            SELECT s.heresyType AS heresyType, COUNT(hs) AS count
            FROM HereticSin hs
            JOIN hs.sin s
            GROUP BY s.heresyType
            ORDER BY COUNT(hs) DESC, s.heresyType ASC
            """)
    List<HeresyTypeCountProjection> countGroupedByHeresyType();

    /**
     * Projection representing a single heresy-type aggregation row.
     *
     * @brief Read-only projection for heresy type count queries.
     */
    interface HeresyTypeCountProjection {

        /**
         * Returns the heresy type name.
         *
         * @brief Get heresy type label.
         * @return Heresy type string.
         */
        String getHeresyType();

        /**
         * Returns the number of linked heretic accusations.
         *
         * @brief Get accusation count.
         * @return Aggregate count.
         */
        long getCount();
    }
}
