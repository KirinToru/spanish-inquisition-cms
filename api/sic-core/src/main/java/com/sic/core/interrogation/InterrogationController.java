package com.sic.core.interrogation;

import com.sic.common.security.AuthenticatedAccount;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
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
 * REST controller managing interrogation sessions and their protocol transcript records.
 *
 * @brief Endpoints under /api/v1/interrogations.
 */
@RestController
@RequestMapping("/api/v1/interrogations")
@Tag(name = "Interrogations", description = "Interrogation scheduling, collision checks, and scribe transcripts")
public class InterrogationController {

    private final InterrogationService interrogationService;

    /**
     * Constructs the interrogation controller.
     *
     * @brief Inject InterrogationService.
     * @param interrogationService Business service for interrogations and transcript records.
     */
    public InterrogationController(InterrogationService interrogationService) {
        this.interrogationService = interrogationService;
    }

    /**
     * Schedules a new interrogation session and optionally records an initial transcript.
     *
     * @brief Handle POST /api/v1/interrogations.
     * @param request Validated interrogation payload.
     * @param currentUser Authenticated user principal.
     * @return Created flat InterrogationResponse DTO.
     */
    @Operation(summary = "Schedule an interrogation session")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InterrogationResponse createInterrogation(
            @Valid @RequestBody InterrogationRequest request,
            @AuthenticationPrincipal AuthenticatedAccount currentUser) {
        Long userId = currentUser != null ? currentUser.getId() : null;
        return interrogationService.create(request, userId);
    }

    /**
     * Lists interrogations with optional filters by heretic, inquisitor, or room ID.
     *
     * @brief Handle GET /api/v1/interrogations.
     * @param hereticId Optional heretic ID filter.
     * @param inquisitorId Optional inquisitor ID filter.
     * @param roomId Optional room ID filter.
     * @return List of flat InterrogationResponse DTOs.
     */
    @Operation(summary = "List interrogations with optional filters")
    @GetMapping
    public List<InterrogationResponse> getInterrogations(
            @RequestParam(required = false) Long hereticId,
            @RequestParam(required = false) Long inquisitorId,
            @RequestParam(required = false) Long roomId) {
        return interrogationService.findAll(hereticId, inquisitorId, roomId);
    }

    /**
     * Retrieves one interrogation session by ID.
     *
     * @brief Handle GET /api/v1/interrogations/{id}.
     * @param id Interrogation ID.
     * @return Flat InterrogationResponse DTO.
     */
    @Operation(summary = "Get interrogation details and latest transcript")
    @GetMapping("/{id}")
    public InterrogationResponse getInterrogationById(@PathVariable Long id) {
        return interrogationService.findById(id);
    }

    /**
     * Updates an existing interrogation session.
     *
     * @brief Handle PUT /api/v1/interrogations/{id}.
     * @param id Target interrogation ID.
     * @param request Validated interrogation payload.
     * @param currentUser Authenticated user principal.
     * @return Updated flat InterrogationResponse DTO.
     */
    @Operation(summary = "Update an interrogation session")
    @PutMapping("/{id}")
    public InterrogationResponse updateInterrogation(
            @PathVariable Long id,
            @Valid @RequestBody InterrogationRequest request,
            @AuthenticationPrincipal AuthenticatedAccount currentUser) {
        Long userId = currentUser != null ? currentUser.getId() : null;
        return interrogationService.update(id, request, userId);
    }

    /**
     * Deletes an interrogation session.
     *
     * @brief Handle DELETE /api/v1/interrogations/{id}.
     * @param id Target interrogation ID.
     */
    @Operation(summary = "Delete an interrogation session (ADMIN only)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteInterrogation(@PathVariable Long id) {
        interrogationService.delete(id);
    }

    /**
     * Lists protocol transcript records for an interrogation session.
     *
     * @brief Handle GET /api/v1/interrogations/{id}/records.
     * @param id Interrogation ID.
     * @return Ordered list of InterrogationRecordResponse DTOs.
     */
    @Operation(summary = "List protocol transcript records for an interrogation")
    @GetMapping("/{id}/records")
    public List<InterrogationRecordResponse> getRecords(@PathVariable Long id) {
        return interrogationService.findRecords(id);
    }

    /**
     * Appends a new protocol transcript recorded by the authenticated user.
     *
     * @brief Handle POST /api/v1/interrogations/{id}/records.
     * @param id Target interrogation ID.
     * @param request Validated transcript payload.
     * @param currentUser Authenticated user principal (scribe, inquisitor, or admin).
     * @return Created InterrogationRecordResponse DTO.
     */
    @Operation(summary = "Append a protocol transcript record (ADMIN, INQUISITOR, SCRIBE)")
    @PostMapping("/{id}/records")
    @ResponseStatus(HttpStatus.CREATED)
    public InterrogationRecordResponse addRecord(
            @PathVariable Long id,
            @Valid @RequestBody InterrogationRecordRequest request,
            @AuthenticationPrincipal AuthenticatedAccount currentUser) {
        return interrogationService.addRecord(id, request, currentUser.getId());
    }
}
