package com.clinicflow.tenant.controller;

import com.clinicflow.common.dto.ApiResponse;
import com.clinicflow.tenant.dto.TenantResponse;
import com.clinicflow.tenant.dto.UpdateTenantRequest;
import com.clinicflow.tenant.service.TenantService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tenants")
public class TenantController {

    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<TenantResponse>> me() {
        return ResponseEntity.ok(ApiResponse.success("Tenant carregado com sucesso", tenantService.getCurrentTenant()));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<TenantResponse>> update(@Valid @RequestBody UpdateTenantRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Tenant atualizado com sucesso", tenantService.updateCurrentTenant(request)));
    }
}
