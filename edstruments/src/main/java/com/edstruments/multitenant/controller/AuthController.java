package com.edstruments.multitenant.controller;

import com.edstruments.multitenant.dto.LoginRequest;
import com.edstruments.multitenant.dto.LoginResponse;
import com.edstruments.multitenant.entity.Role;
import com.edstruments.multitenant.entity.SuperAdmin;
import com.edstruments.multitenant.entity.User;
import com.edstruments.multitenant.repository.SuperAdminRepository;
import com.edstruments.multitenant.repository.TenantRepository;
import com.edstruments.multitenant.repository.UserRepository;
import com.edstruments.multitenant.security.JwtTokenProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for authentication
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "APIs for user authentication")
public class AuthController {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private SuperAdminRepository superAdminRepository;
    
    @Autowired
    private TenantRepository tenantRepository;
    
    @PostMapping("/login")
    @Operation(summary = "Login", description = "Authenticate user and get JWT token")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        // Authenticate user
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );
        
        // Check if user is super admin
        SuperAdmin superAdmin = superAdminRepository.findByUsername(loginRequest.getUsername()).orElse(null);
        if (superAdmin != null) {
            String token = jwtTokenProvider.generateToken(superAdmin.getUsername(), "SUPER_ADMIN", null);
            return ResponseEntity.ok(LoginResponse.builder()
                    .token(token)
                    .username(superAdmin.getUsername())
                    .role("SUPER_ADMIN")
                    .build());
        }
        
        // Otherwise, it's a regular user
        User user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        
        String token = jwtTokenProvider.generateToken(user.getUsername(), user.getRole().name(), user.getTenantId());
        
        String tenantName = tenantRepository.findById(user.getTenantId())
                .map(t -> t.getName())
                .orElse(null);
        
        return ResponseEntity.ok(LoginResponse.builder()
                .token(token)
                .username(user.getUsername())
                .role(user.getRole().name())
                .tenantId(user.getTenantId())
                .tenantName(tenantName)
                .build());
    }
}
