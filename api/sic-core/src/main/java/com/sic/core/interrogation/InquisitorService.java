package com.sic.core.interrogation;

import com.sic.common.exception.ConflictException;
import com.sic.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business service managing presiding inquisitor profiles.
 *
 * @brief Service implementing CRUD for Inquisitor entities.
 */
@Service
public class InquisitorService {

    private final InquisitorRepository inquisitorRepository;

    /**
     * Constructs the inquisitor service.
     *
     * @brief Inject InquisitorRepository.
     * @param inquisitorRepository Repository for Inquisitor entities.
     */
    public InquisitorService(InquisitorRepository inquisitorRepository) {
        this.inquisitorRepository = inquisitorRepository;
    }

    /**
     * Lists all inquisitors ordered by ID.
     *
     * @brief Fetch all inquisitors.
     * @return List of InquisitorResponse DTOs.
     */
    @Transactional(readOnly = true)
    public List<InquisitorResponse> findAll() {
        return inquisitorRepository.findAllByOrderByIdAsc().stream()
                .map(InquisitorResponse::fromEntity)
                .toList();
    }

    /**
     * Finds a single inquisitor by ID.
     *
     * @brief Retrieve one inquisitor by ID or throw 404.
     * @param id Inquisitor ID.
     * @return InquisitorResponse DTO.
     */
    @Transactional(readOnly = true)
    public InquisitorResponse findById(Long id) {
        return InquisitorResponse.fromEntity(getInquisitorOrThrow(id));
    }

    /**
     * Creates a new inquisitor profile while checking optional userId uniqueness.
     *
     * @brief Create an Inquisitor.
     * @param request Validated inquisitor payload.
     * @return Created InquisitorResponse DTO.
     */
    @Transactional
    public InquisitorResponse create(InquisitorRequest request) {
        if (request.userId() != null && inquisitorRepository.findByUserId(request.userId()).isPresent()) {
            throw new ConflictException("User is already linked to another inquisitor: " + request.userId());
        }
        Inquisitor inquisitor = new Inquisitor();
        applyFields(inquisitor, request);
        return InquisitorResponse.fromEntity(inquisitorRepository.save(inquisitor));
    }

    /**
     * Updates an existing inquisitor profile.
     *
     * @brief Update an Inquisitor by ID.
     * @param id Target inquisitor ID.
     * @param request Validated inquisitor payload.
     * @return Updated InquisitorResponse DTO.
     */
    @Transactional
    public InquisitorResponse update(Long id, InquisitorRequest request) {
        Inquisitor inquisitor = getInquisitorOrThrow(id);
        if (request.userId() != null) {
            inquisitorRepository.findByUserId(request.userId())
                    .filter(existing -> !existing.getId().equals(id))
                    .ifPresent(existing -> {
                        throw new ConflictException(
                                "User is already linked to another inquisitor: " + request.userId());
                    });
        }
        applyFields(inquisitor, request);
        return InquisitorResponse.fromEntity(inquisitorRepository.save(inquisitor));
    }

    /**
     * Deletes an inquisitor by ID.
     *
     * @brief Delete an Inquisitor by ID or throw 404.
     * @param id Target inquisitor ID.
     */
    @Transactional
    public void delete(Long id) {
        Inquisitor inquisitor = getInquisitorOrThrow(id);
        inquisitorRepository.delete(inquisitor);
    }

    private Inquisitor getInquisitorOrThrow(Long id) {
        return inquisitorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inquisitor not found: " + id));
    }

    private static void applyFields(Inquisitor inquisitor, InquisitorRequest request) {
        inquisitor.setUserId(request.userId());
        inquisitor.setFullName(request.fullName().trim());
        inquisitor.setRank(request.rank().trim());
        inquisitor.setTitle(request.title() == null || request.title().isBlank() ? null : request.title().trim());
    }
}
