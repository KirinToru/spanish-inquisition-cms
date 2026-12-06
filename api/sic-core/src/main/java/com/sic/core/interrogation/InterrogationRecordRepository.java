package com.sic.core.interrogation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data repository for interrogation transcript records.
 *
 * @brief Repository for InterrogationRecord entities.
 */
public interface InterrogationRecordRepository extends JpaRepository<InterrogationRecord, Long> {

    /**
     * Returns all transcript records for a single interrogation ordered chronologically by ID.
     *
     * @brief List transcripts for one interrogation.
     * @param interrogationId Target interrogation ID.
     * @return Ordered list of InterrogationRecord rows.
     */
    List<InterrogationRecord> findByInterrogationIdOrderByIdAsc(Long interrogationId);

    /**
     * Batch-fetches transcript records for multiple interrogations to populate latestTranscript without N+1 queries.
     *
     * @brief Batch load records for multiple interrogation IDs.
     * @param interrogationIds Collection of interrogation IDs.
     * @return Ordered list of InterrogationRecord rows.
     */
    List<InterrogationRecord> findByInterrogationIdInOrderByIdAsc(Collection<Long> interrogationIds);

    /**
     * Retrieves the most recent transcript record for an interrogation.
     *
     * @brief Fetch the latest transcript entry by ID descending.
     * @param interrogationId Target interrogation ID.
     * @return Optional latest InterrogationRecord.
     */
    Optional<InterrogationRecord> findFirstByInterrogationIdOrderByIdDesc(Long interrogationId);
}
