package com.prisme.identity.infrastructure;

import com.prisme.identity.Role;
import com.prisme.identity.application.NewUserAccount;
import com.prisme.identity.application.UserAccount;
import com.prisme.identity.application.UserDirectory;
import com.prisme.shared.domain.BusinessRuleViolationException;
import java.net.URI;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Adapter to the Keycloak admin REST API. Users are read per platform role, which needs one request per role
 * instead of one request per user.
 */
@Component
class KeycloakUserDirectory implements UserDirectory {

    private static final ParameterizedTypeReference<List<KeycloakUser>> USER_LIST =
            new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<List<KeycloakRole>> ROLE_LIST =
            new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<Map<String, Object>> REPRESENTATION =
            new ParameterizedTypeReference<>() {};

    /** Keycloak returns only 100 users unless a limit is given. */
    private static final int MAX_USERS_PER_ROLE = 1000;

    private static final String USER = "/users/{id}";
    private static final String USER_ROLES = "/users/{id}/role-mappings/realm";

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
                    .uri("/roles/{role}/users?max={max}", role.name(), MAX_USERS_PER_ROLE)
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
                .map(user -> user.toAccount(rolesByUser.get(user.id())))
                .sorted(Comparator.comparing(UserAccount::username))
                .toList();
    }

    @Override
    public Optional<UserAccount> findPlatformUser(UUID id) {
        try {
            KeycloakUser user = restClient.get().uri(USER, id).retrieve().body(KeycloakUser.class);
            Set<Role> roles = EnumSet.noneOf(Role.class);
            platformRolesOf(id).forEach(role -> roles.add(Role.valueOf(role.name())));
            return roles.isEmpty() ? Optional.empty() : Optional.of(user.toAccount(roles));
        } catch (HttpClientErrorException.NotFound notFound) {
            return Optional.empty();
        }
    }

    @Override
    public UUID create(NewUserAccount account, String temporaryPassword) {
        // Read first: without a valid role no account must be created
        KeycloakRole role = findRole(account.role());
        UUID id = createUser(account, temporaryPassword);
        try {
            addRole(id, role);
        } catch (RestClientException failure) {
            // An account without a role would be invisible in the application and block its username
            restClient.delete().uri(USER, id).retrieve().toBodilessEntity();
            throw failure;
        }
        return id;
    }

    private UUID createUser(NewUserAccount account, String temporaryPassword) {
        Map<String, Object> representation = Map.of(
                "username", account.username(),
                "firstName", account.firstName(),
                "lastName", account.lastName(),
                "email", account.email(),
                "enabled", true,
                "credentials", List.of(temporaryCredential(temporaryPassword)));
        try {
            URI location = restClient
                    .post()
                    .uri("/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(representation)
                    .retrieve()
                    .toBodilessEntity()
                    .getHeaders()
                    .getLocation();
            String path = Objects.requireNonNull(location, "Keycloak returned no location")
                    .getPath();
            return UUID.fromString(path.substring(path.lastIndexOf('/') + 1));
        } catch (HttpClientErrorException.Conflict conflict) {
            throw new BusinessRuleViolationException(
                    "USER_ALREADY_EXISTS", "Un compte utilise déjà cet identifiant ou cette adresse e-mail.");
        }
    }

    @Override
    public void replaceRole(UUID id, Role role) {
        List<KeycloakRole> obsolete = platformRolesOf(id).stream()
                .filter(current -> !current.name().equals(role.name()))
                .toList();
        // The new role comes first, so a failure in between never leaves a user without any role
        addRole(id, findRole(role));
        if (!obsolete.isEmpty()) {
            restClient
                    .method(HttpMethod.DELETE)
                    .uri(USER_ROLES, id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(obsolete)
                    .retrieve()
                    .toBodilessEntity();
        }
    }

    @Override
    public void setEnabled(UUID id, boolean enabled) {
        // Keycloak replaces the profile of the user, so the complete representation is sent back
        Map<String, Object> representation =
                new HashMap<>(restClient.get().uri(USER, id).retrieve().requiredBody(REPRESENTATION));
        representation.put("enabled", enabled);
        restClient
                .put()
                .uri(USER, id)
                .contentType(MediaType.APPLICATION_JSON)
                .body(representation)
                .retrieve()
                .toBodilessEntity();
    }

    @Override
    public void setTemporaryPassword(UUID id, String temporaryPassword) {
        restClient
                .put()
                .uri(USER + "/reset-password", id)
                .contentType(MediaType.APPLICATION_JSON)
                .body(temporaryCredential(temporaryPassword))
                .retrieve()
                .toBodilessEntity();
    }

    @Override
    public void endSessions(UUID id) {
        restClient.post().uri(USER + "/logout", id).retrieve().toBodilessEntity();
    }

    private static Map<String, Object> temporaryCredential(String password) {
        return Map.of("type", "password", "value", password, "temporary", true);
    }

    private KeycloakRole findRole(Role role) {
        return restClient.get().uri("/roles/{role}", role.name()).retrieve().requiredBody(KeycloakRole.class);
    }

    private void addRole(UUID id, KeycloakRole role) {
        restClient
                .post()
                .uri(USER_ROLES, id)
                .contentType(MediaType.APPLICATION_JSON)
                .body(List.of(role))
                .retrieve()
                .toBodilessEntity();
    }

    /** Directly assigned platform roles; Keycloak also assigns technical default roles, which are ignored. */
    private List<KeycloakRole> platformRolesOf(UUID id) {
        Set<String> platformRoles = Arrays.stream(Role.values()).map(Role::name).collect(Collectors.toSet());
        return restClient.get().uri(USER_ROLES, id).retrieve().requiredBody(ROLE_LIST).stream()
                .filter(role -> platformRoles.contains(role.name()))
                .toList();
    }

    /** Subset of the Keycloak UserRepresentation used by this adapter. */
    record KeycloakUser(UUID id, String username, String firstName, String lastName, String email, boolean enabled) {

        UserAccount toAccount(Set<Role> roles) {
            return new UserAccount(id, username, firstName, lastName, email, enabled, roles);
        }
    }

    /** Subset of the Keycloak RoleRepresentation; id and name are enough to assign a role. */
    record KeycloakRole(String id, String name) {}
}
