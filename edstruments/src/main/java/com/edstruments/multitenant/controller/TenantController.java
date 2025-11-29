package com.edstruments.multitenant.controller;

import com.edstruments.multitenant.dto.TenantDTO;
import com.edstruments.multitenant.entity.Tenant;
import com.edstruments.multitenant.service.TenantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for tenant management (Super Admin only)
 */
@RestController
@RequestMapping("/api/tenants")
@Tag(name = "Tenant Management", description = "APIs for managing tenants (Super Admin only)")
@SecurityRequirement(name = "bearer-jwt")
public class TenantController {
    
    @Autowired
    private TenantService tenantService;
    
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Create a new tenant", description = "Creates a new tenant organization with its own schema")
    public ResponseEntity<Tenant> createTenant(@Valid @RequestBody TenantDTO tenantDTO) {
        Tenant tenant = tenantService.createTenant(tenantDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(tenant);
    }
    
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Get all tenants", description = "Retrieves all tenant organizations")
    public ResponseEntity<List<Tenant>> getAllTenants() {
        List<Tenant> tenants = tenantService.getAllTenants();
        return ResponseEntity.ok(tenants);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Get tenant by ID", description = "Retrieves a specific tenant by ID")
    public ResponseEntity<Tenant> getTenantById(@PathVariable Long id) {
        Tenant tenant = tenantService.getTenantById(id);
        return ResponseEntity.ok(tenant);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Update tenant", description = "Updates tenant configuration (quotas, status)")
    public ResponseEntity<Tenant> updateTenant(@PathVariable Long id, @Valid @RequestBody TenantDTO tenantDTO) {
        Tenant tenant = tenantService.updateTenant(id, tenantDTO);
        return ResponseEntity.ok(tenant);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Delete tenant", description = "Deletes tenant and all associated data (CASCADE)")
    public ResponseEntity<Void> deleteTenant(@PathVariable Long id) {
        tenantService.deleteTenant(id);
        return ResponseEntity.noContent().build();
    }
}
