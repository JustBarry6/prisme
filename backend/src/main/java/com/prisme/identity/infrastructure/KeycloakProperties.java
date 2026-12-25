package com.prisme.identity.infrastructure;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Connection to the Keycloak admin REST API, used to read and manage user accounts.
 *
 * @param baseUrl Keycloak base URL reachable from the backend
 * @param realm realm that holds the platform users
 * @param clientRegistrationId OAuth2 client registration used for the client credentials grant
 * @param connectTimeout maximum time to establish a connection to Keycloak
 * @param readTimeout maximum time to wait for a response, so an unresponsive Keycloak never blocks requests
 */
@Validated
@ConfigurationProperties("app.identity.keycloak")
record KeycloakProperties(
        @NotBlank String baseUrl,
        @NotBlank String realm,
        @NotBlank String clientRegistrationId,
        @NotNull Duration connectTimeout,
        @NotNull Duration readTimeout) {}
