package com.edstruments.multitenant.multitenancy;

import com.edstruments.multitenant.exception.TenantNotFoundException;
import com.edstruments.multitenant.repository.TenantRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Interceptor to extract tenant ID from request headers and set it in
 * TenantContext.
 * Runs before each request to enable tenant-specific database operations.
 */
@Component
public class TenantInterceptor implements HandlerInterceptor {

    private static final String TENANT_HEADER = "X-Tenant-ID";

    @Autowired
    private TenantRepository tenantRepository;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String requestURI = request.getRequestURI();

        // Skip tenant validation for public endpoints
        if (isPublicEndpoint(requestURI)) {
            return true;
        }

        // Skip tenant validation for super admin endpoints
        if (requestURI.contains("/tenants")) {
            return true;
        }

        String tenantId = request.getHeader(TENANT_HEADER);

        if (tenantId != null && !tenantId.isEmpty()) {
            // Validate tenant exists
            if (!isValidTenant(tenantId)) {
                throw new TenantNotFoundException("Tenant not found: " + tenantId);
            }
            TenantContext.setCurrentTenant(tenantId);
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
            Object handler, Exception ex) {
        // Clear tenant context after request completion
        TenantContext.clear();
    }

    private boolean isPublicEndpoint(String uri) {
        return uri.contains("/auth/") ||
                uri.contains("/api-docs") ||
                uri.contains("/swagger-ui");
    }

    private boolean isValidTenant(String schemaName) {
        try {
            return tenantRepository.findBySchemaName(schemaName).isPresent();
        } catch (Exception e) {
            return false;
        }
    }
}
