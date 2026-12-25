package com.prisme.identity.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withCreatedEntity;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.prisme.identity.Role;
import com.prisme.identity.application.NewUserAccount;
import com.prisme.shared.domain.BusinessRuleViolationException;
import java.net.URI;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.ResponseCreator;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

class KeycloakUserDirectoryTest {

    private static final String BASE = "http://keycloak/admin/realms/test";
    private static final NewUserAccount ACCOUNT =
            new NewUserAccount("new.user", "New", "User", "new@example.com", Role.HANDLER);

    private final UUID id = UUID.randomUUID();
    private final RestClient.Builder builder = RestClient.builder().baseUrl(BASE);
    private final MockRestServiceServer keycloak =
            MockRestServiceServer.bindTo(builder).build();
    private final KeycloakUserDirectory directory = new KeycloakUserDirectory(builder.build());

    @AfterEach
    void allRequestsWereSent() {
        keycloak.verify();
    }

    @Test
    void createsAnAccountWithATemporaryPasswordAndItsRole() {
        expectRole(Role.HANDLER);
        keycloak.expect(requestTo(BASE + "/users"))
                .andExpect(method(POST))
                .andExpect(content().json("""
                        {"username": "new.user", "enabled": true,
                         "credentials": [{"type": "password", "value": "secret", "temporary": true}]}"""))
                .andRespond(withCreatedEntity(URI.create(BASE + "/users/" + id)));
        keycloak.expect(requestTo(rolesOfUser()))
                .andExpect(method(POST))
                .andExpect(content().json("[{\"name\": \"HANDLER\"}]"))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        assertThat(directory.create(ACCOUNT, "secret")).isEqualTo(id);
    }

    @Test
    void removesANewAccountWhenItsRoleCannotBeAssigned() {
        expectRole(Role.HANDLER);
        keycloak.expect(requestTo(BASE + "/users")).andRespond(withCreatedEntity(URI.create(BASE + "/users/" + id)));
        keycloak.expect(requestTo(rolesOfUser())).andRespond(withServerError());
        keycloak.expect(requestTo(BASE + "/users/" + id))
                .andExpect(method(DELETE))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        assertThatThrownBy(() -> directory.create(ACCOUNT, "secret")).isInstanceOf(RestClientException.class);
    }

    @Test
    void reportsATakenUsernameAsBusinessRule() {
        expectRole(Role.HANDLER);
        keycloak.expect(requestTo(BASE + "/users")).andRespond(withStatus(HttpStatus.CONFLICT));

        assertThatThrownBy(() -> directory.create(ACCOUNT, "secret"))
                .isInstanceOfSatisfying(
                        BusinessRuleViolationException.class,
                        exception -> assertThat(exception.getCode()).isEqualTo("USER_ALREADY_EXISTS"));
    }

    @Test
    void replacesOnlyPlatformRoles() {
        expectRolesOfUser();
        expectRole(Role.SENIOR_HANDLER);
        keycloak.expect(requestTo(rolesOfUser()))
                .andExpect(method(POST))
                .andExpect(content().json("[{\"name\": \"SENIOR_HANDLER\"}]"))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));
        keycloak.expect(requestTo(rolesOfUser()))
                .andExpect(method(DELETE))
                .andExpect(content().json("[{\"id\": \"1\", \"name\": \"HANDLER\"}]"))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        directory.replaceRole(id, Role.SENIOR_HANDLER);
    }

    @Test
    void keepsTheProfileWhenAnAccountIsDisabled() {
        keycloak.expect(requestTo(BASE + "/users/" + id))
                .andExpect(method(GET))
                .andRespond(json("{\"username\": \"a\", \"email\": \"a@example.com\", \"enabled\": true}"));
        keycloak.expect(requestTo(BASE + "/users/" + id))
                .andExpect(method(PUT))
                .andExpect(content().json("{\"username\": \"a\", \"email\": \"a@example.com\", \"enabled\": false}"))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        directory.setEnabled(id, false);
    }

    @Test
    void doesNotFindTechnicalAccounts() {
        keycloak.expect(requestTo(BASE + "/users/" + id))
                .andRespond(json("{\"id\": \"" + id + "\", \"username\": \"service-account\", \"enabled\": true}"));
        keycloak.expect(requestTo(rolesOfUser()))
                .andRespond(json("[{\"id\": \"9\", \"name\": \"default-roles-test\"}]"));

        assertThat(directory.findPlatformUser(id)).isEmpty();
    }

    private String rolesOfUser() {
        return BASE + "/users/" + id + "/role-mappings/realm";
    }

    private void expectRole(Role role) {
        keycloak.expect(requestTo(BASE + "/roles/" + role))
                .andRespond(json("{\"id\": \"7\", \"name\": \"" + role + "\"}"));
    }

    private void expectRolesOfUser() {
        keycloak.expect(requestTo(rolesOfUser()))
                .andExpect(method(GET))
                .andRespond(json(
                        "[{\"id\": \"1\", \"name\": \"HANDLER\"}, {\"id\": \"9\", \"name\": \"default-roles-test\"}]"));
    }

    private static ResponseCreator json(String body) {
        return withSuccess(body, MediaType.APPLICATION_JSON);
    }
}
