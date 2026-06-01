package com.clinicflow.appointment.dto;

import com.clinicflow.appointment.entity.Appointment;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AppointmentResponse(
        UUID id,
        UUID tenantId,
        UUID patientId,
        String patientName,
        UUID professionalId,
        String professionalName,
        OffsetDateTime appointmentDate,
        String status,
        String notes,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static AppointmentResponse from(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getTenant().getId(),
                appointment.getPatient().getId(),
                appointment.getPatient().getName(),
                appointment.getProfessional().getId(),
                appointment.getProfessional().getName(),
                appointment.getAppointmentDate(),
                appointment.getStatus().name(),
                appointment.getNotes(),
                appointment.getCreatedAt(),
                appointment.getUpdatedAt()
        );
    }
}
