package com.sic.core.heretic;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for heretic registration, sin registry listing, filtering, and verdict updates.
 *
 * @brief Endpoints under /api/v1/heretics.
 */
@RestController
@RequestMapping("/api/v1/heretics")
@Tag(name = "Heretics", description = "Heretic registration, sins registry filtering, and verdicts")
public class HereticController {

    private final HereticService hereticService;

    /**
     * Constructs the heretic controller.
     *
     * @brief Inject HereticService.
     * @param hereticService Business service for heretic dossiers.
     */
    public HereticController(HereticService hereticService) {
        this.hereticService = hereticService;
    }

    /**
     * Registers a new heretic dossier.
     *
     * @brief Handle POST /api/v1/heretics.
     * @param request Validated heretic payload.
     * @return Created flat HereticResponse DTO.
     */
    @Operation(summary = "Register a heretic dossier with optional auto-linked heresyType")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HereticResponse createHeretic(@Valid @RequestBody HereticRequest request) {
        return hereticService.create(request);
    }

    /**
     * Retrieves all heretic dossiers matching optional filter criteria.
     *
     * @brief Handle GET /api/v1/heretics with optional query filters.
     * @param heresyType Optional heresy type filter.
     * @param verdict Optional verdict filter.
     * @param baptized Optional baptism state filter.
     * @param search Optional first/last name search term.
     * @return List of matching flat HereticResponse DTOs.
     */
    @Operation(summary = "List and filter registered heretics")
    @GetMapping
    public List<HereticResponse> getHeretics(
            @RequestParam(required = false) String heresyType,
            @RequestParam(required = false) String verdict,
            @RequestParam(required = false) Boolean baptized,
            @RequestParam(required = false) String search) {
        return hereticService.findAll(heresyType, verdict, baptized, search);
    }

    /**
     * Retrieves a single heretic dossier by ID.
     *
     * @brief Handle GET /api/v1/heretics/{id}.
     * @param id Heretic database ID.
     * @return Flat HereticResponse DTO.
     */
    @Operation(summary = "Get a single heretic dossier by ID")
    @GetMapping("/{id}")
    public HereticResponse getHereticById(@PathVariable Long id) {
        return hereticService.findById(id);
    }

    /**
     * Replaces an existing heretic dossier.
     *
     * @brief Handle PUT /api/v1/heretics/{id}.
     * @param id Target heretic ID.
     * @param request Validated heretic payload.
     * @return Updated flat HereticResponse DTO.
     */
    @Operation(summary = "Update a heretic dossier")
    @PutMapping("/{id}")
    public HereticResponse updateHeretic(@PathVariable Long id, @Valid @RequestBody HereticRequest request) {
        return hereticService.update(id, request);
    }

    /**
     * Updates the verdict on an existing heretic dossier.
     *
     * @brief Handle PATCH /api/v1/heretics/{id}/verdict.
     * @param id Target heretic ID.
     * @param request Validated verdict update payload.
     * @return Updated flat HereticResponse DTO.
     */
    @Operation(summary = "Update a heretic verdict")
    @PatchMapping("/{id}/verdict")
    public HereticResponse updateVerdict(
            @PathVariable Long id, @Valid @RequestBody VerdictUpdateRequest request) {
        return hereticService.updateVerdict(id, request);
    }

    /**
     * Removes a heretic dossier by ID.
     *
     * @brief Handle DELETE /api/v1/heretics/{id}.
     * @param id Target heretic ID.
     */
    @Operation(summary = "Delete a heretic dossier (ADMIN only)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteHeretic(@PathVariable Long id) {
        hereticService.delete(id);
    }
}
