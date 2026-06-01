package com.clinicflow.appointment.dto;

import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;

public record RescheduleAppointmentRequest(
        @NotNull OffsetDateTime appointmentDate
) {
}
