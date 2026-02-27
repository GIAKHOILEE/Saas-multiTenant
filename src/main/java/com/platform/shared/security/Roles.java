package com.platform.shared.security;

/**
 * Role constants used across the platform.
 * Matches the roles stored in JWT and database.
 */
public final class Roles {

    private Roles() {
    }

    public static final String PLATFORM_ADMIN = "PLATFORM_ADMIN";
    public static final String TENANT_OWNER = "TENANT_OWNER";
    public static final String TENANT_STAFF = "TENANT_STAFF";
    public static final String CUSTOMER = "CUSTOMER";

    // Spring Security authority prefix
    public static final String ROLE_PREFIX = "ROLE_";

    public static final String HAS_PLATFORM_ADMIN = "hasRole('" + PLATFORM_ADMIN + "')";
    public static final String HAS_TENANT_OWNER = "hasRole('" + TENANT_OWNER + "')";
    public static final String HAS_TENANT_STAFF = "hasAnyRole('" + TENANT_OWNER + "', '" + TENANT_STAFF + "')";
    public static final String HAS_CUSTOMER = "hasRole('" + CUSTOMER + "')";
    public static final String HAS_ANY_TENANT_ROLE = "hasAnyRole('" + TENANT_OWNER + "', '" + TENANT_STAFF + "', '"
            + CUSTOMER + "')";
}
