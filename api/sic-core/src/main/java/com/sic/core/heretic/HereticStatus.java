package com.sic.core.heretic;

/**
 * Processing lifecycle status matching the CHECK constraint on the heretics table.
 *
 * @brief Case statuses for registered heretics.
 */
public enum HereticStatus {
    UNDER_INVESTIGATION,
    IMPRISONED,
    CONVICTED,
    ACQUITTED,
    EXECUTED
}
