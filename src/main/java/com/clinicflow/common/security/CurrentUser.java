package com.clinicflow.common.security;

import com.clinicflow.security.ClinicUserDetails;
import java.util.UUID;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {

    public UUID userId() {
        return principal().user().getId();
    }

    public UUID tenantId() {
        return principal().user().getTenant().getId();
    }

    public String role() {
        return principal().user().getRole().name();
    }

    private ClinicUserDetails principal() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof ClinicUserDetails details)) {
            throw new IllegalStateException("Authenticated user not available");
        }
        return details;
    }
}
