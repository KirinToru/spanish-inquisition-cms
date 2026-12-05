package com.sic.core.inventory;

import com.sic.common.exception.ConflictException;
import com.sic.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business service managing central inventory equipment items.
 *
 * @brief Service implementing CRUD for InventoryItem entities.
 */
@Service
public class InventoryItemService {

    private final InventoryItemRepository itemRepository;

    /**
     * Constructs the inventory item service.
     *
     * @brief Inject InventoryItemRepository.
     * @param itemRepository Repository for InventoryItem entities.
     */
    public InventoryItemService(InventoryItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    /**
     * Lists all inventory items ordered by ID.
     *
     * @brief Retrieve all central inventory items.
     * @return List of InventoryItemResponse DTOs.
     */
    @Transactional(readOnly = true)
    public List<InventoryItemResponse> findAll() {
        return itemRepository.findAllByOrderByIdAsc().stream()
                .map(InventoryItemResponse::fromEntity)
                .toList();
    }

    /**
     * Finds a single inventory item by ID.
     *
     * @brief Retrieve one InventoryItem by ID or throw 404.
     * @param id Item ID.
     * @return InventoryItemResponse DTO.
     */
    @Transactional(readOnly = true)
    public InventoryItemResponse findById(Long id) {
        return InventoryItemResponse.fromEntity(getItemOrThrow(id));
    }

    /**
     * Creates a new central inventory item while enforcing unique item names.
     *
     * @brief Create an InventoryItem.
     * @param request Validated item payload.
     * @return Created InventoryItemResponse DTO.
     */
    @Transactional
    public InventoryItemResponse create(InventoryItemRequest request) {
        String normalizedName = request.itemName().trim();
        if (itemRepository.findByItemNameIgnoreCase(normalizedName).isPresent()) {
            throw new ConflictException("Inventory item already exists: " + normalizedName);
        }
        InventoryItem item = new InventoryItem();
        applyFields(item, request, normalizedName);
        return InventoryItemResponse.fromEntity(itemRepository.save(item));
    }

    /**
     * Updates an existing inventory item.
     *
     * @brief Update an InventoryItem by ID.
     * @param id Target item ID.
     * @param request Validated item payload.
     * @return Updated InventoryItemResponse DTO.
     */
    @Transactional
    public InventoryItemResponse update(Long id, InventoryItemRequest request) {
        InventoryItem item = getItemOrThrow(id);
        String normalizedName = request.itemName().trim();
        itemRepository.findByItemNameIgnoreCase(normalizedName)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ConflictException("Inventory item already exists: " + normalizedName);
                });
        applyFields(item, request, normalizedName);
        return InventoryItemResponse.fromEntity(itemRepository.save(item));
    }

    /**
     * Deletes an inventory item by ID.
     *
     * @brief Delete an InventoryItem by ID or throw 404.
     * @param id Target item ID.
     */
    @Transactional
    public void delete(Long id) {
        InventoryItem item = getItemOrThrow(id);
        itemRepository.delete(item);
    }

    private InventoryItem getItemOrThrow(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory item not found: " + id));
    }

    private static void applyFields(
            InventoryItem item, InventoryItemRequest request, String normalizedName) {
        item.setItemName(normalizedName);
        item.setCategory(request.category().trim());
        item.setCondition(request.condition() != null ? request.condition() : ItemCondition.GOOD);
        item.setQuantity(request.quantity());
    }
}
