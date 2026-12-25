package com.prisme.support;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import com.prisme.identity.Role;
import java.util.Arrays;
import java.util.UUID;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;

/**
 * Simulated Keycloak users for MockMvc requests, with the same claims as real access tokens.
 */
public record TestUsers(UUID id, String username, String name, Role... roles) {

    public static TestUsers customer() {
        return new TestUsers(UUID.randomUUID(), "customer.test", "Test Customer", Role.CUSTOMER);
    }

    public static TestUsers handler() {
        return new TestUsers(UUID.randomUUID(), "handler.test", "Test Handler", Role.HANDLER);
    }

    public static TestUsers seniorHandler() {
        return new TestUsers(UUID.randomUUID(), "senior.test", "Test Senior", Role.HANDLER, Role.SENIOR_HANDLER);
    }

    public static TestUsers admin() {
        return new TestUsers(UUID.randomUUID(), "admin.test", "Test Admin", Role.ADMIN);
    }

    public JwtRequestPostProcessor token() {
        return jwt().jwt(jwt -> jwt.subject(id.toString())
                        .claim("preferred_username", username)
                        .claim("name", name))
                .authorities(Arrays.stream(roles)
                        .<GrantedAuthority>map(role -> new SimpleGrantedAuthority(role.authority()))
                        .toList());
    }
}
