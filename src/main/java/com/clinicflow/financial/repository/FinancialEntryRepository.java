package com.clinicflow.financial.repository;

import com.clinicflow.financial.entity.FinancialEntry;
import com.clinicflow.financial.entity.FinancialEntryType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FinancialEntryRepository extends JpaRepository<FinancialEntry, UUID> {
    Optional<FinancialEntry> findByIdAndTenantId(UUID id, UUID tenantId);

    @Query("""
            select f from FinancialEntry f
            where f.tenant.id = :tenantId
              and (:type is null or f.type = :type)
              and (:category is null or lower(f.category) = lower(:category))
              and (:search is null or lower(f.description) like lower(concat('%', :search, '%')))
              and (:fromDate is null or f.date >= :fromDate)
              and (:toDate is null or f.date <= :toDate)
            """)
    Page<FinancialEntry> search(
            @Param("tenantId") UUID tenantId,
            @Param("search") String search,
            @Param("type") FinancialEntryType type,
            @Param("category") String category,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            Pageable pageable
    );

    @Query("""
            select coalesce(sum(f.amount), 0) from FinancialEntry f
            where f.tenant.id = :tenantId
              and f.type = :type
              and (:fromDate is null or f.date >= :fromDate)
              and (:toDate is null or f.date <= :toDate)
            """)
    BigDecimal sumByType(
            @Param("tenantId") UUID tenantId,
            @Param("type") FinancialEntryType type,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );
}
