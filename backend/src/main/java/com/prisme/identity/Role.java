package com.prisme.identity;

import java.util.Arrays;
import java.util.Optional;

/**
 * Business roles of the platform. The names match the realm roles defined in Keycloak.
 */
public enum Role {
    CUSTOMER,
    HANDLER,
    SENIOR_HANDLER,
    ADMIN;

    public static final String AUTHORITY_PREFIX = "ROLE_";

    public String authority() {
        return AUTHORITY_PREFIX + name();
    }

    public static Optional<Role> fromAuthority(String authority) {
        return Arrays.stream(values())
                .filter(role -> role.authority().equals(authority))
                .findFirst();
    }
}
