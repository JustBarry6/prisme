package com.prisme.identity.application;

import java.util.UUID;

/**
 * A temporary password that is shown to the administrator once and never stored by the application. The user has to
 * replace it at the next login.
 */
public record IssuedPassword(UUID userId, String temporaryPassword) {

    /** Keeps the password out of logs. */
    @Override
    public String toString() {
        return "IssuedPassword[userId=" + userId + "]";
    }
}
