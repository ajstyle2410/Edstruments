package com.edstruments.multitenant.service;

import com.edstruments.multitenant.dto.ResourceDTO;
import com.edstruments.multitenant.entity.Resource;
import com.edstruments.multitenant.entity.Role;
import com.edstruments.multitenant.entity.Tenant;
import com.edstruments.multitenant.entity.User;
import com.edstruments.multitenant.exception.QuotaExceededException;
import com.edstruments.multitenant.repository.ResourceRepository;
import com.edstruments.multitenant.repository.TenantRepository;
import com.edstruments.multitenant.repository.UserRepository;
import com.edstruments.multitenant.service.impl.ResourceServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ResourceService
 * Tests quota validation and multi-tenancy logic
 */
@ExtendWith(MockitoExtension.class)
class ResourceServiceTest {
    
    @Mock
    private ResourceRepository resourceRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private TenantRepository tenantRepository;
    
    @Mock
    private AuditLogService auditLogService;
    
    @InjectMocks
    private ResourceServiceImpl resourceService;
    
    private User testUser;
    private Tenant testTenant;
    private ResourceDTO resourceDTO;
    
    @BeforeEach
    void setUp() {
        testTenant = new Tenant();
        testTenant.setId(1L);
        testTenant.setName("Test Tenant");
        testTenant.setSchemaName("tenant_test");
        testTenant.setMaxUsers(50);
        testTenant.setMaxResources(500);
        
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setRole(Role.MANAGER);
        testUser.setTenantId(1L);
        
        resourceDTO = new ResourceDTO();
        resourceDTO.setName("Test Resource");
        resourceDTO.setDescription("Test Description");
    }
    
    @Test
    void testCreateResource_Success() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(tenantRepository.findById(1L)).thenReturn(Optional.of(testTenant));
        when(resourceRepository.countByOwnerId(1L)).thenReturn(5L); // Less than 10
        when(resourceRepository.countByTenantId(1L)).thenReturn(100L); // Less than 500
        when(resourceRepository.save(any(Resource.class))).thenAnswer(invocation -> {
            Resource resource = invocation.getArgument(0);
            resource.setId(1L);
            return resource;
        });
        
        // Act
        Resource createdResource = resourceService.createResource(resourceDTO, 1L, 1L);
        
        // Assert
        assertNotNull(createdResource);
        assertEquals("Test Resource", createdResource.getName());
        assertEquals("Test Description", createdResource.getDescription());
        verify(resourceRepository, times(1)).save(any(Resource.class));
        verify(auditLogService, times(1)).logAction(anyLong(), eq("CREATED_RESOURCE"), anyString(), anyLong(), anyString(), any());
    }
    
    @Test
    void testCreateResource_ExceedsPerUserQuota() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(tenantRepository.findById(1L)).thenReturn(Optional.of(testTenant));
        when(resourceRepository.countByOwnerId(1L)).thenReturn(10L); // Already at limit
        
        // Act & Assert
        assertThrows(QuotaExceededException.class, () -> {
            resourceService.createResource(resourceDTO, 1L, 1L);
        });
        
        verify(resourceRepository, never()).save(any(Resource.class));
    }
    
    @Test
    void testCreateResource_ExceedsTenantQuota() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(tenantRepository.findById(1L)).thenReturn(Optional.of(testTenant));
        when(resourceRepository.countByOwnerId(1L)).thenReturn(5L);
        when(resourceRepository.countByTenantId(1L)).thenReturn(500L); // Already at tenant limit
        
        // Act & Assert
        assertThrows(QuotaExceededException.class, () -> {
            resourceService.createResource(resourceDTO, 1L, 1L);
        });
        
        verify(resourceRepository, never()).save(any(Resource.class));
    }
    
    @Test
    void testDeleteResource_Success() {
        // Arrange
        Resource existingResource = new Resource();
        existingResource.setId(1L);
        existingResource.setName("Test Resource");
        existingResource.setTenantId(1L);
        existingResource.setOwner(testUser);
        
        when(resourceRepository.findById(1L)).thenReturn(Optional.of(existingResource));
        
        // Act
        resourceService.deleteResource(1L, 1L, 1L);
        
        // Assert
        verify(resourceRepository, times(1)).delete(existingResource);
        verify(auditLogService, times(1)).logAction(anyLong(), eq("DELETED_RESOURCE"), anyString(), anyLong(), anyString(), any());
    }
}
