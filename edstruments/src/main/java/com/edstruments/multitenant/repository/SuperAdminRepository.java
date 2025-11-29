package com.edstruments.multitenant.repository;

import com.edstruments.multitenant.entity.SuperAdmin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for SuperAdmin entity (stored in master schema).
 */
@Repository
public interface SuperAdminRepository extends JpaRepository<SuperAdmin, Long> {

    Optional<SuperAdmin> findByUsername(String username);

    boolean existsByUsername(String username);
}
