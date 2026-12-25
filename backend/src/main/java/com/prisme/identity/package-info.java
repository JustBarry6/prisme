/**
 * Identity and access: roles, the authenticated user and the user directory.
 * Keycloak is the identity provider; this module translates its tokens into {@link com.prisme.identity.CurrentUser}.
 */
@ApplicationModule(displayName = "Identity")
package com.prisme.identity;

import org.springframework.modulith.ApplicationModule;
