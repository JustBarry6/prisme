package com.prisme.identity.application;

import com.prisme.identity.Role;

/** Data of an account that an administrator creates. Every account has exactly one role. */
public record NewUserAccount(String username, String firstName, String lastName, String email, Role role) {}
