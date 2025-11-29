package com.edstruments.multitenant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating/updating tenants
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TenantDTO {
    
    private Long id;
    
    @NotBlank(message = "Tenant name is required")
    private String name;
    
    private Integer maxUsers;
    
    private Integer maxResources;
    
    private Boolean isActive;
}
