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
 * JPA entity mapped 1:1 to the interrogation_rooms table.
 *
 * @brief Entity representing an interrogation chamber.
 */
@Entity
@Table(name = "interrogation_rooms")
public class InterrogationRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "room_number", nullable = false, unique = true, length = 50)
    private String roomNumber;

    @Column(name = "dungeon_level", nullable = false)
    private Integer dungeonLevel;

    @Column(nullable = false)
    private Integer capacity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private RoomStatus status = RoomStatus.AVAILABLE;

    /**
     * Default constructor required by JPA.
     *
     * @brief Create an empty InterrogationRoom entity.
     */
    public InterrogationRoom() {
    }

    /**
     * Ensures default room status is assigned prior to insert.
     *
     * @brief Default status to AVAILABLE before persisting.
     */
    @PrePersist
    protected void onCreate() {
        if (this.status == null) {
            this.status = RoomStatus.AVAILABLE;
        }
    }

    /**
     * Returns the primary key ID.
     *
     * @brief Get room ID.
     * @return Database ID.
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the unique room number label.
     *
     * @brief Get room number.
     * @return Room number string.
     */
    public String getRoomNumber() {
        return roomNumber;
    }

    /**
     * Updates the unique room number label.
     *
     * @brief Set room number.
     * @param roomNumber Room number string.
     */
    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    /**
     * Returns the dungeon floor/level.
     *
     * @brief Get dungeon level.
     * @return Dungeon level integer.
     */
    public Integer getDungeonLevel() {
        return dungeonLevel;
    }

    /**
     * Updates the dungeon floor/level.
     *
     * @brief Set dungeon level.
     * @param dungeonLevel Dungeon level integer.
     */
    public void setDungeonLevel(Integer dungeonLevel) {
        this.dungeonLevel = dungeonLevel;
    }

    /**
     * Returns the maximum room occupancy.
     *
     * @brief Get capacity.
     * @return Capacity integer (> 0).
     */
    public Integer getCapacity() {
        return capacity;
    }

    /**
     * Updates the maximum room occupancy.
     *
     * @brief Set capacity.
     * @param capacity Capacity integer (> 0).
     */
    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    /**
     * Returns the current room status.
     *
     * @brief Get room status.
     * @return RoomStatus enum value.
     */
    public RoomStatus getStatus() {
        return status;
    }

    /**
     * Updates the room status.
     *
     * @brief Set room status.
     * @param status RoomStatus enum value.
     */
    public void setStatus(RoomStatus status) {
        this.status = status;
    }
}
