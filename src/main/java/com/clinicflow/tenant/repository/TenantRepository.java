package com.clinicflow.tenant.repository;

import com.clinicflow.tenant.entity.Tenant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TenantRepository extends JpaRepository<Tenant, UUID> {
    boolean existsBySlug(String slug);

    Optional<Tenant> findBySlug(String slug);
}
