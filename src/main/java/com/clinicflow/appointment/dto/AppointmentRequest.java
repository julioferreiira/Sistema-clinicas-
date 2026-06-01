package com.clinicflow.appointment.dto;

import com.clinicflow.appointment.entity.AppointmentStatus;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AppointmentRequest(
        @NotNull UUID patientId,
        @NotNull UUID professionalId,
        @NotNull OffsetDateTime appointmentDate,
        AppointmentStatus status,
        String notes
) {
}
