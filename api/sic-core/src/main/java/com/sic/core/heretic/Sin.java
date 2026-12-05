package com.sic.core.heretic;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA entity representing a cataloged heresy or sin type in the sins table.
 *
 * @brief Entity mapped 1:1 to the sins dictionary table.
 */
@Entity
@Table(name = "sins")
public class Sin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "heresy_type", nullable = false, unique = true, length = 100)
    private String heresyType;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity_level", nullable = false, length = 50)
    private SeverityLevel severityLevel;

    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * Default constructor required by JPA.
     *
     * @brief Create an empty Sin entity.
     */
    public Sin() {
    }

    /**
     * Creates a new cataloged sin entry.
     *
     * @brief Construct a Sin with type, severity, and optional description.
     * @param heresyType Unique name of the heresy type.
     * @param severityLevel Classification severity level.
     * @param description Optional free-text description.
     */
    public Sin(String heresyType, SeverityLevel severityLevel, String description) {
        this.heresyType = heresyType;
        this.severityLevel = severityLevel;
        this.description = description;
    }

    /**
     * Returns the primary key ID.
     *
     * @brief Get sin ID.
     * @return Database ID.
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the heresy type label.
     *
     * @brief Get heresy type name.
     * @return Heresy type string.
     */
    public String getHeresyType() {
        return heresyType;
    }

    /**
     * Updates the heresy type label.
     *
     * @brief Set heresy type name.
     * @param heresyType New heresy type string.
     */
    public void setHeresyType(String heresyType) {
        this.heresyType = heresyType;
    }

    /**
     * Returns the severity classification.
     *
     * @brief Get severity level.
     * @return SeverityLevel enum value.
     */
    public SeverityLevel getSeverityLevel() {
        return severityLevel;
    }

    /**
     * Updates the severity classification.
     *
     * @brief Set severity level.
     * @param severityLevel New SeverityLevel enum value.
     */
    public void setSeverityLevel(SeverityLevel severityLevel) {
        this.severityLevel = severityLevel;
    }

    /**
     * Returns the optional description.
     *
     * @brief Get sin description.
     * @return Description text or null.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Updates the optional description.
     *
     * @brief Set sin description.
     * @param description Description text.
     */
    public void setDescription(String description) {
        this.description = description;
    }
}
