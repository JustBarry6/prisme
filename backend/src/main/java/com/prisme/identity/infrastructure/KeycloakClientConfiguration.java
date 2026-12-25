package com.prisme.identity.infrastructure;

import java.net.http.HttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.http.converter.FormHttpMessageConverter;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.endpoint.RestClientClientCredentialsTokenResponseClient;
import org.springframework.security.oauth2.client.http.OAuth2ErrorResponseErrorHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.http.converter.OAuth2AccessTokenResponseHttpMessageConverter;
import org.springframework.web.client.RestClient;

/**
 * HTTP client for the Keycloak admin API. Every request carries an access token obtained with the client credentials
 * grant; tokens are cached by the authorized client manager until they expire. Both the token request and the admin
 * API calls use bounded timeouts, so an unresponsive Keycloak fails fast instead of blocking request threads.
 */
@Configuration(proxyBeanMethods = false)
class KeycloakClientConfiguration {

    private static final String SERVICE_PRINCIPAL = "prisme-backend";

    /** Not a bean on purpose: other HTTP clients (for example the language model) need different timeouts. */
    private static ClientHttpRequestFactory keycloakRequestFactory(KeycloakProperties properties) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(properties.connectTimeout())
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(properties.readTimeout());
        return requestFactory;
    }

    @Bean
    OAuth2AuthorizedClientManager keycloakAuthorizedClientManager(
            ClientRegistrationRepository clientRegistrations,
            OAuth2AuthorizedClientService authorizedClients,
            KeycloakProperties properties) {
        // Same setup as Spring Security's default token client, plus the timeouts of the request factory
        RestClient tokenRestClient = RestClient.builder()
                .requestFactory(keycloakRequestFactory(properties))
                .messageConverters(converters -> {
                    converters.clear();
                    converters.add(new FormHttpMessageConverter());
                    converters.add(new OAuth2AccessTokenResponseHttpMessageConverter());
                })
                .defaultStatusHandler(new OAuth2ErrorResponseErrorHandler())
                .build();
        var tokenResponseClient = new RestClientClientCredentialsTokenResponseClient();
        tokenResponseClient.setRestClient(tokenRestClient);

        var manager = new AuthorizedClientServiceOAuth2AuthorizedClientManager(clientRegistrations, authorizedClients);
        manager.setAuthorizedClientProvider(OAuth2AuthorizedClientProviderBuilder.builder()
                .clientCredentials(
                        clientCredentials -> clientCredentials.accessTokenResponseClient(tokenResponseClient))
                .build());
        return manager;
    }

    @Bean
    RestClient keycloakAdminRestClient(
            RestClient.Builder builder, KeycloakProperties properties, OAuth2AuthorizedClientManager clientManager) {
        ClientHttpRequestInterceptor bearerToken = (request, body, execution) -> {
            OAuth2AuthorizedClient client = clientManager.authorize(
                    OAuth2AuthorizeRequest.withClientRegistrationId(properties.clientRegistrationId())
                            .principal(SERVICE_PRINCIPAL)
                            .build());
            request.getHeaders().setBearerAuth(client.getAccessToken().getTokenValue());
            return execution.execute(request, body);
        };
        return builder.baseUrl(properties.baseUrl() + "/admin/realms/" + properties.realm())
                .requestFactory(keycloakRequestFactory(properties))
                .requestInterceptor(bearerToken)
                .build();
    }
}
