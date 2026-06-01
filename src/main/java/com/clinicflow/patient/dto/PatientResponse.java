package com.clinicflow.patient.dto;

import com.clinicflow.patient.entity.Patient;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PatientResponse(
        UUID id,
        UUID tenantId,
        String name,
        String phone,
        String email,
        String cpf,
        LocalDate birthDate,
        String notes,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static PatientResponse from(Patient patient) {
        return new PatientResponse(
                patient.getId(),
                patient.getTenant().getId(),
                patient.getName(),
                patient.getPhone(),
                patient.getEmail(),
                patient.getCpf(),
                patient.getBirthDate(),
                patient.getNotes(),
                patient.getCreatedAt(),
                patient.getUpdatedAt()
        );
    }
}
