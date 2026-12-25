package com.prisme.identity.application;

import com.prisme.identity.CurrentUserProvider;
import com.prisme.identity.Role;
import com.prisme.shared.domain.BusinessRuleViolationException;
import com.prisme.shared.domain.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Use cases of the administrator for user accounts. Administrators cannot change their own account here, which also
 * guarantees that the platform always keeps an active administrator.
 */
@Service
public class UserAdministration {

    static final String OWN_ACCOUNT = "OWN_ACCOUNT";

    private static final Logger log = LoggerFactory.getLogger(UserAdministration.class);

    private final UserDirectory directory;
    private final CurrentUserProvider currentUserProvider;
    private final TemporaryPasswordGenerator passwordGenerator;

    UserAdministration(
            UserDirectory directory,
            CurrentUserProvider currentUserProvider,
            TemporaryPasswordGenerator passwordGenerator) {
        this.directory = directory;
        this.currentUserProvider = currentUserProvider;
        this.passwordGenerator = passwordGenerator;
    }

    public List<UserAccount> findAll() {
        return directory.findAllPlatformUsers();
    }

    public IssuedPassword create(NewUserAccount account) {
        String password = passwordGenerator.generate();
        UUID id = directory.create(account, password);
        audit("created with role " + account.role(), id);
        return new IssuedPassword(id, password);
    }

    public void changeRole(UUID id, Role role) {
        requireOtherPlatformUser(id);
        directory.replaceRole(id, role);
        directory.endSessions(id);
        audit("changed to role " + role, id);
    }

    public void setEnabled(UUID id, boolean enabled) {
        requireOtherPlatformUser(id);
        directory.setEnabled(id, enabled);
        if (!enabled) {
            directory.endSessions(id);
        }
        audit(enabled ? "enabled" : "disabled", id);
    }

    public IssuedPassword resetPassword(UUID id) {
        requireOtherPlatformUser(id);
        String password = passwordGenerator.generate();
        directory.setTemporaryPassword(id, password);
        directory.endSessions(id);
        audit("given a temporary password", id);
        return new IssuedPassword(id, password);
    }

    private void requireOtherPlatformUser(UUID id) {
        if (currentUserProvider.currentUser().id().equals(id)) {
            throw new BusinessRuleViolationException(OWN_ACCOUNT, "Vous ne pouvez pas modifier votre propre compte.");
        }
        if (directory.findPlatformUser(id).isEmpty()) {
            throw new ResourceNotFoundException("Utilisateur", id);
        }
    }

    private void audit(String change, UUID id) {
        log.info(
                "User account {} {} by administrator {}",
                id,
                change,
                currentUserProvider.currentUser().id());
    }
}
