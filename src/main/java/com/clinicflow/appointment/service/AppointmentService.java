package com.clinicflow.appointment.service;

import com.clinicflow.appointment.dto.AppointmentRequest;
import com.clinicflow.appointment.dto.AppointmentResponse;
import com.clinicflow.appointment.dto.RescheduleAppointmentRequest;
import com.clinicflow.appointment.entity.Appointment;
import com.clinicflow.appointment.entity.AppointmentStatus;
import com.clinicflow.appointment.repository.AppointmentRepository;
import com.clinicflow.common.dto.PageResponse;
import com.clinicflow.common.security.CurrentUser;
import com.clinicflow.exception.BusinessException;
import com.clinicflow.exception.NotFoundException;
import com.clinicflow.patient.repository.PatientRepository;
import com.clinicflow.tenant.service.TenantService;
import com.clinicflow.user.entity.UserRole;
import com.clinicflow.user.repository.UserRepository;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final TenantService tenantService;
    private final CurrentUser currentUser;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            PatientRepository patientRepository,
            UserRepository userRepository,
            TenantService tenantService,
            CurrentUser currentUser
    ) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
        this.tenantService = tenantService;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public PageResponse<AppointmentResponse> list(
            String search,
            AppointmentStatus status,
            UUID patientId,
            UUID professionalId,
            OffsetDateTime from,
            OffsetDateTime to,
            Pageable pageable
    ) {
        return PageResponse.from(appointmentRepository.search(
                        currentUser.tenantId(), blankToNull(search), status, patientId, professionalId, from, to, pageable)
                .map(AppointmentResponse::from));
    }

    @Transactional
    public AppointmentResponse create(AppointmentRequest request) {
        var appointment = new Appointment();
        appointment.setTenant(tenantService.requireById(currentUser.tenantId()));
        apply(appointment, request);
        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

    @Transactional
    public AppointmentResponse update(UUID id, AppointmentRequest request) {
        var appointment = requireAppointment(id);
        apply(appointment, request);
        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

    @Transactional
    public AppointmentResponse cancel(UUID id) {
        var appointment = requireAppointment(id);
        appointment.setStatus(AppointmentStatus.CANCELLED);
        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

    @Transactional
    public AppointmentResponse reschedule(UUID id, RescheduleAppointmentRequest request) {
        var appointment = requireAppointment(id);
        appointment.setAppointmentDate(request.appointmentDate());
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

    @Transactional
    public void delete(UUID id) {
        appointmentRepository.delete(requireAppointment(id));
    }

    public Appointment requireAppointment(UUID id) {
        return appointmentRepository.findByIdAndTenantId(id, currentUser.tenantId())
                .orElseThrow(() -> new NotFoundException("Consulta não encontrada"));
    }

    private void apply(Appointment appointment, AppointmentRequest request) {
        var tenantId = currentUser.tenantId();
        var patient = patientRepository.findByIdAndTenantId(request.patientId(), tenantId)
                .orElseThrow(() -> new NotFoundException("Paciente não encontrado"));
        var professional = userRepository.findByIdAndTenantId(request.professionalId(), tenantId)
                .orElseThrow(() -> new NotFoundException("Profissional não encontrado"));
        if (professional.getRole() != UserRole.PROFISSIONAL && professional.getRole() != UserRole.ADMIN) {
            throw new BusinessException("Usuário selecionado não pode atender consultas");
        }
        appointment.setPatient(patient);
        appointment.setProfessional(professional);
        appointment.setAppointmentDate(request.appointmentDate());
        appointment.setStatus(request.status() == null ? AppointmentStatus.SCHEDULED : request.status());
        appointment.setNotes(request.notes());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
