package com.sic.core.interrogation;

import com.sic.common.exception.BadRequestException;
import com.sic.common.exception.ConflictException;
import com.sic.common.exception.ResourceNotFoundException;
import com.sic.core.heretic.Heretic;
import com.sic.core.heretic.HereticRepository;
import com.sic.core.inventory.InterrogationRoom;
import com.sic.core.inventory.InterrogationRoomRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Business service managing interrogation scheduling, room collision checks, and transcript records.
 *
 * @brief Service implementing interrogation CRUD, time overlap detection, and scribe protocols.
 */
@Service
public class InterrogationService {

    private final InterrogationRepository interrogationRepository;
    private final InterrogationRecordRepository recordRepository;
    private final HereticRepository hereticRepository;
    private final InquisitorRepository inquisitorRepository;
    private final InterrogationRoomRepository roomRepository;

    /**
     * Constructs the interrogation service.
     *
     * @brief Inject repositories for interrogations, records, heretics, inquisitors, and rooms.
     * @param interrogationRepository Repository for Interrogation entities.
     * @param recordRepository Repository for InterrogationRecord entities.
     * @param hereticRepository Repository for Heretic entities.
     * @param inquisitorRepository Repository for Inquisitor entities.
     * @param roomRepository Repository for InterrogationRoom entities.
     */
    public InterrogationService(
            InterrogationRepository interrogationRepository,
            InterrogationRecordRepository recordRepository,
            HereticRepository hereticRepository,
            InquisitorRepository inquisitorRepository,
            InterrogationRoomRepository roomRepository) {
        this.interrogationRepository = interrogationRepository;
        this.recordRepository = recordRepository;
        this.hereticRepository = hereticRepository;
        this.inquisitorRepository = inquisitorRepository;
        this.roomRepository = roomRepository;
    }

    /**
     * Schedules a new interrogation session with optional initial transcript record.
     *
     * @brief Create an interrogation after validating foreign keys, time range, and room availability.
     * @param request Validated interrogation creation payload.
     * @param scribeUserId Authenticated user ID used if an initial transcript is included.
     * @return Flat InterrogationResponse DTO.
     */
    @Transactional
    public InterrogationResponse create(InterrogationRequest request, Long scribeUserId) {
        validateTimeRange(request.startTime(), request.endTime());

        Heretic heretic = getHereticOrThrow(request.hereticId());
        Inquisitor inquisitor = getInquisitorOrThrow(request.inquisitorId());
        InterrogationRoom room = getRoomOrThrow(request.roomId());

        checkRoomCollision(room.getId(), request.startTime(), request.endTime(), null);

        int sessionNumber = resolveSessionNumberForCreate(heretic.getId(), request.sessionNumber());

        Interrogation interrogation = new Interrogation();
        interrogation.setHeretic(heretic);
        interrogation.setInquisitor(inquisitor);
        interrogation.setRoom(room);
        interrogation.setSessionNumber(sessionNumber);
        interrogation.setStartTime(request.startTime());
        interrogation.setEndTime(request.endTime());
        interrogation.setMethods(trimToNull(request.methods()));
        interrogation.setConfessionObtained(Boolean.TRUE.equals(request.confessionObtained()));
        interrogation.setVerdict(trimToNull(request.outcome()));

        Interrogation saved = interrogationRepository.save(interrogation);

        String latestTranscript = null;
        if (request.transcript() != null && !request.transcript().isBlank()) {
            InterrogationRecord record = recordRepository.save(
                    new InterrogationRecord(saved, scribeUserId, request.transcript().trim()));
            latestTranscript = record.getTranscript();
        }

        return InterrogationResponse.fromEntity(saved, latestTranscript);
    }

    /**
     * Lists interrogations filtered optionally by heretic, inquisitor, or room ID.
     *
     * @brief Query filtered interrogations with batch-loaded latest transcripts.
     * @param hereticId Optional heretic ID filter.
     * @param inquisitorId Optional inquisitor ID filter.
     * @param roomId Optional room ID filter.
     * @return List of flat InterrogationResponse DTOs.
     */
    @Transactional(readOnly = true)
    public List<InterrogationResponse> findAll(Long hereticId, Long inquisitorId, Long roomId) {
        Specification<Interrogation> spec = buildSpecification(hereticId, inquisitorId, roomId);
        List<Interrogation> interrogations =
                interrogationRepository.findAll(spec, Sort.by(Sort.Direction.ASC, "id"));
        if (interrogations.isEmpty()) {
            return List.of();
        }

        // Batch-load transcript entries to determine latestTranscript without N+1 queries
        List<Long> ids = interrogations.stream().map(Interrogation::getId).toList();
        Map<Long, String> latestByInterrogationId = new LinkedHashMap<>();
        for (InterrogationRecord record : recordRepository.findByInterrogationIdInOrderByIdAsc(ids)) {
            latestByInterrogationId.put(record.getInterrogation().getId(), record.getTranscript());
        }

        return interrogations.stream()
                .map(item -> InterrogationResponse.fromEntity(
                        item, latestByInterrogationId.get(item.getId())))
                .toList();
    }

