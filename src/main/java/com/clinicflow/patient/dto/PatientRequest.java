package com.clinicflow.patient.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record PatientRequest(
        @NotBlank String name,
        String phone,
        @Email String email,
        String cpf,
        LocalDate birthDate,
        String notes
) {
}
