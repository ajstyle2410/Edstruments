package com.edstruments.multitenant.service;

import com.edstruments.multitenant.dto.ResourceDTO;
import com.edstruments.multitenant.entity.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for resource management
 */
public interface ResourceService {
    
    Resource createResource(ResourceDTO resourceDTO, Long userId, Long tenantId);
    
    Resource updateResource(Long id, ResourceDTO resourceDTO, Long userId, Long tenantId);
    
    void deleteResource(Long id, Long userId, Long tenantId);
    
    Resource getResourceById(Long id, Long tenantId);
    
    Page<Resource> getAllResources(Long tenantId, Pageable pageable);
    
    Page<Resource> searchResources(Long tenantId, String name, Long ownerId, Pageable pageable);
}
