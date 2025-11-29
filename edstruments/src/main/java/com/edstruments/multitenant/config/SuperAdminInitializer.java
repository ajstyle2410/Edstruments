package com.edstruments.multitenant.config;

import com.edstruments.multitenant.entity.SuperAdmin;
import com.edstruments.multitenant.repository.SuperAdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Initializes super admin account on application startup
 */
@Component
public class SuperAdminInitializer implements CommandLineRunner {
    
    @Autowired
    private SuperAdminRepository superAdminRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Value("${super.admin.username}")
    private String superAdminUsername;
    
    @Value("${super.admin.password}")
    private String superAdminPassword;
    
    @Override
    public void run(String... args) {
        // Check if super admin already exists
        if (!superAdminRepository.existsByUsername(superAdminUsername)) {
            SuperAdmin superAdmin = new SuperAdmin();
            superAdmin.setUsername(superAdminUsername);
            superAdmin.setPassword(passwordEncoder.encode(superAdminPassword));
            
            superAdminRepository.save(superAdmin);
            System.out.println("Super Admin created successfully!");
            System.out.println("Username: " + superAdminUsername);
            System.out.println("Password: " + superAdminPassword);
            System.out.println("IMPORTANT: Change the password immediately after first login!");
        } else {
            System.out.println("Super Admin already exists.");
        }
    }
}
