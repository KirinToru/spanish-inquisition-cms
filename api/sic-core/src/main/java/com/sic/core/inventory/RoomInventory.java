package com.sic.core.inventory;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

/**
 * JPA entity mapped 1:1 to the room_inventory association table.
 *
 * @brief Entity representing assignment of an InventoryItem to an InterrogationRoom.
 */
@Entity
@Table(
        name = "room_inventory",
        uniqueConstraints = @UniqueConstraint(columnNames = {"room_id", "item_id"})
)
public class RoomInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private InterrogationRoom room;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private InventoryItem item;

    @Column(name = "quantity_assigned", nullable = false)
    private Integer quantityAssigned;

    @Column(name = "last_inspected")
    private LocalDate lastInspected;

    /**
     * Default constructor required by JPA.
     *
     * @brief Create an empty RoomInventory entity.
     */
    public RoomInventory() {
    }

    /**
     * Creates a new room-to-item inventory assignment.
     *
     * @brief Construct a RoomInventory association.
     * @param room Target InterrogationRoom entity.
     * @param item Assigned InventoryItem entity.
     * @param quantityAssigned Positive number of assigned items.
     * @param lastInspected Optional last inspection date.
     */
    public RoomInventory(
            InterrogationRoom room,
            InventoryItem item,
            Integer quantityAssigned,
            LocalDate lastInspected) {
        this.room = room;
        this.item = item;
        this.quantityAssigned = quantityAssigned;
        this.lastInspected = lastInspected;
    }

    /**
     * Returns the primary key ID.
     *
     * @brief Get assignment ID.
     * @return Database ID.
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the assigned room.
     *
     * @brief Get room entity.
     * @return InterrogationRoom entity.
     */
    public InterrogationRoom getRoom() {
        return room;
    }

    /**
     * Updates the assigned room.
     *
     * @brief Set room entity.
     * @param room InterrogationRoom entity.
     */
    public void setRoom(InterrogationRoom room) {
        this.room = room;
    }

    /**
     * Returns the assigned inventory item.
     *
     * @brief Get item entity.
     * @return InventoryItem entity.
     */
    public InventoryItem getItem() {
        return item;
    }

    /**
     * Updates the assigned inventory item.
     *
     * @brief Set item entity.
     * @param item InventoryItem entity.
     */
    public void setItem(InventoryItem item) {
        this.item = item;
    }

    /**
     * Returns the quantity assigned to the room.
     *
     * @brief Get assigned quantity.
     * @return Positive assigned item count.
     */
    public Integer getQuantityAssigned() {
        return quantityAssigned;
    }

    /**
     * Updates the quantity assigned to the room.
     *
     * @brief Set assigned quantity.
     * @param quantityAssigned Positive assigned item count.
     */
    public void setQuantityAssigned(Integer quantityAssigned) {
        this.quantityAssigned = quantityAssigned;
    }

    /**
     * Returns the last inspection date.
     *
     * @brief Get last inspected date.
     * @return LocalDate or null.
     */
    public LocalDate getLastInspected() {
        return lastInspected;
    }

    /**
     * Updates the last inspection date.
     *
     * @brief Set last inspected date.
     * @param lastInspected LocalDate of last inspection.
     */
    public void setLastInspected(LocalDate lastInspected) {
        this.lastInspected = lastInspected;
    }
}
