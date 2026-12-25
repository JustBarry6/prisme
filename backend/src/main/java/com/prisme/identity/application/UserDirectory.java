package com.prisme.identity.application;

import java.util.List;

/**
 * Port to the system that manages user accounts (Keycloak in this application).
 */
public interface UserDirectory {

    List<UserAccount> findAllPlatformUsers();
}
