package com.sic.auth.domain;

/**
 * Security roles assigned to authenticated accounts in the Spanish Inquisition CMS.
 *
 * @brief Application RBAC role enumeration matching users.role CHECK constraint.
 */
public enum Role {
    ROLE_ADMIN,
    ROLE_INQUISITOR,
    ROLE_SCRIBE
}
