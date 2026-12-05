package com.sic.core.interrogation;

import com.sic.core.heretic.Heretic;
import com.sic.core.inventory.InterrogationRoom;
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

import java.time.Instant;

/**
 * JPA entity mapped 1:1 to the interrogations table.
 *
 * @brief Entity representing a scheduled or completed interrogation session.
 */
@Entity
@Table(
        name = "interrogations",
        uniqueConstraints = @UniqueConstraint(columnNames = {"heretic_id", "session_number"})
)
public class Interrogation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "heretic_id", nullable = false)
    private Heretic heretic;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inquisitor_id", nullable = false)
    private Inquisitor inquisitor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private InterrogationRoom room;

    @Column(name = "session_number", nullable = false)
    private Integer sessionNumber;

    @Column(name = "start_time", nullable = false)
    private Instant startTime;

    @Column(name = "end_time")
    private Instant endTime;

    @Column(length = 255)
    private String methods;

    @Column(name = "confession_obtained", nullable = false)
    private boolean confessionObtained;

    @Column(length = 100)
    private String verdict;

    /**
     * Default constructor required by JPA.
     *
     * @brief Create an empty Interrogation entity.
     */
    public Interrogation() {
    }

    /**
     * Returns the primary key ID.
     *
     * @brief Get interrogation ID.
     * @return Database ID.
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the interrogated heretic.
     *
     * @brief Get linked heretic.
     * @return Heretic entity.
     */
    public Heretic getHeretic() {
        return heretic;
    }

    /**
     * Updates the interrogated heretic.
     *
     * @brief Set linked heretic.
     * @param heretic Heretic entity.
     */
    public void setHeretic(Heretic heretic) {
        this.heretic = heretic;
    }

    /**
     * Returns the presiding inquisitor.
     *
     * @brief Get linked inquisitor.
     * @return Inquisitor entity.
     */
    public Inquisitor getInquisitor() {
        return inquisitor;
    }

    /**
     * Updates the presiding inquisitor.
     *
     * @brief Set linked inquisitor.
     * @param inquisitor Inquisitor entity.
     */
    public void setInquisitor(Inquisitor inquisitor) {
        this.inquisitor = inquisitor;
    }

    /**
     * Returns the assigned interrogation room.
     *
     * @brief Get linked room.
     * @return InterrogationRoom entity.
     */
    public InterrogationRoom getRoom() {
        return room;
    }

    /**
     * Updates the assigned interrogation room.
     *
     * @brief Set linked room.
     * @param room InterrogationRoom entity.
     */
    public void setRoom(InterrogationRoom room) {
        this.room = room;
    }

    /**
     * Returns the sequential session number for the heretic.
     *
     * @brief Get session number.
     * @return Positive session number.
     */
    public Integer getSessionNumber() {
        return sessionNumber;
    }

    /**
     * Updates the sequential session number.
     *
     * @brief Set session number.
     * @param sessionNumber Positive session number.
     */
    public void setSessionNumber(Integer sessionNumber) {
        this.sessionNumber = sessionNumber;
    }

    /**
     * Returns the session start timestamp.
     *
     * @brief Get start time.
     * @return Start Instant (UTC).
     */
    public Instant getStartTime() {
        return startTime;
    }

    /**
     * Updates the session start timestamp.
     *
     * @brief Set start time.
     * @param startTime Start Instant (UTC).
     */
    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
    }

    /**
     * Returns the optional session end timestamp.
     *
     * @brief Get end time.
     * @return End Instant or null if open-ended.
     */
    public Instant getEndTime() {
        return endTime;
    }

    /**
     * Updates the optional session end timestamp.
     *
     * @brief Set end time.
     * @param endTime End Instant or null.
     */
    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }

    /**
     * Returns the interrogation methods description.
     *
     * @brief Get interrogation methods.
     * @return Methods string or null.
     */
    public String getMethods() {
        return methods;
    }

    /**
     * Updates the interrogation methods description.
     *
     * @brief Set interrogation methods.
     * @param methods Methods string.
     */
    public void setMethods(String methods) {
        this.methods = methods;
    }

    /**
     * Indicates whether a confession was obtained during the session.
     *
     * @brief Get confession flag.
     * @return True if confession was obtained.
     */
    public boolean isConfessionObtained() {
        return confessionObtained;
    }

    /**
     * Updates whether a confession was obtained.
     *
     * @brief Set confession flag.
     * @param confessionObtained Confession flag.
     */
    public void setConfessionObtained(boolean confessionObtained) {
        this.confessionObtained = confessionObtained;
    }

    /**
     * Returns the session outcome / verdict column value.
     *
     * @brief Get session verdict/outcome.
     * @return Verdict string or null.
     */
    public String getVerdict() {
        return verdict;
    }

    /**
     * Updates the session outcome / verdict column value.
     *
     * @brief Set session verdict/outcome.
     * @param verdict Verdict string.
     */
    public void setVerdict(String verdict) {
        this.verdict = verdict;
    }
}