    /**
     * Retrieves one interrogation session by ID.
     *
     * @brief Find an interrogation by ID or throw 404.
     * @param id Interrogation ID.
     * @return Flat InterrogationResponse DTO.
     */
    @Transactional(readOnly = true)
    public InterrogationResponse findById(Long id) {
        Interrogation interrogation = getInterrogationWithRelationsOrThrow(id);
        String latestTranscript = recordRepository.findFirstByInterrogationIdOrderByIdDesc(id)
                .map(InterrogationRecord::getTranscript)
                .orElse(null);
        return InterrogationResponse.fromEntity(interrogation, latestTranscript);
    }

    /**
     * Updates an existing interrogation session while enforcing time and room collision rules.
     *
     * @brief Update an interrogation session by ID.
     * @param id Target interrogation ID.
     * @param request Validated update payload.
     * @param scribeUserId Authenticated user ID used if a new transcript is appended.
     * @return Updated flat InterrogationResponse DTO.
     */
    @Transactional
    public InterrogationResponse update(Long id, InterrogationRequest request, Long scribeUserId) {
        validateTimeRange(request.startTime(), request.endTime());

        Interrogation interrogation = getInterrogationWithRelationsOrThrow(id);
        Heretic heretic = getHereticOrThrow(request.hereticId());
        Inquisitor inquisitor = getInquisitorOrThrow(request.inquisitorId());
        InterrogationRoom room = getRoomOrThrow(request.roomId());

        checkRoomCollision(room.getId(), request.startTime(), request.endTime(), id);

        int resolvedSession = resolveSessionNumberForUpdate(interrogation, heretic.getId(), request.sessionNumber());

        interrogation.setHeretic(heretic);
        interrogation.setInquisitor(inquisitor);
        interrogation.setRoom(room);
        interrogation.setSessionNumber(resolvedSession);
        interrogation.setStartTime(request.startTime());
        interrogation.setEndTime(request.endTime());
        interrogation.setMethods(trimToNull(request.methods()));
        if (request.confessionObtained() != null) {
            interrogation.setConfessionObtained(request.confessionObtained());
        }
        interrogation.setVerdict(trimToNull(request.outcome()));

        Interrogation saved = interrogationRepository.save(interrogation);

        String latestTranscript;
        if (request.transcript() != null && !request.transcript().isBlank()) {
            InterrogationRecord appended = recordRepository.save(
                    new InterrogationRecord(saved, scribeUserId, request.transcript().trim()));
            latestTranscript = appended.getTranscript();
        } else {
            latestTranscript = recordRepository.findFirstByInterrogationIdOrderByIdDesc(id)
                    .map(InterrogationRecord::getTranscript)
                    .orElse(null);
        }

        return InterrogationResponse.fromEntity(saved, latestTranscript);
    }

    /**
     * Deletes an interrogation session by ID (cascading its transcript records).
     *
     * @brief Delete an interrogation by ID or throw 404.
     * @param id Target interrogation ID.
     */
    @Transactional
    public void delete(Long id) {
        Interrogation interrogation = interrogationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interrogation not found: " + id));
        interrogationRepository.delete(interrogation);
    }

    /**
     * Lists all protocol transcript records belonging to an interrogation session.
     *
     * @brief Retrieve transcript history for an interrogation.
     * @param interrogationId Target interrogation ID.
     * @return Ordered list of InterrogationRecordResponse DTOs.
     */
    @Transactional(readOnly = true)
    public List<InterrogationRecordResponse> findRecords(Long interrogationId) {
        if (!interrogationRepository.existsById(interrogationId)) {
            throw new ResourceNotFoundException("Interrogation not found: " + interrogationId);
        }
        return recordRepository.findByInterrogationIdOrderByIdAsc(interrogationId).stream()
                .map(InterrogationRecordResponse::fromEntity)
                .toList();
    }

    /**
     * Appends a new protocol transcript recorded by the authenticated user.
     *
     * @brief Create a new InterrogationRecord for an existing interrogation.
     * @param interrogationId Target interrogation ID.
     * @param request Validated transcript payload.
     * @param scribeUserId Authenticated user ID of the recording scribe.
     * @return Created InterrogationRecordResponse DTO.
     */
    @Transactional
    public InterrogationRecordResponse addRecord(
            Long interrogationId, InterrogationRecordRequest request, Long scribeUserId) {
        Interrogation interrogation = interrogationRepository.findById(interrogationId)
                .orElseThrow(() -> new ResourceNotFoundException("Interrogation not found: " + interrogationId));
        InterrogationRecord saved = recordRepository.save(
                new InterrogationRecord(interrogation, scribeUserId, request.transcript().trim()));
        return InterrogationRecordResponse.fromEntity(saved);
    }

