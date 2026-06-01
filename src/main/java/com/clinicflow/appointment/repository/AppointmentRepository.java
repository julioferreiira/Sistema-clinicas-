package com.clinicflow.appointment.repository;

import com.clinicflow.appointment.entity.Appointment;
import com.clinicflow.appointment.entity.AppointmentStatus;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
    Optional<Appointment> findByIdAndTenantId(UUID id, UUID tenantId);

    long countByTenantIdAndAppointmentDateBetween(UUID tenantId, OffsetDateTime start, OffsetDateTime end);

    @Query("""
            select a from Appointment a
            where a.tenant.id = :tenantId
              and (:status is null or a.status = :status)
              and (:patientId is null or a.patient.id = :patientId)
              and (:professionalId is null or a.professional.id = :professionalId)
              and (cast(:fromDate as timestamp) is null or a.appointmentDate >= :fromDate)
              and (cast(:toDate as timestamp) is null or a.appointmentDate <= :toDate)
              and (:search is null or lower(a.patient.name) like lower(concat('%', :search, '%'))
                   or lower(a.professional.name) like lower(concat('%', :search, '%')))
            """)
    Page<Appointment> search(
            @Param("tenantId") UUID tenantId,
            @Param("search") String search,
            @Param("status") AppointmentStatus status,
            @Param("patientId") UUID patientId,
            @Param("professionalId") UUID professionalId,
            @Param("fromDate") OffsetDateTime fromDate,
            @Param("toDate") OffsetDateTime toDate,
            Pageable pageable
    );

    @Query("""
            select a from Appointment a
            where a.tenant.id = :tenantId
              and a.appointmentDate >= :fromDate
              and a.status in :statuses
            order by a.appointmentDate asc
            """)
    List<Appointment> upcoming(
            @Param("tenantId") UUID tenantId,
            @Param("fromDate") OffsetDateTime fromDate,
            @Param("statuses") List<AppointmentStatus> statuses,
            Pageable pageable
    );
}
