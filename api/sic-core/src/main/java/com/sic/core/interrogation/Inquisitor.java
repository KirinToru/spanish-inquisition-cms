package com.sic.core.interrogation;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA entity mapped 1:1 to the inquisitors table.
 *
 * @brief Entity representing a presiding inquisitor optionally linked to a user account.
 */
@Entity
@Table(name = "inquisitors")
public class Inquisitor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", unique = true)
    private Long userId;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(nullable = false, length = 100)
    private String rank;

    @Column(length = 100)
    private String title;

    /**
     * Default constructor required by JPA.
     *
     * @brief Create an empty Inquisitor entity.
     */
    public Inquisitor() {
    }

    /**
     * Returns the primary key ID.
     *
     * @brief Get inquisitor ID.
     * @return Database ID.
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the optional linked user account ID.
     *
     * @brief Get linked user_id.
     * @return User ID or null.
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Updates the optional linked user account ID.
     *
     * @brief Set linked user_id.
     * @param userId User ID or null.
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * Returns the inquisitor's full name.
     *
     * @brief Get full name.
     * @return Full name string.
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Updates the inquisitor's full name.
     *
     * @brief Set full name.
     * @param fullName Full name string.
     */
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /**
     * Returns the inquisitor's rank.
     *
     * @brief Get rank.
     * @return Rank string.
     */
    public String getRank() {
        return rank;
    }

    /**
     * Updates the inquisitor's rank.
     *
     * @brief Set rank.
     * @param rank Rank string.
     */
    public void setRank(String rank) {
        this.rank = rank;
    }

    /**
     * Returns the optional honorific title.
     *
     * @brief Get title.
     * @return Title string or null.
     */
    public String getTitle() {
        return title;
    }

    /**
     * Updates the optional honorific title.
     *
     * @brief Set title.
     * @param title Title string.
     */
    public void setTitle(String title) {
        this.title = title;
    }
}
