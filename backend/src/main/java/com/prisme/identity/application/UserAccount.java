package com.prisme.identity.application;

import com.prisme.identity.Role;
import java.util.Set;
import java.util.UUID;

public record UserAccount(
        UUID id, String username, String firstName, String lastName, String email, boolean enabled, Set<Role> roles) {

    public UserAccount {
        roles = Set.copyOf(roles);
    }
}
