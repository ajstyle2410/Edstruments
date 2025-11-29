package com.edstruments.multitenant.service.impl;

import com.edstruments.multitenant.dto.UserDTO;
import com.edstruments.multitenant.entity.Tenant;
import com.edstruments.multitenant.entity.User;
import com.edstruments.multitenant.exception.QuotaExceededException;
import com.edstruments.multitenant.exception.ResourceNotFoundException;
import com.edstruments.multitenant.repository.TenantRepository;
import com.edstruments.multitenant.repository.UserRepository;
import com.edstruments.multitenant.service.AuditLogService;
import com.edstruments.multitenant.service.UserService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementation of UserService for managing users within tenants
 */
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private TenantRepository tenantRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private AuditLogService auditLogService;
    
    @Override
    @Transactional
    public User createUser(UserDTO userDTO, Long tenantId) {
        // Get tenant to check quotas
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));
        
        // Check user quota
        long currentUserCount = userRepository.countByTenantId(tenantId);
        if (currentUserCount >= tenant.getMaxUsers()) {
            throw new QuotaExceededException(
                    "Maximum user limit reached for tenant: " + currentUserCount + "/" + tenant.getMaxUsers()
            );
        }
        
        // Check username uniqueness within tenant
        if (userRepository.existsByUsernameAndTenantId(userDTO.getUsername(), tenantId)) {
            throw new IllegalArgumentException("Username already exists within this tenant");
        }
        
        // Create user
        User user = new User();
        user.setUsername(userDTO.getUsername());
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        user.setRole(userDTO.getRole());
        user.setTenantId(tenantId);
        user.setEmail(userDTO.getEmail());
        user.setFullName(userDTO.getFullName());
        user.setIsDeleted(false);
        
        user = userRepository.save(user);
        
        // Log action
        auditLogService.logAction(user.getId(), "CREATED_USER", "User", user.getId(), 
                "Created user: " + user.getUsername(), null);
        
        return user;
    }
    
    @Override
    @Transactional
    public void deleteUser(Long id, Long tenantId) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        
        // Verify user belongs to the tenant
        if (!user.getTenantId().equals(tenantId)) {
            throw new IllegalArgumentException("User does not belong to the specified tenant");
        }
        
        // Soft delete (will be handled by @SQLDelete annotation)
        userRepository.delete(user);
        
        // Log action
        auditLogService.logAction(user.getId(), "DELETED_USER", "User", id, 
                "Deleted user: " + user.getUsername(), null);
    }
    
    @Override
    public User getUserById(Long id, Long tenantId) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        
        if (!user.getTenantId().equals(tenantId)) {
            throw new IllegalArgumentException("User does not belong to the specified tenant");
        }
        
        return user;
    }
    
    @Override
    public List <User> getAllUsersByTenant(Long tenantId) {
        return userRepository.findByTenantId(tenantId);
    }
    
    @Override
    @Transactional
    public User updateUser(Long id, UserDTO userDTO, Long tenantId) {
        User user = getUserById(id, tenantId);
        
        if (userDTO.getEmail() != null) {
            user.setEmail(userDTO.getEmail());
        }
        
        if (userDTO.getFullName() != null) {
            user.setFullName(userDTO.getFullName());
        }
        
        if (userDTO.getRole() != null) {
            user.setRole(userDTO.getRole());
        }
        
        if (userDTO.getPassword() != null && !userDTO.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        }
        
        user = userRepository.save(user);
        
        // Log action
        auditLogService.logAction(user.getId(), "UPDATED_USER", "User", id, 
                "Updated user: " + user.getUsername(), null);
        
        return user;
    }
}
