package com.edstruments.multitenant.entity;

/**
 * User roles in the multi-tenant system
 */
public enum Role {
    SUPER_ADMIN, // Can manage tenants
    ADMIN, // Can manage users and resources within tenant
    MANAGER, // Can manage resources but not users
    EMPLOYEE // Can only view resources
}
