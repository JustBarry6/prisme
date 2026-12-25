package com.prisme.identity.web;

import com.prisme.identity.CurrentUser;
import com.prisme.identity.CurrentUserProvider;
import com.prisme.identity.Role;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Set;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/me")
@Tag(name = "Identity")
class MeController {

    private final CurrentUserProvider currentUserProvider;

    MeController(CurrentUserProvider currentUserProvider) {
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    @Operation(summary = "Returns the authenticated user and their roles")
    MeResponse me() {
        CurrentUser user = currentUserProvider.currentUser();
        return new MeResponse(user.id(), user.username(), user.displayName(), user.roles());
    }

    record MeResponse(UUID id, String username, String displayName, Set<Role> roles) {}
}
