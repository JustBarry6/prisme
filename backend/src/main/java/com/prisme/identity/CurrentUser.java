package com.prisme.identity;

import java.util.Set;
import java.util.UUID;

/**
 * The authenticated user of the current request, independent of the token format.
 */
public record CurrentUser(UUID id, String username, String displayName, Set<Role> roles) {

    public CurrentUser {
        roles = Set.copyOf(roles);
    }

    public boolean hasRole(Role role) {
        return roles.contains(role);
    }

    public boolean isHandler() {
        return hasRole(Role.HANDLER);
    }
}
