package com.edstruments.multitenant.repository;

import com.edstruments.multitenant.entity.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Resource entity (stored in tenant-specific schemas).
 * Extends JpaSpecificationExecutor for advanced filtering.
 */
@Repository
public interface ResourceRepository extends JpaRepository<Resource, Long>, JpaSpecificationExecutor<Resource> {
    
    List<Resource> findByTenantId(Long tenantId);
    
    Page<Resource> findByTenantId(Long tenantId, Pageable pageable);
    
    List<Resource> findByOwnerId(Long ownerId);
    
    Page<Resource> findByOwnerId(Long ownerId, Pageable pageable);
    
    Page<Resource> findByTenantIdAndNameContainingIgnoreCase(Long tenantId, String name, Pageable pageable);
    
    long countByTenantId(Long tenantId);
    
    long countByOwnerId(Long ownerId);
}
