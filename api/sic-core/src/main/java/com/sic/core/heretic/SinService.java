package com.sic.core.heretic;

import com.sic.common.exception.ConflictException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business service managing the sins / heresy types dictionary.
 *
 * @brief Service handling listing and creation of cataloged sins.
 */
@Service
public class SinService {

    private final SinRepository sinRepository;

    /**
     * Constructs the sin service.
     *
     * @brief Inject SinRepository.
     * @param sinRepository Repository for Sin entities.
     */
    public SinService(SinRepository sinRepository) {
        this.sinRepository = sinRepository;
    }

    /**
     * Returns all cataloged sins ordered by ID.
     *
     * @brief Fetch all sins from the dictionary.
     * @return List of SinResponse DTOs.
     */
    @Transactional(readOnly = true)
    public List<SinResponse> findAll() {
        return sinRepository.findAllByOrderByIdAsc().stream()
                .map(SinResponse::fromEntity)
                .toList();
    }

    /**
     * Creates a new sin entry while rejecting case-insensitive duplicate heresy types.
     *
     * @brief Create a cataloged Sin entry.
     * @param request Validated sin creation payload.
     * @return Created SinResponse DTO.
     */
    @Transactional
    public SinResponse create(SinCreateRequest request) {
        String normalizedType = request.heresyType().trim();
        if (sinRepository.findByHeresyTypeIgnoreCase(normalizedType).isPresent()) {
            throw new ConflictException("Heresy type already exists: " + normalizedType);
        }
        SeverityLevel severity = request.severityLevel() != null
                ? request.severityLevel()
                : SeverityLevel.MODERATE;
        Sin saved = sinRepository.save(new Sin(normalizedType, severity, request.description()));
        return SinResponse.fromEntity(saved);
    }
}
