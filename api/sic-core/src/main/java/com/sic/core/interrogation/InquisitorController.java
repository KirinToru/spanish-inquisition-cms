package com.sic.core.interrogation;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller managing presiding inquisitors.
 *
 * @brief Endpoints under /api/v1/inquisitors.
 */
@RestController
@RequestMapping("/api/v1/inquisitors")
@Tag(name = "Inquisitors", description = "Presiding inquisitor directory")
public class InquisitorController {

    private final InquisitorService inquisitorService;

    /**
     * Constructs the inquisitor controller.
     *
     * @brief Inject InquisitorService.
     * @param inquisitorService Business service for inquisitors.
     */
    public InquisitorController(InquisitorService inquisitorService) {
        this.inquisitorService = inquisitorService;
    }

    /**
     * Lists all inquisitors.
     *
     * @brief Handle GET /api/v1/inquisitors.
     * @return List of InquisitorResponse DTOs.
     */
    @Operation(summary = "List all inquisitors")
    @GetMapping
    public List<InquisitorResponse> getAllInquisitors() {
        return inquisitorService.findAll();
    }

    /**
     * Retrieves one inquisitor by ID.
     *
     * @brief Handle GET /api/v1/inquisitors/{id}.
     * @param id Inquisitor ID.
     * @return InquisitorResponse DTO.
     */
    @Operation(summary = "Get inquisitor by ID")
    @GetMapping("/{id}")
    public InquisitorResponse getInquisitorById(@PathVariable Long id) {
        return inquisitorService.findById(id);
    }

    /**
     * Creates a new inquisitor profile.
     *
     * @brief Handle POST /api/v1/inquisitors.
     * @param request Validated inquisitor payload.
     * @return Created InquisitorResponse DTO.
     */
    @Operation(summary = "Create inquisitor profile (ADMIN only)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InquisitorResponse createInquisitor(@Valid @RequestBody InquisitorRequest request) {
        return inquisitorService.create(request);
    }

    /**
     * Updates an existing inquisitor profile.
     *
     * @brief Handle PUT /api/v1/inquisitors/{id}.
     * @param id Target inquisitor ID.
     * @param request Validated inquisitor payload.
     * @return Updated InquisitorResponse DTO.
     */
    @Operation(summary = "Update inquisitor profile (ADMIN only)")
    @PutMapping("/{id}")
    public InquisitorResponse updateInquisitor(
            @PathVariable Long id, @Valid @RequestBody InquisitorRequest request) {
        return inquisitorService.update(id, request);
    }

    /**
     * Deletes an inquisitor profile.
     *
     * @brief Handle DELETE /api/v1/inquisitors/{id}.
     * @param id Target inquisitor ID.
     */
    @Operation(summary = "Delete inquisitor profile (ADMIN only)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteInquisitor(@PathVariable Long id) {
        inquisitorService.delete(id);
    }
}
