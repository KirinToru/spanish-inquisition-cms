package com.sic.core.interrogation;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data repository for interrogation sessions supporting Criteria filtering and room scheduling lookups.
 *
 * @brief Repository for Interrogation entities.
 */
public interface InterrogationRepository
        extends JpaRepository<Interrogation, Long>, JpaSpecificationExecutor<Interrogation> {

    /**
     * Executes specification queries while eagerly fetching heretic, inquisitor, and room associations.
     *
     * @brief Fetch filtered interrogations without N+1 queries.
     * @param spec Filter specification.
     * @param sort Ordering definition.
     * @return List of Interrogation entities with relations initialized.
     */
    @Override
    @EntityGraph(attributePaths = {"heretic", "inquisitor", "room"})
    List<Interrogation> findAll(Specification<Interrogation> spec, Sort sort);

    /**
     * Finds a single interrogation by ID with heretic, inquisitor, and room eagerly fetched.
     *
     * @brief Lookup interrogation with relations by ID.
     * @param id Interrogation ID.
     * @return Optional matching Interrogation.
     */
    @EntityGraph(attributePaths = {"heretic", "inquisitor", "room"})
    Optional<Interrogation> findWithRelationsById(Long id);

    /**
     * Lists all interrogations scheduled in a specific room for overlap validation.
     *
     * @brief Fetch interrogations assigned to a room.
     * @param roomId Target room ID.
     * @return List of Interrogation rows in that room.
     */
    List<Interrogation> findByRoomId(Long roomId);

    /**
     * Computes the highest session number already used for a given heretic (0 if none).
     *
     * @brief Get maximum session_number for a heretic.
     * @param hereticId Target heretic ID.
     * @return Highest existing session number or 0.
     */
    @Query("SELECT COALESCE(MAX(i.sessionNumber), 0) FROM Interrogation i WHERE i.heretic.id = :hereticId")
    int findMaxSessionNumberByHereticId(@Param("hereticId") Long hereticId);

    /**
     * Checks whether a session number is already assigned to the specified heretic.
     *
     * @brief Check uniqueness of (hereticId, sessionNumber).
     * @param hereticId Target heretic ID.
     * @param sessionNumber Candidate session number.
     * @return True if already taken.
     */
    boolean existsByHereticIdAndSessionNumber(Long hereticId, Integer sessionNumber);
}
