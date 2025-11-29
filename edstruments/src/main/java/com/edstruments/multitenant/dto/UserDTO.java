package com.edstruments.multitenant.dto;

import com.edstruments.multitenant.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating/updating users
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    
    private Long id;
    
    @NotBlank(message = "Username is required")
    private String username;
    
    private String password;
    
    @NotNull(message = "Role is required")
    private Role role;
    
    @Email(message = "Invalid email format")
    private String email;
    
    private String fullName;
    
    private Long tenantId;
}
