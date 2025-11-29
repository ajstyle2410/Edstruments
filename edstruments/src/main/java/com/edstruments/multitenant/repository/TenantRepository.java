package com.edstruments.multitenant.repository;

import com.edstruments.multitenant.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Tenant entity (stored in master schema).
 */
@Repository
public interface TenantRepository extends JpaRepository<Tenant, Long> {

    Optional<Tenant> findByName(String name);

    Optional<Tenant> findBySchemaName(String schemaName);

    boolean existsByName(String name);

    boolean existsBySchemaName(String schemaName);
}
