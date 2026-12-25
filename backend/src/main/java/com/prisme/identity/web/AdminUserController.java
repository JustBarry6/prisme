package com.prisme.identity.web;

import com.prisme.identity.Role;
import com.prisme.identity.SecurityExpressions;
import com.prisme.identity.application.IssuedPassword;
import com.prisme.identity.application.NewUserAccount;
import com.prisme.identity.application.UserAccount;
import com.prisme.identity.application.UserAdministration;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/users")
@PreAuthorize(SecurityExpressions.IS_ADMIN)
@Tag(name = "Administration")
class AdminUserController {

    private final UserAdministration administration;

    AdminUserController(UserAdministration administration) {
        this.administration = administration;
    }

    @GetMapping
    @Operation(summary = "Lists all users that hold a platform role")
    List<UserAccount> users() {
        return administration.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Creates an account and returns its temporary password")
    IssuedPassword create(@Valid @RequestBody CreateUserRequest request) {
        return administration.create(new NewUserAccount(
                request.username(), request.firstName(), request.lastName(), request.email(), request.role()));
    }

    @PutMapping("/{userId}/role")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Changes the role of a user")
    void changeRole(@PathVariable UUID userId, @Valid @RequestBody RoleRequest request) {
        administration.changeRole(userId, request.role());
    }

    @PutMapping("/{userId}/enabled")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Enables or disables an account")
    void setEnabled(@PathVariable UUID userId, @Valid @RequestBody EnabledRequest request) {
        administration.setEnabled(userId, request.enabled());
    }

    @PostMapping("/{userId}/password-reset")
    @Operation(summary = "Replaces the password with a temporary one and returns it")
    IssuedPassword resetPassword(@PathVariable UUID userId) {
        return administration.resetPassword(userId);
    }

    record CreateUserRequest(
            @NotBlank
            @Size(min = 3, max = 50)
            @Pattern(
                    regexp = "^[a-z0-9]+([._-][a-z0-9]+)*$",
                    message = "doit contenir des minuscules sans accent, des chiffres, des points ou des tirets")
            String username,

            @NotBlank @Size(max = 100) String firstName,
            @NotBlank @Size(max = 100) String lastName,
            @NotBlank @Email @Size(max = 254) String email,
            @NotNull Role role) {}

    record RoleRequest(@NotNull Role role) {}

    record EnabledRequest(@NotNull Boolean enabled) {}
}
