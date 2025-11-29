package com.edstruments.multitenant.repository;

import com.edstruments.multitenant.entity.Role;
import com.edstruments.multitenant.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for User entity (stored in tenant-specific schemas).
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByUsernameAndTenantId(String username, Long tenantId);

    List<User> findByTenantId(Long tenantId);

    List<User> findByTenantIdAndRole(Long tenantId, Role role);

    long countByTenantId(Long tenantId);

    boolean existsByUsernameAndTenantId(String username, Long tenantId);
}
