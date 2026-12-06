package com.sic.core.heretic;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing the cataloged sins / heresy types dictionary.
 *
 * @brief Endpoints under /api/v1/sins.
 */
@RestController
@RequestMapping("/api/v1/sins")
@Tag(name = "Sins", description = "Heresy types and sins catalog")
public class SinController {

    private final SinService sinService;

    /**
     * Constructs the sin controller.
     *
     * @brief Inject SinService.
     * @param sinService Business service for cataloged sins.
     */
    public SinController(SinService sinService) {
        this.sinService = sinService;
    }

    /**
     * Lists all cataloged sins and heresy types.
     *
     * @brief Handle GET /api/v1/sins.
     * @return List of SinResponse DTOs.
     */
    @Operation(summary = "List all cataloged heresy types")
    @GetMapping
    public List<SinResponse> getAllSins() {
        return sinService.findAll();
    }

    /**
     * Creates a new cataloged sin entry.
     *
     * @brief Handle POST /api/v1/sins.
     * @param request Validated sin creation payload.
     * @return Created SinResponse DTO.
     */
    @Operation(summary = "Create a cataloged heresy type")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SinResponse createSin(@Valid @RequestBody SinCreateRequest request) {
        return sinService.create(request);
    }
}
