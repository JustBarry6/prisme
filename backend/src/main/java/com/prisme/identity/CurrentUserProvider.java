package com.prisme.identity;

/**
 * Gives other modules access to the authenticated user without depending on Spring Security or JWT details.
 */
public interface CurrentUserProvider {

    CurrentUser currentUser();
}
