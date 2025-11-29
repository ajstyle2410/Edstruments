package com.edstruments.multitenant.service;

import com.edstruments.multitenant.dto.TenantDTO;
import com.edstruments.multitenant.entity.Tenant;

import java.util.List;

/**
 * Service interface for tenant management
 */
public interface TenantService {
    
    Tenant createTenant(TenantDTO tenantDTO);
    
    void deleteTenant(Long id);
    
    Tenant getTenantById(Long id);
    
    List<Tenant> getAllTenants();
    
    Tenant updateTenant(Long id, TenantDTO tenantDTO);
}
