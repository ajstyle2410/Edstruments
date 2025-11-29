package com.edstruments.multitenant.service.impl;

import com.edstruments.multitenant.dto.TenantDTO;
import com.edstruments.multitenant.entity.Tenant;
import com.edstruments.multitenant.exception.QuotaExceededException;
import com.edstruments.multitenant.exception.ResourceNotFoundException;
import com.edstruments.multitenant.repository.TenantRepository;
import com.edstruments.multitenant.service.TenantService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementation of TenantService for managing tenants and their schemas
 */
@Service
public class TenantServiceImpl implements TenantService {
    
    @Autowired
    private TenantRepository tenantRepository;
    
    @PersistenceContext
    private EntityManager entityManager;
    
    @Override
    @Transactional
    public Tenant createTenant(TenantDTO tenantDTO) {
        // Validate tenant name uniqueness
        if (tenantRepository.existsByName(tenantDTO.getName())) {
            throw new IllegalArgumentException("Tenant with name '" + tenantDTO.getName() + "' already exists");
        }
        
        // Create tenant entity
        Tenant tenant = new Tenant();
        tenant.setName(tenantDTO.getName());
        tenant.setSchemaName(generateSchemaName(tenantDTO.getName()));
        tenant.setMaxUsers(tenantDTO.getMaxUsers() != null ? tenantDTO.getMaxUsers() : 50);
        tenant.setMaxResources(tenantDTO.getMaxResources() != null ? tenantDTO.getMaxResources() : 500);
        tenant.setIsActive(true);
        
        // Validate schema name uniqueness
        if (tenantRepository.existsBySchemaName(tenant.getSchemaName())) {
            throw new IllegalArgumentException("Schema name already exists");
        }
        
        // Save tenant first
        tenant = tenantRepository.save(tenant);
        
        // Create tenant-specific schema
        createTenantSchema(tenant.getSchemaName());
        
        return tenant;
    }
    
    @Override
    @Transactional
    public void deleteTenant(Long id) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + id));
        
        // Drop tenant schema
        dropTenantSchema(tenant.getSchemaName());
        
        // Delete tenant record
        tenantRepository.delete(tenant);
    }
    
    @Override
    public Tenant getTenantById(Long id) {
        return tenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + id));
    }
    
    @Override
    public List<Tenant> getAllTenants() {
        return tenantRepository.findAll();
    }
    
    @Override
    @Transactional
    public Tenant updateTenant(Long id, TenantDTO tenantDTO) {
        Tenant tenant = getTenantById(id);
        
        if (tenantDTO.getName() != null && !tenantDTO.getName().equals(tenant.getName())) {
            if (tenantRepository.existsByName(tenantDTO.getName())) {
                throw new IllegalArgumentException("Tenant with name '" + tenantDTO.getName() + "' already exists");
            }
            tenant.setName(tenantDTO.getName());
        }
        
        if (tenantDTO.getMaxUsers() != null) {
            tenant.setMaxUsers(tenantDTO.getMaxUsers());
        }
        
        if (tenantDTO.getMaxResources() != null) {
            tenant.setMaxResources(tenantDTO.getMaxResources());
        }
        
        if (tenantDTO.getIsActive() != null) {
            tenant.setIsActive(tenantDTO.getIsActive());
        }
        
        return tenantRepository.save(tenant);
    }
    
    private String generateSchemaName(String tenantName) {
        return "tenant_" + tenantName.toLowerCase()
                .replaceAll("[^a-z0-9_]", "_")
                .replaceAll("_{2,}", "_");
    }
    
    @Transactional
    private void createTenantSchema(String schemaName) {
        try {
            // Create schema
            entityManager.createNativeQuery("CREATE DATABASE IF NOT EXISTS " + schemaName).executeUpdate();
            
            // Create tables in the new schema
            entityManager.createNativeQuery("USE " + schemaName).executeUpdate();
            
            // Create users table
            entityManager.createNativeQuery(
                    "CREATE TABLE IF NOT EXISTS users (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(100) NOT NULL UNIQUE, " +
                    "password VARCHAR(255) NOT NULL, " +
                    "role VARCHAR(20) NOT NULL, " +
                    "tenant_id BIGINT NOT NULL, " +
                    "email VARCHAR(255), " +
                    "full_name VARCHAR(255), " +
                    "is_deleted BOOLEAN DEFAULT FALSE, " +
                    "deleted_at TIMESTAMP NULL, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
                    "INDEX idx_username (username), " +
                    "INDEX idx_tenant_id (tenant_id), " +
                    "INDEX idx_deleted (is_deleted)" +
                    ")"
            ).executeUpdate();
            
            // Create resources table
            entityManager.createNativeQuery(
                    "CREATE TABLE IF NOT EXISTS resources (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                    "name VARCHAR(255) NOT NULL, " +
                    "description VARCHAR(1000), " +
                    "owner_id BIGINT NOT NULL, " +
                    "tenant_id BIGINT NOT NULL, " +
                    "is_deleted BOOLEAN DEFAULT FALSE, " +
                    "deleted_at TIMESTAMP NULL, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
                    "FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE, " +
                    "INDEX idx_owner_id (owner_id), " +
                    "INDEX idx_tenant_id (tenant_id), " +
                    "INDEX idx_name (name), " +
                    "INDEX idx_deleted (is_deleted)" +
                    ")"
            ).executeUpdate();
            
            // Create audit_logs table
            entityManager.createNativeQuery(
                    "CREATE TABLE IF NOT EXISTS audit_logs (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                    "user_id BIGINT NOT NULL, " +
                    "action VARCHAR(100) NOT NULL, " +
                    "resource_type VARCHAR(50), " +
                    "resource_id BIGINT, " +
                    "details VARCHAR(1000), " +
                    "ip_address VARCHAR(50), " +
                    "timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE, " +
                    "INDEX idx_user_id (user_id), " +
                    "INDEX idx_action (action), " +
                    "INDEX idx_timestamp (timestamp)" +
                    ")"
            ).executeUpdate();
            
            // Switch back to master schema
            entityManager.createNativeQuery("USE master_tenant").executeUpdate();
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to create tenant schema: " + schemaName, e);
        }
    }
    
    @Transactional
    private void dropTenantSchema(String schemaName) {
        try {
            entityManager.createNativeQuery("DROP DATABASE IF EXISTS " + schemaName).executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Failed to drop tenant schema: " + schemaName, e);
        }
    }
}
