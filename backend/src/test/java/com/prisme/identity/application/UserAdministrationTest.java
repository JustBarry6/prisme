package com.prisme.identity.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.prisme.identity.CurrentUser;
import com.prisme.identity.Role;
import com.prisme.shared.domain.BusinessRuleViolationException;
import com.prisme.shared.domain.ResourceNotFoundException;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserAdministrationTest {

    private final UUID adminId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();
    private final UserDirectory directory = mock(UserDirectory.class);
    private final UserAdministration administration = new UserAdministration(
            directory,
            () -> new CurrentUser(adminId, "admin.test", "Test Admin", Set.of(Role.ADMIN)),
            new TemporaryPasswordGenerator());

    @BeforeEach
    void userExists() {
        when(directory.findPlatformUser(userId))
                .thenReturn(Optional.of(new UserAccount(
                        userId, "user.test", "Test", "User", "user@example.com", true, Set.of(Role.CUSTOMER))));
    }

    @Test
    void returnsTheTemporaryPasswordOfANewAccount() {
        var account = new NewUserAccount("new.user", "New", "User", "new@example.com", Role.HANDLER);
        when(directory.create(eq(account), any())).thenReturn(userId);

        IssuedPassword issued = administration.create(account);

        verify(directory).create(account, issued.temporaryPassword());
        assertThat(issued.temporaryPassword()).matches("([A-Za-z2-9]{4}-){3}[A-Za-z2-9]{4}");
        assertThat(issued.toString()).doesNotContain(issued.temporaryPassword());
    }

    @Test
    void endsTheSessionsWhenAccessIsReduced() {
        administration.changeRole(userId, Role.HANDLER);
        verify(directory).replaceRole(userId, Role.HANDLER);
        verify(directory).endSessions(userId);
    }

    @Test
    void keepsNoSessionOfADisabledAccount() {
        administration.setEnabled(userId, false);
        verify(directory).setEnabled(userId, false);
        verify(directory).endSessions(userId);
    }

    @Test
    void administratorsCannotChangeTheirOwnAccount() {
        assertThatThrownBy(() -> administration.setEnabled(adminId, false))
                .isInstanceOf(BusinessRuleViolationException.class);
        assertThatThrownBy(() -> administration.changeRole(adminId, Role.CUSTOMER))
                .isInstanceOf(BusinessRuleViolationException.class);
        assertThatThrownBy(() -> administration.resetPassword(adminId))
                .isInstanceOf(BusinessRuleViolationException.class);
        verify(directory, never()).setEnabled(any(), eq(false));
        verify(directory, never()).replaceRole(any(), any());
        verify(directory, never()).setTemporaryPassword(any(), any());
    }

    @Test
    void accountsWithoutPlatformRoleAreNotFound() {
        UUID technicalAccount = UUID.randomUUID();
        when(directory.findPlatformUser(technicalAccount)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> administration.resetPassword(technicalAccount))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(directory, never()).setTemporaryPassword(any(), any());
    }
}
