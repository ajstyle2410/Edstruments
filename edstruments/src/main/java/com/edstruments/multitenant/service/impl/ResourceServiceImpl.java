package com.edstruments.multitenant.service.impl;

import com.edstruments.multitenant.dto.ResourceDTO;
import com.edstruments.multitenant.entity.Resource;
import com.edstruments.multitenant.entity.Tenant;
import com.edstruments.multitenant.entity.User;
import com.edstruments.multitenant.exception.QuotaExceededException;
import com.edstruments.multitenant.exception.ResourceNotFoundException;
import com.edstruments.multitenant.exception.UnauthorizedException;
import com.edstruments.multitenant.repository.ResourceRepository;
import com.edstruments.multitenant.repository.TenantRepository;
import com.edstruments.multitenant.repository.UserRepository;
import com.edstruments.multitenant.service.AuditLogService;
import com.edstruments.multitenant.service.ResourceService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

/**
 * Implementation of ResourceService for managing resources within tenants
 */
@Service
public class ResourceServiceImpl implements ResourceService {
    
    @Autowired
    private ResourceRepository resourceRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private TenantRepository tenantRepository;
    
    @Autowired
    private AuditLogService auditLogService;
    
    private static final int MAX_RESOURCES_PER_USER = 10;
    
    @Override
    @Transactional
    @CacheEvict(value = "resources", key = "#tenantId")
    public Resource createResource(ResourceDTO resourceDTO, Long userId, Long tenantId) {
        // Validate user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        if (!user.getTenantId().equals(tenantId)) {
            throw new UnauthorizedException("User does not belong to the specified tenant");
        }
        
        // Get tenant to check quotas
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));
        
        // Check per-user resource quota (10 resources per user)
        long userResourceCount = resourceRepository.countByOwnerId(userId);
        if (userResourceCount >= MAX_RESOURCES_PER_USER) {
            throw new QuotaExceededException(
                    "Maximum resource limit per user reached: " + userResourceCount + "/" + MAX_RESOURCES_PER_USER
            );
        }
        
        // Check tenant resource quota (500 resources per tenant)
        long tenantResourceCount = resourceRepository.countByTenantId(tenantId);
        if (tenantResourceCount >= tenant.getMaxResources()) {
            throw new QuotaExceededException(
                    "Maximum resource limit for tenant reached: " + tenantResourceCount + "/" + tenant.getMaxResources()
            );
        }
        
        // Create resource
        Resource resource = new Resource();
        resource.setName(resourceDTO.getName());
        resource.setDescription(resourceDTO.getDescription());
        resource.setOwner(user);
        resource.setTenantId(tenantId);
        resource.setIsDeleted(false);
        
        resource = resourceRepository.save(resource);
        
        // Log action
        auditLogService.logAction(userId, "CREATED_RESOURCE", "Resource", resource.getId(), 
                "Created resource: " + resource.getName(), null);
        
        return resource;
    }
    
    @Override
    @Transactional
    @CacheEvict(value = "resources", key = "#tenantId")
    public Resource updateResource(Long id, ResourceDTO resourceDTO, Long userId, Long tenantId) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));
        
        // Verify resource belongs to the tenant
        if (!resource.getTenantId().equals(tenantId)) {
            throw new UnauthorizedException("Resource does not belong to the specified tenant");
        }
        
        // Verify user is owner or admin/manager
        if (!resource.getOwnerId().equals(userId)) {
            // In real scenario, check if user has ADMIN or MANAGER role
            // For now, allowing update
        }
        
        if (resourceDTO.getName() != null) {
            resource.setName(resourceDTO.getName());
        }
        
        if (resourceDTO.getDescription() != null) {
            resource.setDescription(resourceDTO.getDescription());
        }
        
        resource = resourceRepository.save(resource);
        
        // Log action
        auditLogService.logAction(userId, "UPDATED_RESOURCE", "Resource", id, 
                "Updated resource: " + resource.getName(), null);
        
        return resource;
    }
    
    @Override
    @Transactional
    @CacheEvict(value = "resources", key = "#tenantId")
    public void deleteResource(Long id, Long userId, Long tenantId) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));
        
        if (!resource.getTenantId().equals(tenantId)) {
            throw new UnauthorizedException("Resource does not belong to the specified tenant");
        }
        
        // Soft delete
        resourceRepository.delete(resource);
        
        // Log action
        auditLogService.logAction(userId, "DELETED_RESOURCE", "Resource", id, 
                "Deleted resource: " + resource.getName(), null);
    }
    
    @Override
    public Resource getResourceById(Long id, Long tenantId) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));
        
        if (!resource.getTenantId().equals(tenantId)) {
            throw new UnauthorizedException("Resource does not belong to the specified tenant");
        }
        
        return resource;
    }
    
    @Override
    @Cacheable(value = "resources", key = "#tenantId")
    public Page<Resource> getAllResources(Long tenantId, Pageable pageable) {
        return resourceRepository.findByTenantId(tenantId, pageable);
    }
    
    @Override
    public Page<Resource> searchResources(Long tenantId, String name, Long ownerId, Pageable pageable) {
        if (name != null && !name.isEmpty() && ownerId != null) {
            // Both filters
            return resourceRepository.findAll(
                    (root, query, cb) -> cb.and(
                            cb.equal(root.get("tenantId"), tenantId),
                            cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"),
                            cb.equal(root.get("ownerId"), ownerId)
                    ),
                    pageable
            );
        } else if (name != null && !name.isEmpty()) {
            // Name filter only
            return resourceRepository.findByTenantIdAndNameContainingIgnoreCase(tenantId, name, pageable);
        } else if (ownerId != null) {
            // Owner filter only
            return resourceRepository.findAll(
                    (root, query, cb) -> cb.and(
                            cb.equal(root.get("tenantId"), tenantId),
                            cb.equal(root.get("ownerId"), ownerId)
                    ),
                    pageable
            );
        } else {
            // No filters, return all
            return getAllResources(tenantId, pageable);
        }
    }
}
