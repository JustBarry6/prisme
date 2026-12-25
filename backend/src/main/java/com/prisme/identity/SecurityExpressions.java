package com.prisme.identity;

/**
 * Method security expressions for {@code @PreAuthorize}. Annotations need compile time constants, so the role names
 * are repeated here once; {@code SecurityExpressionsTest} guarantees they stay in sync with {@link Role}.
 */
public final class SecurityExpressions {

    public static final String IS_CUSTOMER = "hasRole('CUSTOMER')";
    public static final String IS_HANDLER = "hasRole('HANDLER')";
    public static final String IS_ADMIN = "hasRole('ADMIN')";
    public static final String IS_HANDLER_OR_ADMIN = "hasAnyRole('HANDLER', 'ADMIN')";
    public static final String IS_CUSTOMER_OR_HANDLER = "hasAnyRole('CUSTOMER', 'HANDLER')";

    private SecurityExpressions() {}
}
