package com.prisme.identity.application;

import com.prisme.identity.Role;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port to the system that manages user accounts (Keycloak in this application).
 */
public interface UserDirectory {

    List<UserAccount> findAllPlatformUsers();

    /** Finds a user that holds a platform role; technical accounts are never returned. */
    Optional<UserAccount> findPlatformUser(UUID id);

    /** Creates an enabled account whose password must be changed at the first login. */
    UUID create(NewUserAccount account, String temporaryPassword);

    /** Makes the role the only platform role of the user. */
    void replaceRole(UUID id, Role role);

    void setEnabled(UUID id, boolean enabled);

    void setTemporaryPassword(UUID id, String temporaryPassword);

    /** Signs the user out everywhere, so a change is effective as soon as the current access token expires. */
    void endSessions(UUID id);
}
