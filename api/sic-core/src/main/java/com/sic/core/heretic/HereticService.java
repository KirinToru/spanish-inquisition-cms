package com.sic.core.heretic;

import com.sic.common.exception.ResourceNotFoundException;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Business service managing heretic registration, sin linking, filtering, and verdicts.
 *
 * @brief Service implementing CRUD and filtering for the heretics and sins registry.
 */
@Service
public class HereticService {

    private final HereticRepository hereticRepository;
    private final SinRepository sinRepository;
    private final HereticSinRepository hereticSinRepository;

    /**
     * Constructs the heretic service.
     *
     * @brief Inject repositories for heretics, sins, and heretic-sin associations.
     * @param hereticRepository Repository for Heretic entities.
     * @param sinRepository Repository for Sin dictionary entities.
     * @param hereticSinRepository Repository for HereticSin join entities.
     */
    public HereticService(
            HereticRepository hereticRepository,
            SinRepository sinRepository,
            HereticSinRepository hereticSinRepository) {
        this.hereticRepository = hereticRepository;
        this.sinRepository = sinRepository;
        this.hereticSinRepository = hereticSinRepository;
    }

    /**
     * Registers a new heretic and automatically links or creates sins in one transaction.
     *
     * @brief Register a heretic dossier with optional auto-linked heresyType and sinIds.
     * @param request Validated heretic creation payload.
     * @return Flat HereticResponse DTO.
     */
    @Transactional
    public HereticResponse create(HereticRequest request) {
        Heretic heretic = new Heretic();
        applyFields(heretic, request);
        Heretic saved = hereticRepository.save(heretic);

        List<Sin> linkedSins = attachSins(saved, request.heresyType(), request.sinIds(), request.reportedBy());
        return HereticResponse.fromEntity(saved, formatHeresyTypes(linkedSins));
    }

    /**
     * Lists heretics with optional Criteria-based filtering by heresy type, verdict, baptism, or name search.
     *
     * @brief Retrieve filtered heretic dossiers as flat DTOs.
     * @param heresyType Optional case-insensitive filter matching linked Sin.heresyType.
     * @param verdict Optional case-insensitive filter matching verdict.
     * @param baptized Optional filter matching baptism state.
     * @param search Optional case-insensitive substring match against firstName or lastName.
     * @return List of matching HereticResponse DTOs.
     */
    @Transactional(readOnly = true)
    public List<HereticResponse> findAll(String heresyType, String verdict, Boolean baptized, String search) {
        Specification<Heretic> spec = buildSpecification(heresyType, verdict, baptized, search);
        List<Heretic> heretics = hereticRepository.findAll(spec, Sort.by(Sort.Direction.ASC, "id"));
        if (heretics.isEmpty()) {
            return List.of();
        }

        // Batch-load all associated sins in a single query to avoid N+1 lookups
        List<Long> hereticIds = heretics.stream().map(Heretic::getId).toList();
        Map<Long, List<Sin>> sinsByHereticId = new LinkedHashMap<>();
        for (HereticSin link : hereticSinRepository.findByHereticIdInOrderByIdAsc(hereticIds)) {
            sinsByHereticId
                    .computeIfAbsent(link.getHeretic().getId(), key -> new ArrayList<>())
                    .add(link.getSin());
        }

        return heretics.stream()
                .map(heretic -> HereticResponse.fromEntity(
                        heretic,
                        formatHeresyTypes(sinsByHereticId.getOrDefault(heretic.getId(), List.of()))))
                .toList();
    }

    /**
     * Retrieves a single heretic dossier by ID.
     *
     * @brief Find one heretic by ID or throw ResourceNotFoundException.
     * @param id Heretic database ID.
     * @return Flat HereticResponse DTO.
     */
    @Transactional(readOnly = true)
    public HereticResponse findById(Long id) {
        Heretic heretic = getHereticOrThrow(id);
        List<Sin> sins = hereticSinRepository.findByHereticIdOrderByIdAsc(id).stream()
                .map(HereticSin::getSin)
                .toList();
        return HereticResponse.fromEntity(heretic, formatHeresyTypes(sins));
    }

    /**
     * Updates an existing heretic dossier and replaces sin associations when supplied.
     *
     * @brief Full update of a heretic record.
     * @param id Target heretic ID.
     * @param request Validated updated payload.
     * @return Updated flat HereticResponse DTO.
     */
    @Transactional
    public HereticResponse update(Long id, HereticRequest request) {
        Heretic heretic = getHereticOrThrow(id);
        applyFields(heretic, request);
        Heretic saved = hereticRepository.save(heretic);

        List<Sin> linkedSins;
        if (request.heresyType() != null || request.sinIds() != null) {
            hereticSinRepository.deleteByHereticId(id);
            hereticSinRepository.flush();
            linkedSins = attachSins(saved, request.heresyType(), request.sinIds(), request.reportedBy());
        } else {
            linkedSins = hereticSinRepository.findByHereticIdOrderByIdAsc(id).stream()
                    .map(HereticSin::getSin)
                    .toList();
        }

        return HereticResponse.fromEntity(saved, formatHeresyTypes(linkedSins));
    }

