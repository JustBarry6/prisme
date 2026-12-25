package com.prisme.identity.infrastructure;

import com.prisme.identity.CurrentUser;
import com.prisme.identity.CurrentUserProvider;
import com.prisme.identity.Role;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * Builds the {@link CurrentUser} from the validated Keycloak access token of the current request.
 */
@Component
class JwtCurrentUserProvider implements CurrentUserProvider {

    static final String USERNAME_CLAIM = "preferred_username";
    static final String DISPLAY_NAME_CLAIM = "name";

    @Override
    public CurrentUser currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof JwtAuthenticationToken token)) {
            throw new AuthenticationCredentialsNotFoundException("No authenticated user in the current request");
        }
        Jwt jwt = token.getToken();
        String username = jwt.getClaimAsString(USERNAME_CLAIM);
        String displayName =
                Optional.ofNullable(jwt.getClaimAsString(DISPLAY_NAME_CLAIM)).orElse(username);
        return new CurrentUser(UUID.fromString(jwt.getSubject()), username, displayName, roles(token));
    }

    private static Set<Role> roles(JwtAuthenticationToken token) {
        return token.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(Role::fromAuthority)
                .flatMap(Optional::stream)
                .collect(Collectors.toUnmodifiableSet());
    }
}
