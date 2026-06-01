package com.clinicflow.tenant.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateTenantRequest(
        @NotBlank String name
) {
}
