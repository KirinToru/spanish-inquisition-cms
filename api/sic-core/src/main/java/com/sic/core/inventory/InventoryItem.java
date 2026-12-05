package com.sic.core.inventory;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/**
 * JPA entity mapped 1:1 to the inventory_items table.
 *
 * @brief Entity representing an equipment or tool type in the central inventory.
 */
@Entity
@Table(name = "inventory_items")
public class InventoryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "item_name", nullable = false, unique = true, length = 150)
    private String itemName;

    @Column(nullable = false, length = 100)
    private String category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ItemCondition condition = ItemCondition.GOOD;

    @Column(nullable = false)
    private Integer quantity = 0;

    /**
     * Default constructor required by JPA.
     *
     * @brief Create an empty InventoryItem entity.
     */
    public InventoryItem() {
    }

    /**
     * Ensures default condition and quantity before insert.
     *
     * @brief Initialize default condition and stock quantity.
     */
    @PrePersist
    protected void onCreate() {
        if (this.condition == null) {
            this.condition = ItemCondition.GOOD;
        }
        if (this.quantity == null) {
            this.quantity = 0;
        }
    }

    /**
     * Returns the primary key ID.
     *
     * @brief Get item ID.
     * @return Database ID.
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the unique item name.
     *
     * @brief Get item name.
     * @return Item name string.
     */
    public String getItemName() {
        return itemName;
    }

    /**
     * Updates the unique item name.
     *
     * @brief Set item name.
     * @param itemName Item name string.
     */
    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    /**
     * Returns the equipment category.
     *
     * @brief Get category.
     * @return Category string.
     */
    public String getCategory() {
        return category;
    }

    /**
     * Updates the equipment category.
     *
     * @brief Set category.
     * @param category Category string.
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * Returns the equipment physical condition.
     *
     * @brief Get condition.
     * @return ItemCondition enum value.
     */
    public ItemCondition getCondition() {
        return condition;
    }

    /**
     * Updates the equipment physical condition.
     *
     * @brief Set condition.
     * @param condition ItemCondition enum value.
     */
    public void setCondition(ItemCondition condition) {
        this.condition = condition;
    }

    /**
     * Returns the total available stock quantity.
     *
     * @brief Get total quantity.
     * @return Non-negative stock count.
     */
    public Integer getQuantity() {
        return quantity;
    }

    /**
     * Updates the total available stock quantity.
     *
     * @brief Set total quantity.
     * @param quantity Non-negative stock count.
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
