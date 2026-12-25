package com.prisme.workflow.domain;

import com.prisme.identity.CurrentUser;
import com.prisme.identity.Role;
import java.util.Set;
import java.util.UUID;

/**
 * The person who performs a workflow action.
 */
public record Actor(UUID id, String name, Set<Role> roles) {

    public Actor {
        roles = Set.copyOf(roles);
    }

    public static Actor from(CurrentUser user) {
        return new Actor(user.id(), user.displayName(), user.roles());
    }

    public boolean has(Role role) {
        return roles.contains(role);
    }
}
