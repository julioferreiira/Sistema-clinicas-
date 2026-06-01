package com.clinicflow.appointment.controller;

import com.clinicflow.appointment.dto.AppointmentRequest;
import com.clinicflow.appointment.dto.AppointmentResponse;
import com.clinicflow.appointment.dto.RescheduleAppointmentRequest;
import com.clinicflow.appointment.entity.AppointmentStatus;
import com.clinicflow.appointment.service.AppointmentService;
import com.clinicflow.common.dto.ApiResponse;
import com.clinicflow.common.dto.PageResponse;
import jakarta.validation.Valid;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(required = false) UUID patientId,
            @RequestParam(required = false) UUID professionalId,
            @RequestParam(required = false) OffsetDateTime from,
            @RequestParam(required = false) OffsetDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        var pageable = PageRequest.of(page, size, Sort.by("appointmentDate").ascending());
        return ResponseEntity.ok(ApiResponse.success("Agenda carregada com sucesso",
                appointmentService.list(search, status, patientId, professionalId, from, to, pageable)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SECRETARIA','PROFISSIONAL')")
    public ResponseEntity<ApiResponse<AppointmentResponse>> create(@Valid @RequestBody AppointmentRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Consulta criada com sucesso", appointmentService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SECRETARIA','PROFISSIONAL')")
    public ResponseEntity<ApiResponse<AppointmentResponse>> update(@PathVariable UUID id, @Valid @RequestBody AppointmentRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Consulta atualizada com sucesso", appointmentService.update(id, request)));
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN','SECRETARIA','PROFISSIONAL')")
    public ResponseEntity<ApiResponse<AppointmentResponse>> cancel(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Consulta cancelada com sucesso", appointmentService.cancel(id)));
    }

    @PutMapping("/{id}/reschedule")
    @PreAuthorize("hasAnyRole('ADMIN','SECRETARIA','PROFISSIONAL')")
    public ResponseEntity<ApiResponse<AppointmentResponse>> reschedule(
            @PathVariable UUID id,
            @Valid @RequestBody RescheduleAppointmentRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Consulta reagendada com sucesso", appointmentService.reschedule(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        appointmentService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Consulta removida com sucesso", null));
    }
}
