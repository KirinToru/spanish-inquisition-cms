package com.sic.core.interrogation;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * JPA entity mapped 1:1 to the interrogation_records table.
 *
 * @brief Entity storing a scribe's protocol or transcript entry for an interrogation.
 */
@Entity
@Table(name = "interrogation_records")
public class InterrogationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "interrogation_id", nullable = false)
    private Interrogation interrogation;

    @Column(name = "scribe_user_id", nullable = false)
    private Long scribeUserId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String transcript;

    /**
     * Default constructor required by JPA.
     *
     * @brief Create an empty InterrogationRecord entity.
     */
    public InterrogationRecord() {
    }

    /**
     * Creates a new transcript record for an interrogation session.
     *
     * @brief Construct an InterrogationRecord.
     * @param interrogation Linked Interrogation entity.
     * @param scribeUserId Authenticated user ID of the recording scribe.
     * @param transcript Protocol text.
     */
    public InterrogationRecord(Interrogation interrogation, Long scribeUserId, String transcript) {
        this.interrogation = interrogation;
        this.scribeUserId = scribeUserId;
        this.transcript = transcript;
    }

    /**
     * Returns the primary key ID.
     *
     * @brief Get record ID.
     * @return Database ID.
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the linked interrogation session.
     *
     * @brief Get linked interrogation.
     * @return Interrogation entity.
     */
    public Interrogation getInterrogation() {
        return interrogation;
    }

    /**
     * Updates the linked interrogation session.
     *
     * @brief Set linked interrogation.
     * @param interrogation Interrogation entity.
     */
    public void setInterrogation(Interrogation interrogation) {
        this.interrogation = interrogation;
    }

    /**
     * Returns the recording scribe's user ID.
     *
     * @brief Get scribe user ID.
     * @return User ID.
     */
    public Long getScribeUserId() {
        return scribeUserId;
    }

    /**
     * Updates the recording scribe's user ID.
     *
     * @brief Set scribe user ID.
     * @param scribeUserId User ID.
     */
    public void setScribeUserId(Long scribeUserId) {
        this.scribeUserId = scribeUserId;
    }

    /**
     * Returns the protocol transcript body.
     *
     * @brief Get transcript text.
     * @return Transcript string.
     */
    public String getTranscript() {
        return transcript;
    }

    /**
     * Updates the protocol transcript body.
     *
     * @brief Set transcript text.
     * @param transcript Transcript string.
     */
    public void setTranscript(String transcript) {
        this.transcript = transcript;
    }
}
