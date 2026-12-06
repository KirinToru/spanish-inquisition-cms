package com.sic.core.heretic;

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
 * JPA join entity linking a registered heretic to a cataloged sin in the heretic_sins table.
 *
 * @brief Entity mapped 1:1 to the heretic_sins association table.
 */
@Entity
@Table(
        name = "heretic_sins",
        uniqueConstraints = @UniqueConstraint(columnNames = {"heretic_id", "sin_id"})
)
public class HereticSin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "heretic_id", nullable = false)
    private Heretic heretic;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sin_id", nullable = false)
    private Sin sin;

    @Column(name = "date_confessed")
    private LocalDate dateConfessed;

    @Column(name = "reported_by", length = 150)
    private String reportedBy;

    /**
     * Default constructor required by JPA.
     *
     * @brief Create an empty HereticSin entity.
     */
    public HereticSin() {
    }

    /**
     * Creates a new heretic-to-sin link.
     *
     * @brief Construct a HereticSin association.
     * @param heretic Linked Heretic entity.
     * @param sin Linked Sin entity.
     * @param dateConfessed Optional date of confession.
     * @param reportedBy Optional reporter name.
     */
    public HereticSin(Heretic heretic, Sin sin, LocalDate dateConfessed, String reportedBy) {
        this.heretic = heretic;
        this.sin = sin;
        this.dateConfessed = dateConfessed;
        this.reportedBy = reportedBy;
    }

    /**
     * Returns the primary key ID.
     *
     * @brief Get link ID.
     * @return Database ID.
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the associated heretic.
     *
     * @brief Get linked heretic.
     * @return Heretic entity.
     */
    public Heretic getHeretic() {
        return heretic;
    }

    /**
     * Updates the associated heretic.
     *
     * @brief Set linked heretic.
     * @param heretic Heretic entity.
     */
    public void setHeretic(Heretic heretic) {
        this.heretic = heretic;
    }

    /**
     * Returns the associated sin.
     *
     * @brief Get linked sin.
     * @return Sin entity.
     */
    public Sin getSin() {
        return sin;
    }

    /**
     * Updates the associated sin.
     *
     * @brief Set linked sin.
     * @param sin Sin entity.
     */
    public void setSin(Sin sin) {
        this.sin = sin;
    }

    /**
     * Returns the optional confession date.
     *
     * @brief Get date confessed.
     * @return LocalDate or null.
     */
    public LocalDate getDateConfessed() {
        return dateConfessed;
    }

    /**
     * Updates the confession date.
     *
     * @brief Set date confessed.
     * @param dateConfessed LocalDate of confession.
     */
    public void setDateConfessed(LocalDate dateConfessed) {
        this.dateConfessed = dateConfessed;
    }

    /**
     * Returns the optional reporter identifier.
     *
     * @brief Get reported-by string.
     * @return Reporter name or null.
     */
    public String getReportedBy() {
        return reportedBy;
    }

    /**
     * Updates the reporter identifier.
     *
     * @brief Set reported-by string.
     * @param reportedBy Reporter name.
     */
    public void setReportedBy(String reportedBy) {
        this.reportedBy = reportedBy;
    }
}
