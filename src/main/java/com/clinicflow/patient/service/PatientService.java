package com.clinicflow.patient.service;

import com.clinicflow.common.dto.PageResponse;
import com.clinicflow.common.security.CurrentUser;
import com.clinicflow.exception.NotFoundException;
import com.clinicflow.patient.dto.PatientRequest;
import com.clinicflow.patient.dto.PatientResponse;
import com.clinicflow.patient.entity.Patient;
import com.clinicflow.patient.repository.PatientRepository;
import com.clinicflow.tenant.service.TenantService;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final TenantService tenantService;
    private final CurrentUser currentUser;

    public PatientService(PatientRepository patientRepository, TenantService tenantService, CurrentUser currentUser) {
        this.patientRepository = patientRepository;
        this.tenantService = tenantService;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public PageResponse<PatientResponse> list(String search, String cpf, Pageable pageable) {
        return PageResponse.from(patientRepository.search(currentUser.tenantId(), blankToNull(search), blankToNull(cpf), pageable)
                .map(PatientResponse::from));
    }

    @Transactional(readOnly = true)
    public PatientResponse get(UUID id) {
        return PatientResponse.from(requirePatient(id));
    }

    @Transactional
    public PatientResponse create(PatientRequest request) {
        var patient = new Patient();
        patient.setTenant(tenantService.requireById(currentUser.tenantId()));
        apply(patient, request);
        return PatientResponse.from(patientRepository.save(patient));
    }

    @Transactional
    public PatientResponse update(UUID id, PatientRequest request) {
        var patient = requirePatient(id);
        apply(patient, request);
        return PatientResponse.from(patientRepository.save(patient));
    }

    @Transactional
    public void delete(UUID id) {
        patientRepository.delete(requirePatient(id));
    }

    public Patient requirePatient(UUID id) {
        return patientRepository.findByIdAndTenantId(id, currentUser.tenantId())
                .orElseThrow(() -> new NotFoundException("Paciente não encontrado"));
    }

    private void apply(Patient patient, PatientRequest request) {
        patient.setName(request.name());
        patient.setPhone(request.phone());
        patient.setEmail(request.email());
        patient.setCpf(request.cpf());
        patient.setBirthDate(request.birthDate());
        patient.setNotes(request.notes());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
