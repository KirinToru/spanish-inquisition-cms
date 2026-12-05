package com.sic.common.security;

/**
 * Minimal read-only contract exposing the authenticated user's identity across backend modules.
 *
 * @brief Module-agnostic principal abstraction decoupling sic-core from sic-auth entities.
 */
public interface AuthenticatedAccount {

    /**
     * Returns the persistent identifier of the authenticated account.
     *
     * @brief Get authenticated account ID.
     * @return User primary key ID.
     */
    Long getId();

    /**
     * Returns the unique login name of the authenticated account.
     *
     * @brief Get authenticated username.
     * @return Account username.
     */
    String getUsername();
}