    /**
     * Validates that endTime, when provided, is not earlier than startTime.
     *
     * @brief Enforce chronological startTime <= endTime invariant.
     * @param startTime Session start timestamp.
     * @param endTime Optional session end timestamp.
     */
    public static void validateTimeRange(Instant startTime, Instant endTime) {
        if (startTime == null) {
            throw new BadRequestException("startTime is required");
        }
        if (endTime != null && endTime.isBefore(startTime)) {
            throw new BadRequestException("endTime must be greater than or equal to startTime");
        }
    }

    /**
     * Determines whether two room booking intervals overlap.
     * Back-to-back sessions where one ends at the exact instant another begins do not collide.
     * A null endTime represents an open-ended ongoing session treated as Instant.MAX.
     *
     * @brief Evaluate time overlap between two half-open intervals.
     * @param firstStart Start timestamp of interval 1.
     * @param firstEnd Optional end timestamp of interval 1 (null means open-ended).
     * @param secondStart Start timestamp of interval 2.
     * @param secondEnd Optional end timestamp of interval 2 (null means open-ended).
     * @return True if the intervals collide.
     */
    public static boolean intervalsOverlap(
            Instant firstStart, Instant firstEnd, Instant secondStart, Instant secondEnd) {
        Instant effectiveFirstEnd = (firstEnd != null) ? firstEnd : Instant.MAX;
        Instant effectiveSecondEnd = (secondEnd != null) ? secondEnd : Instant.MAX;

        boolean firstInstantaneous = firstStart.equals(effectiveFirstEnd);
        boolean secondInstantaneous = secondStart.equals(effectiveSecondEnd);

        if (firstInstantaneous && secondInstantaneous) {
            return firstStart.equals(secondStart);
        }
        if (firstInstantaneous) {
            return !firstStart.isBefore(secondStart) && firstStart.isBefore(effectiveSecondEnd);
        }
        if (secondInstantaneous) {
            return !secondStart.isBefore(firstStart) && secondStart.isBefore(effectiveFirstEnd);
        }
        return firstStart.isBefore(effectiveSecondEnd) && secondStart.isBefore(effectiveFirstEnd);
    }

    private void checkRoomCollision(Long roomId, Instant startTime, Instant endTime, Long excludeId) {
        List<Interrogation> existingSessions = interrogationRepository.findByRoomId(roomId);
        for (Interrogation existing : existingSessions) {
            if (excludeId != null && excludeId.equals(existing.getId())) {
                continue;
            }
            if (intervalsOverlap(startTime, endTime, existing.getStartTime(), existing.getEndTime())) {
                throw new ConflictException(
                        "Interrogation room " + roomId + " is already booked during the requested time slot");
            }
        }
    }

    private int resolveSessionNumberForCreate(Long hereticId, Integer requestedSessionNumber) {
        if (requestedSessionNumber == null) {
            return interrogationRepository.findMaxSessionNumberByHereticId(hereticId) + 1;
        }
        if (interrogationRepository.existsByHereticIdAndSessionNumber(hereticId, requestedSessionNumber)) {
            throw new ConflictException(
                    "Session number " + requestedSessionNumber + " already exists for heretic " + hereticId);
        }
        return requestedSessionNumber;
    }

    private int resolveSessionNumberForUpdate(
            Interrogation existing, Long newHereticId, Integer requestedSessionNumber) {
        boolean hereticChanged = !existing.getHeretic().getId().equals(newHereticId);
        if (requestedSessionNumber == null) {
            if (!hereticChanged) {
                return existing.getSessionNumber();
            }
            return interrogationRepository.findMaxSessionNumberByHereticId(newHereticId) + 1;
        }
        boolean sessionChanged = hereticChanged || !requestedSessionNumber.equals(existing.getSessionNumber());
        if (sessionChanged
                && interrogationRepository.existsByHereticIdAndSessionNumber(newHereticId, requestedSessionNumber)) {
            throw new ConflictException(
                    "Session number " + requestedSessionNumber + " already exists for heretic " + newHereticId);
        }
        return requestedSessionNumber;
    }

    private Heretic getHereticOrThrow(Long id) {
        return hereticRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Heretic not found: " + id));
    }

    private Inquisitor getInquisitorOrThrow(Long id) {
        return inquisitorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inquisitor not found: " + id));
    }

    private InterrogationRoom getRoomOrThrow(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interrogation room not found: " + id));
    }

    private Interrogation getInterrogationWithRelationsOrThrow(Long id) {
        return interrogationRepository.findWithRelationsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interrogation not found: " + id));
    }

    private static Specification<Interrogation> buildSpecification(
            Long hereticId, Long inquisitorId, Long roomId) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (hereticId != null) {
                predicates.add(cb.equal(root.get("heretic").get("id"), hereticId));
            }
            if (inquisitorId != null) {
                predicates.add(cb.equal(root.get("inquisitor").get("id"), inquisitorId));
            }
            if (roomId != null) {
                predicates.add(cb.equal(root.get("room").get("id"), roomId));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
