package com.prisme.identity.web;

import com.prisme.identity.SecurityExpressions;
import com.prisme.identity.application.UserAccount;
import com.prisme.identity.application.UserDirectory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/users")
@Tag(name = "Administration")
class AdminUserController {

    private final UserDirectory userDirectory;

    AdminUserController(UserDirectory userDirectory) {
        this.userDirectory = userDirectory;
    }

    @GetMapping
    @PreAuthorize(SecurityExpressions.IS_ADMIN)
    @Operation(summary = "Lists all users that hold a platform role")
    List<UserAccount> users() {
        return userDirectory.findAllPlatformUsers();
    }
}
