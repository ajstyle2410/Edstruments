package com.edstruments.multitenant.controller;

import com.edstruments.multitenant.dto.ResourceDTO;
import com.edstruments.multitenant.entity.Resource;
import com.edstruments.multitenant.entity.User;
import com.edstruments.multitenant.repository.UserRepository;
import com.edstruments.multitenant.security.JwtTokenProvider;
import com.edstruments.multitenant.service.ResourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for resource management
 */
@RestController
@RequestMapping("/api/resources")
@Tag(name = "Resource Management", description = "APIs for managing resources within a tenant")
@SecurityRequirement(name = "bearer-jwt")
public class ResourceController {
    
    @Autowired
    private ResourceService resourceService;
    
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    @Autowired
    private UserRepository userRepository;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Create resource", description = "Creates a new resource (Admin/Manager only)")
    public ResponseEntity<Resource> createResource(@Valid @RequestBody ResourceDTO resourceDTO, 
                                                     HttpServletRequest request, 
                                                     Authentication authentication) {
        Long tenantId = extractTenantIdFromToken(request);
        Long userId = getUserIdByUsername(authentication.getName());
        Resource resource = resourceService.createResource(resourceDTO, userId, tenantId);
        return ResponseEntity.status(HttpStatus.CREATED).body(resource);
    }
    
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    @Operation(summary = "Get all resources", description = "Retrieves all resources in the tenant with pagination")
    public ResponseEntity<Page<Resource>> getAllResources(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir,
            HttpServletRequest request) {
        
        Long tenantId = extractTenantIdFromToken(request);
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Resource> resources = resourceService.getAllResources(tenantId, pageable);
        return ResponseEntity.ok(resources);
    }
    
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    @Operation(summary = "Search resources", description = "Search resources by name and/or owner with pagination")
    public ResponseEntity<Page<Resource>> searchResources(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long ownerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir,
            HttpServletRequest request) {
        
        Long tenantId = extractTenantIdFromToken(request);
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Resource> resources = resourceService.searchResources(tenantId, name, ownerId, pageable);
        return ResponseEntity.ok(resources);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    @Operation(summary = "Get resource by ID", description = "Retrieves a specific resource by ID")
    public ResponseEntity<Resource> getResourceById(@PathVariable Long id, HttpServletRequest request) {
        Long tenantId = extractTenantIdFromToken(request);
        Resource resource = resourceService.getResourceById(id, tenantId);
        return ResponseEntity.ok(resource);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Update resource", description = "Updates a resource (Admin/Manager only)")
    public ResponseEntity<Resource> updateResource(@PathVariable Long id, 
                                                     @Valid @RequestBody ResourceDTO resourceDTO,
                                                     HttpServletRequest request, 
                                                     Authentication authentication) {
        Long tenantId = extractTenantIdFromToken(request);
        Long userId = getUserIdByUsername(authentication.getName());
        Resource resource = resourceService.updateResource(id, resourceDTO, userId, tenantId);
        return ResponseEntity.ok(resource);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Delete resource", description = "Soft deletes a resource (Admin/Manager only)")
    public ResponseEntity<Void> deleteResource(@PathVariable Long id, 
                                                HttpServletRequest request, 
                                                Authentication authentication) {
        Long tenantId = extractTenantIdFromToken(request);
        Long userId = getUserIdByUsername(authentication.getName());
        resourceService.deleteResource(id, userId, tenantId);
        return ResponseEntity.noContent().build();
    }
    
    private Long extractTenantIdFromToken(HttpServletRequest request) {
        String token = extractToken(request);
        return jwtTokenProvider.extractTenantId(token);
    }
    
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
    
    private Long getUserIdByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getId();
    }
}
