package com.clinicflow.common.controller;

import com.clinicflow.common.dto.ApiResponse;
import com.clinicflow.common.dto.DashboardResponse;
import com.clinicflow.common.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<DashboardResponse>> get() {
        return ResponseEntity.ok(ApiResponse.success("Dashboard carregado com sucesso", dashboardService.get()));
    }
}
