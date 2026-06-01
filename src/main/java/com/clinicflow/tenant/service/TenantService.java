package com.clinicflow.tenant.service;

import com.clinicflow.common.security.CurrentUser;
import com.clinicflow.exception.NotFoundException;
import com.clinicflow.tenant.dto.TenantResponse;
import com.clinicflow.tenant.dto.UpdateTenantRequest;
import com.clinicflow.tenant.entity.Tenant;
import com.clinicflow.tenant.entity.TenantPlan;
import com.clinicflow.tenant.repository.TenantRepository;
import java.text.Normalizer;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TenantService {

    private final TenantRepository tenantRepository;
    private final CurrentUser currentUser;

    public TenantService(TenantRepository tenantRepository, CurrentUser currentUser) {
        this.tenantRepository = tenantRepository;
        this.currentUser = currentUser;
    }

    @Transactional
    public Tenant create(String name) {
        var tenant = new Tenant();
        tenant.setName(name);
        tenant.setPlan(TenantPlan.STARTER);
        tenant.setActive(true);
        tenant.setSlug(uniqueSlug(name));
        return tenantRepository.save(tenant);
    }

    @Transactional(readOnly = true)
    public TenantResponse getCurrentTenant() {
        return TenantResponse.from(findCurrentTenant());
    }

    @Transactional
    public TenantResponse updateCurrentTenant(UpdateTenantRequest request) {
        var tenant = findCurrentTenant();
        tenant.setName(request.name());
        return TenantResponse.from(tenantRepository.save(tenant));
    }

    @Transactional(readOnly = true)
    public Tenant requireById(UUID tenantId) {
        return tenantRepository.findById(tenantId)
                .filter(Tenant::isActive)
                .orElseThrow(() -> new NotFoundException("Tenant não encontrado"));
    }

    private Tenant findCurrentTenant() {
        return requireById(currentUser.tenantId());
    }

    private String uniqueSlug(String name) {
        var base = slugify(name);
        var candidate = base;
        var suffix = 2;
        while (tenantRepository.existsBySlug(candidate)) {
            candidate = base + "-" + suffix;
            suffix++;
        }
        return candidate;
    }

    private String slugify(String value) {
        var normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        return normalized.isBlank() ? "clinicflow" : normalized;
    }
}
