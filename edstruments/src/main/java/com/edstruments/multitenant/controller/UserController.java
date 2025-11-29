package com.edstruments.multitenant.controller;

import com.edstruments.multitenant.dto.UserDTO;
import com.edstruments.multitenant.entity.User;
import com.edstruments.multitenant.security.JwtTokenProvider;
import com.edstruments.multitenant.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for user management (Admin only)
 */
@RestController
@RequestMapping("/api/users")
@Tag(name = "User Management", description = "APIs for managing users within a tenant (Admin only)")
@SecurityRequirement(name = "bearer-jwt")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create user", description = "Creates a new user within the tenant")
    public ResponseEntity<User> createUser(@Valid @RequestBody UserDTO userDTO, HttpServletRequest request) {
        Long tenantId = extractTenantIdFromToken(request);
        User user = userService.createUser(userDTO, tenantId);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all users", description = "Retrieves all users in the tenant")
    public ResponseEntity<List<User>> getAllUsers(HttpServletRequest request) {
        Long tenantId = extractTenantIdFromToken(request);
        List<User> users = userService.getAllUsersByTenant(tenantId);
        return ResponseEntity.ok(users);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get user by ID", description = "Retrieves a specific user by ID")
    public ResponseEntity<User> getUserById(@PathVariable Long id, HttpServletRequest request) {
        Long tenantId = extractTenantIdFromToken(request);
        User user = userService.getUserById(id, tenantId);
        return ResponseEntity.ok(user);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update user", description = "Updates user information")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @Valid @RequestBody UserDTO userDTO, 
                                            HttpServletRequest request) {
        Long tenantId = extractTenantIdFromToken(request);
        User user = userService.updateUser(id, userDTO, tenantId);
        return ResponseEntity.ok(user);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete user", description = "Soft deletes a user")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id, HttpServletRequest request) {
        Long tenantId = extractTenantIdFromToken(request);
        userService.deleteUser(id, tenantId);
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
}
