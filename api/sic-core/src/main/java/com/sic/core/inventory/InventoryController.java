package com.sic.core.inventory;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing central equipment items and the aggregated flat room inventory view.
 *
 * @brief Endpoints under /api/v1/inventory and /api/v1/inventory/items.
 */
@RestController
@RequestMapping("/api/v1/inventory")
@Tag(name = "Inventory", description = "Equipment catalog and aggregated room availability")
public class InventoryController {

    private final RoomService roomService;
    private final InventoryItemService itemService;

    /**
     * Constructs the inventory controller.
     *
     * @brief Inject RoomService and InventoryItemService.
     * @param roomService Service providing aggregated room inventory queries.
     * @param itemService Service managing central inventory items.
     */
    public InventoryController(RoomService roomService, InventoryItemService itemService) {
        this.roomService = roomService;
        this.itemService = itemService;
    }

    /**
     * Returns an aggregated flat view of room inventory with optional room and availability filters.
     *
     * @brief Handle GET /api/v1/inventory.
     * @param roomId Optional room ID filter.
     * @param availableOnly Optional flag returning only available and usable items.
     * @return List of flat RoomInventoryResponse DTOs.
     */
    @Operation(summary = "Get aggregated room inventory with optional availability filter")
    @GetMapping
    public List<RoomInventoryResponse> getAggregatedInventory(
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) Boolean availableOnly) {
        return roomService.findInventory(roomId, availableOnly);
    }

    /**
     * Lists all central inventory items.
     *
     * @brief Handle GET /api/v1/inventory/items.
     * @return List of InventoryItemResponse DTOs.
     */
    @Operation(summary = "List all central inventory items")
    @GetMapping("/items")
    public List<InventoryItemResponse> getAllItems() {
        return itemService.findAll();
    }

    /**
     * Retrieves a single inventory item by ID.
     *
     * @brief Handle GET /api/v1/inventory/items/{id}.
     * @param id Item ID.
     * @return InventoryItemResponse DTO.
     */
    @Operation(summary = "Get inventory item by ID")
    @GetMapping("/items/{id}")
    public InventoryItemResponse getItemById(@PathVariable Long id) {
        return itemService.findById(id);
    }

    /**
     * Creates a new central inventory item.
     *
     * @brief Handle POST /api/v1/inventory/items.
     * @param request Validated item payload.
     * @return Created InventoryItemResponse DTO.
     */
    @Operation(summary = "Create an inventory item")
    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    public InventoryItemResponse createItem(@Valid @RequestBody InventoryItemRequest request) {
        return itemService.create(request);
    }

    /**
     * Updates an existing central inventory item.
     *
     * @brief Handle PUT /api/v1/inventory/items/{id}.
     * @param id Target item ID.
     * @param request Validated item payload.
     * @return Updated InventoryItemResponse DTO.
     */
    @Operation(summary = "Update an inventory item")
    @PutMapping("/items/{id}")
    public InventoryItemResponse updateItem(
            @PathVariable Long id, @Valid @RequestBody InventoryItemRequest request) {
        return itemService.update(id, request);
    }

    /**
     * Deletes a central inventory item.
     *
     * @brief Handle DELETE /api/v1/inventory/items/{id}.
     * @param id Target item ID.
     */
    @Operation(summary = "Delete an inventory item (ADMIN only)")
    @DeleteMapping("/items/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItem(@PathVariable Long id) {
        itemService.delete(id);
    }
}
