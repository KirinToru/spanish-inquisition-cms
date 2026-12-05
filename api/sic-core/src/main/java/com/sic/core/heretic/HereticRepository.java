package com.sic.core.heretic;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Spring Data repository for registered heretics supporting Criteria filtering and aggregations.
 *
 * @brief Repository for Heretic entities with specification queries and verdict statistics.
 */
public interface HereticRepository extends JpaRepository<Heretic, Long>, JpaSpecificationExecutor<Heretic> {

    /**
     * Counts heretics by baptism flag.
     *
     * @brief Count heretics matching the specified baptized state.
     * @param baptized Baptism state to count.
     * @return Number of matching heretics.
     */
    long countByBaptized(boolean baptized);

    /**
     * Aggregates heretic counts grouped by court verdict directly in PostgreSQL.
     *
     * @brief Compute verdict distribution using JPQL GROUP BY.
     * @return List of verdict count projections ordered by count descending.
     */
    @Query("""
            SELECT CASE WHEN h.verdict IS NULL OR TRIM(h.verdict) = ''
                        THEN 'UNDECIDED' ELSE h.verdict END AS verdict,
                   COUNT(h) AS count
            FROM Heretic h
            GROUP BY CASE WHEN h.verdict IS NULL OR TRIM(h.verdict) = ''
                          THEN 'UNDECIDED' ELSE h.verdict END
            ORDER BY COUNT(h) DESC, verdict ASC
            """)
    List<VerdictCountProjection> countGroupedByVerdict();

    /**
     * Projection representing a single verdict aggregation row.
     *
     * @brief Read-only projection for verdict count queries.
     */
    interface VerdictCountProjection {

        /**
         * Returns the verdict label.
         *
         * @brief Get verdict label.
         * @return Verdict string.
         */
        String getVerdict();

        /**
         * Returns the number of heretics with this verdict.
         *
         * @brief Get heretic count.
         * @return Aggregate count.
         */
        long getCount();
    }
}
