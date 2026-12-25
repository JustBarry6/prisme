package com.prisme.identity.infrastructure;

import com.prisme.identity.Role;
import com.prisme.identity.application.UserAccount;
import com.prisme.identity.application.UserDirectory;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Adapter to the Keycloak admin REST API. Users are read per platform role, which needs one request per role
 * instead of one request per user.
 */
@Component
class KeycloakUserDirectory implements UserDirectory {

    private static final ParameterizedTypeReference<List<KeycloakUser>> USER_LIST =
            new ParameterizedTypeReference<>() {};

    private final RestClient restClient;

    KeycloakUserDirectory(@Qualifier("keycloakAdminRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public List<UserAccount> findAllPlatformUsers() {
        Map<UUID, KeycloakUser> users = new LinkedHashMap<>();
        Map<UUID, Set<Role>> rolesByUser = new LinkedHashMap<>();
        for (Role role : Role.values()) {
            List<KeycloakUser> members = restClient
                    .get()
                    .uri("/roles/{role}/users", role.name())
                    .retrieve()
                    .body(USER_LIST);
            if (members == null) {
                continue;
            }
            for (KeycloakUser member : members) {
                users.putIfAbsent(member.id(), member);
                rolesByUser
                        .computeIfAbsent(member.id(), id -> EnumSet.noneOf(Role.class))
                        .add(role);
            }
        }
        return users.values().stream()
                .map(user -> new UserAccount(
                        user.id(),
                        user.username(),
                        user.firstName(),
                        user.lastName(),
                        user.email(),
                        user.enabled(),
                        rolesByUser.get(user.id())))
                .sorted(Comparator.comparing(UserAccount::username))
                .toList();
    }

    /** Subset of the Keycloak UserRepresentation used by this adapter. */
    record KeycloakUser(UUID id, String username, String firstName, String lastName, String email, boolean enabled) {}
}
