package com.sic.core.heretic;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * JPA entity representing a registered heretic dossier in the heretics table.
 *
 * @brief Entity mapped 1:1 to the heretics table.
 */
@Entity
@Table(name = "heretics")
public class Heretic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(nullable = false)
    private Integer age;

    @Column(nullable = false)
    private boolean baptized;

    @Column(length = 100)
    private String alias;

    @Column(name = "origin_place", length = 150)
    private String originPlace;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private HereticStatus status = HereticStatus.UNDER_INVESTIGATION;

    @Column(length = 100)
    private String verdict;

    @Column(name = "registration_date", nullable = false)
    private LocalDate registrationDate;

    /**
     * Default constructor required by JPA.
     *
     * @brief Create an empty Heretic entity.
     */
    public Heretic() {
    }

    /**
     * Ensures default status and registration date are populated prior to insert.
     *
     * @brief Initialize default values before persisting.
     */
    @PrePersist
    protected void onCreate() {
        if (this.status == null) {
            this.status = HereticStatus.UNDER_INVESTIGATION;
        }
        if (this.registrationDate == null) {
            this.registrationDate = LocalDate.now();
        }
    }

    /**
     * Returns the primary key ID.
     *
     * @brief Get heretic ID.
     * @return Database ID.
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the first name.
     *
     * @brief Get heretic first name.
     * @return First name string.
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Updates the first name.
     *
     * @brief Set heretic first name.
     * @param firstName First name string.
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Returns the last name.
     *
     * @brief Get heretic last name.
     * @return Last name string.
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Updates the last name.
     *
     * @brief Set heretic last name.
     * @param lastName Last name string.
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Returns the heretic's age.
     *
     * @brief Get age.
     * @return Age in years.
     */
    public Integer getAge() {
        return age;
    }

    /**
     * Updates the heretic's age.
     *
     * @brief Set age.
     * @param age Age in years (0-150).
     */
    public void setAge(Integer age) {
        this.age = age;
    }

    /**
     * Indicates whether the heretic was baptized.
     *
     * @brief Get baptism flag.
     * @return True if baptized.
     */
    public boolean isBaptized() {
        return baptized;
    }

    /**
     * Updates whether the heretic was baptized.
     *
     * @brief Set baptism flag.
     * @param baptized Baptism boolean flag.
     */
    public void setBaptized(boolean baptized) {
        this.baptized = baptized;
    }

    /**
     * Returns the optional known alias.
     *
     * @brief Get alias.
     * @return Alias string or null.
     */
    public String getAlias() {
        return alias;
    }

    /**
     * Updates the optional alias.
     *
     * @brief Set alias.
     * @param alias Alias string.
     */
    public void setAlias(String alias) {
        this.alias = alias;
    }

    /**
     * Returns the place of origin.
     *
     * @brief Get place of origin.
     * @return Origin place string or null.
     */
    public String getOriginPlace() {
        return originPlace;
    }

    /**
     * Updates the place of origin.
     *
     * @brief Set place of origin.
     * @param originPlace Origin place string.
     */
    public void setOriginPlace(String originPlace) {
        this.originPlace = originPlace;
    }

    /**
     * Returns the current case status.
     *
     * @brief Get case status.
     * @return HereticStatus enum value.
     */
    public HereticStatus getStatus() {
        return status;
    }

    /**
     * Updates the case status.
     *
     * @brief Set case status.
     * @param status New HereticStatus enum value.
     */
    public void setStatus(HereticStatus status) {
        this.status = status;
    }

    /**
     * Returns the court verdict.
     *
     * @brief Get verdict.
     * @return Verdict string or null.
     */
    public String getVerdict() {
        return verdict;
    }

    /**
     * Updates the court verdict.
     *
     * @brief Set verdict.
     * @param verdict Verdict string.
     */
    public void setVerdict(String verdict) {
        this.verdict = verdict;
    }

    /**
     * Returns the registration date.
     *
     * @brief Get registration date.
     * @return LocalDate of registration.
     */
    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    /**
     * Updates the registration date.
     *
     * @brief Set registration date.
     * @param registrationDate LocalDate of registration.
     */
    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }
}
