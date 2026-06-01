package com.clinicflow.common.dto;

import com.clinicflow.appointment.dto.AppointmentResponse;
import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(
        long todaysAppointments,
        long activePatients,
        BigDecimal revenue,
        BigDecimal expenses,
        BigDecimal balance,
        List<AppointmentResponse> upcomingAppointments
) {
}