    /**
     * Updates only the verdict (and optional status) of an existing heretic.
     *
     * @brief Patch a heretic's verdict.
     * @param id Target heretic ID.
     * @param request Validated verdict update payload.
     * @return Updated flat HereticResponse DTO.
     */
    @Transactional
    public HereticResponse updateVerdict(Long id, VerdictUpdateRequest request) {
        Heretic heretic = getHereticOrThrow(id);
        heretic.setVerdict(request.verdict().trim());
        if (request.status() != null) {
            heretic.setStatus(request.status());
        }
        Heretic saved = hereticRepository.save(heretic);
        List<Sin> sins = hereticSinRepository.findByHereticIdOrderByIdAsc(id).stream()
                .map(HereticSin::getSin)
                .toList();
        return HereticResponse.fromEntity(saved, formatHeresyTypes(sins));
    }

    /**
     * Deletes a heretic dossier by ID.
     *
     * @brief Delete a heretic record or throw 404 when missing.
     * @param id Target heretic ID.
     */
    @Transactional
    public void delete(Long id) {
        Heretic heretic = getHereticOrThrow(id);
        hereticRepository.delete(heretic);
    }

    private Heretic getHereticOrThrow(Long id) {
        return hereticRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Heretic not found: " + id));
    }

    private void applyFields(Heretic heretic, HereticRequest request) {
        heretic.setFirstName(request.firstName().trim());
        heretic.setLastName(request.lastName().trim());
        heretic.setAge(request.age());
        heretic.setBaptized(request.baptized());
        heretic.setAlias(trimToNull(request.alias()));
        heretic.setOriginPlace(trimToNull(request.originPlace()));
        heretic.setStatus(request.status() != null ? request.status() : HereticStatus.UNDER_INVESTIGATION);
        heretic.setVerdict(trimToNull(request.verdict()));
        if (request.registrationDate() != null) {
            heretic.setRegistrationDate(request.registrationDate());
        } else if (heretic.getRegistrationDate() == null) {
            heretic.setRegistrationDate(LocalDate.now());
        }
    }

    private List<Sin> attachSins(Heretic heretic, String heresyType, List<Long> sinIds, String reportedBy) {
        // Use LinkedHashMap to preserve order and prevent duplicate (heretic_id, sin_id) rows
        Map<Long, Sin> resolvedSins = new LinkedHashMap<>();

        if (heresyType != null && !heresyType.isBlank()) {
            String normalizedType = heresyType.trim();
            Sin sin = sinRepository.findByHeresyTypeIgnoreCase(normalizedType)
                    .orElseGet(() -> sinRepository.save(new Sin(normalizedType, SeverityLevel.MODERATE, null)));
            resolvedSins.put(sin.getId(), sin);
        }

        if (sinIds != null) {
            for (Long sinId : sinIds) {
                if (sinId == null || resolvedSins.containsKey(sinId)) {
                    continue;
                }
                Sin sin = sinRepository.findById(sinId)
                        .orElseThrow(() -> new ResourceNotFoundException("Sin not found: " + sinId));
                resolvedSins.put(sin.getId(), sin);
            }
        }

        String normalizedReporter = trimToNull(reportedBy);
        for (Sin sin : resolvedSins.values()) {
            hereticSinRepository.save(new HereticSin(heretic, sin, null, normalizedReporter));
        }
        return new ArrayList<>(resolvedSins.values());
    }

    private static Specification<Heretic> buildSpecification(
            String heresyType, String verdict, Boolean baptized, String search) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (heresyType != null && !heresyType.isBlank()) {
                // EXISTS subquery filters by linked Sin without duplicating Heretic rows
                Subquery<Long> sinSubquery = query.subquery(Long.class);
                Root<HereticSin> hsRoot = sinSubquery.from(HereticSin.class);
                Join<HereticSin, Sin> sinJoin = hsRoot.join("sin");
                String pattern = "%" + heresyType.trim().toLowerCase(Locale.ROOT) + "%";
                sinSubquery.select(cb.literal(1L))
                        .where(
                                cb.equal(hsRoot.get("heretic"), root),
                                cb.like(cb.lower(sinJoin.get("heresyType")), pattern)
                        );
                predicates.add(cb.exists(sinSubquery));
            }

            if (verdict != null && !verdict.isBlank()) {
                predicates.add(cb.equal(
                        cb.lower(root.get("verdict")),
                        verdict.trim().toLowerCase(Locale.ROOT)
                ));
            }

            if (baptized != null) {
                predicates.add(cb.equal(root.get("baptized"), baptized));
            }

            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("firstName")), pattern),
                        cb.like(cb.lower(root.get("lastName")), pattern)
                ));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static String formatHeresyTypes(List<Sin> sins) {
        return sins.stream()
                .map(Sin::getHeresyType)
                .collect(Collectors.joining(", "));
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
