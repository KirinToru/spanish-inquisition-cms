package com.sic.core.inventory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data repository for central equipment items.
 *
 * @brief Repository for InventoryItem entities.
 */
public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {

    /**
     * Looks up an inventory item by unique item name ignoring case.
     *
     * @brief Case-insensitive lookup by item name.
     * @param itemName Equipment item name.
     * @return Optional matching InventoryItem.
     */
    Optional<InventoryItem> findByItemNameIgnoreCase(String itemName);

    /**
     * Lists all inventory items ordered by ID ascending.
     *
     * @brief Fetch all inventory items ordered by ID.
     * @return Ordered list of items.
     */
    List<InventoryItem> findAllByOrderByIdAsc();
}
