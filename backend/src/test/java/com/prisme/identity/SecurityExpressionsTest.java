package com.prisme.identity;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * Security expressions repeat role names as string constants; this test fails when they drift apart from the enum.
 */
class SecurityExpressionsTest {

    private static final Pattern ROLE_NAME = Pattern.compile("'([A-Z_]+)'");

    @Test
    void everyRoleReferencedInAnExpressionExists() throws IllegalAccessException {
        for (Field field : SecurityExpressions.class.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            Matcher matcher = ROLE_NAME.matcher((String) field.get(null));
            while (matcher.find()) {
                String roleName = matcher.group(1);
                assertThat(Arrays.stream(Role.values()).map(Role::name))
                        .as("role %s referenced by %s", roleName, field.getName())
                        .contains(roleName);
            }
        }
    }

    @Test
    void mapsAuthoritiesToRoles() {
        assertThat(Role.fromAuthority("ROLE_SENIOR_HANDLER")).contains(Role.SENIOR_HANDLER);
        assertThat(Role.fromAuthority("ROLE_offline_access")).isEmpty();
    }
}
