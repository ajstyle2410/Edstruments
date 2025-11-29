package com.edstruments.multitenant.service;

import com.edstruments.multitenant.dto.UserDTO;
import com.edstruments.multitenant.entity.User;

import java.util.List;

/**
 * Service interface for user management
 */
public interface UserService {
    
    User createUser(UserDTO userDTO, Long tenantId);
    
    void deleteUser(Long id, Long tenantId);
    
    User getUserById(Long id, Long tenantId);
    
    List<User> getAllUsersByTenant(Long tenantId);
    
    User updateUser(Long id, UserDTO userDTO, Long tenantId);
}
