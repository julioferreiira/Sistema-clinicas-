package com.clinicflow.user.dto;

import com.clinicflow.user.entity.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateUserRequest(
        @NotBlank String name,
        @Email @NotBlank String email,
        @NotNull UserRole role,
        boolean active
) {
}
