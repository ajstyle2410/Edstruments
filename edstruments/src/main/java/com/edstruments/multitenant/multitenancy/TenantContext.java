package com.edstruments.multitenant.multitenancy;

/**
 * Thread-local storage for the current tenant identifier.
 * This is used by Hibernate to determine which schema to use for database
 * operations.
 */
public class TenantContext {

    private static final ThreadLocal<String> CURRENT_TENANT = new ThreadLocal<>();

    public static String getCurrentTenant() {
        return CURRENT_TENANT.get();
    }

    public static void setCurrentTenant(String tenantId) {
        CURRENT_TENANT.set(tenantId);
    }

    public static void clear() {
        CURRENT_TENANT.remove();
    }
}
