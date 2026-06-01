package com.clinicflow.patient.repository;

import com.clinicflow.patient.entity.Patient;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PatientRepository extends JpaRepository<Patient, UUID> {
    Optional<Patient> findByIdAndTenantId(UUID id, UUID tenantId);

    long countByTenantId(UUID tenantId);

    @Query("""
            select p from Patient p
            where p.tenant.id = :tenantId
              and (:search is null or lower(p.name) like lower(concat('%', :search, '%'))
                   or lower(coalesce(p.email, '')) like lower(concat('%', :search, '%'))
                   or coalesce(p.cpf, '') like concat('%', :search, '%')
                   or coalesce(p.phone, '') like concat('%', :search, '%'))
              and (:cpf is null or p.cpf = :cpf)
            """)
    Page<Patient> search(
            @Param("tenantId") UUID tenantId,
            @Param("search") String search,
            @Param("cpf") String cpf,
            Pageable pageable
    );
}
