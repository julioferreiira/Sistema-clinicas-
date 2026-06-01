package com.clinicflow.auth.dto;

import com.clinicflow.tenant.dto.TenantResponse;
import com.clinicflow.user.dto.UserResponse;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresInSeconds,
        UserResponse user,
        TenantResponse tenant
) {
}
