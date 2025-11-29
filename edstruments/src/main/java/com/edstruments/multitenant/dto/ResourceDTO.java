package com.edstruments.multitenant.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating/updating resources
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResourceDTO {
    
    private Long id;
    
    @NotBlank(message = "Resource name is required")
    private String name;
    
    private String description;
    
    private Long ownerId;
    
    private Long tenantId;
}
