package com.clinicflow.common.service;

import com.clinicflow.appointment.dto.AppointmentResponse;
import com.clinicflow.appointment.entity.AppointmentStatus;
import com.clinicflow.appointment.repository.AppointmentRepository;
import com.clinicflow.common.dto.DashboardResponse;
import com.clinicflow.common.security.CurrentUser;
import com.clinicflow.financial.entity.FinancialEntryType;
import com.clinicflow.financial.repository.FinancialEntryRepository;
import com.clinicflow.patient.repository.PatientRepository;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final FinancialEntryRepository financialEntryRepository;
    private final CurrentUser currentUser;

    public DashboardService(
            AppointmentRepository appointmentRepository,
            PatientRepository patientRepository,
            FinancialEntryRepository financialEntryRepository,
            CurrentUser currentUser
    ) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.financialEntryRepository = financialEntryRepository;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public DashboardResponse get() {
        var tenantId = currentUser.tenantId();
        var today = LocalDate.now();
        var start = today.atStartOfDay().atOffset(ZoneOffset.UTC);
        var end = today.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC);
        var revenue = financialEntryRepository.sumByType(tenantId, FinancialEntryType.INCOME, today.withDayOfMonth(1), today);
        var expenses = financialEntryRepository.sumByType(tenantId, FinancialEntryType.EXPENSE, today.withDayOfMonth(1), today);
        var upcoming = appointmentRepository.upcoming(
                        tenantId,
                        OffsetDateTime.now(),
                        List.of(AppointmentStatus.SCHEDULED, AppointmentStatus.CONFIRMED),
                        PageRequest.of(0, 6))
                .stream()
                .map(AppointmentResponse::from)
                .toList();
        return new DashboardResponse(
                appointmentRepository.countByTenantIdAndAppointmentDateBetween(tenantId, start, end),
                patientRepository.countByTenantId(tenantId),
                revenue,
                expenses,
                revenue.subtract(expenses),
                upcoming
        );
    }
}
