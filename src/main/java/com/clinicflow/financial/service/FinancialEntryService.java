package com.clinicflow.financial.service;

import com.clinicflow.common.dto.PageResponse;
import com.clinicflow.common.security.CurrentUser;
import com.clinicflow.exception.NotFoundException;
import com.clinicflow.financial.dto.FinancialEntryRequest;
import com.clinicflow.financial.dto.FinancialEntryResponse;
import com.clinicflow.financial.dto.FinancialSummaryResponse;
import com.clinicflow.financial.entity.FinancialEntry;
import com.clinicflow.financial.entity.FinancialEntryType;
import com.clinicflow.financial.repository.FinancialEntryRepository;
import com.clinicflow.tenant.service.TenantService;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FinancialEntryService {

    private final FinancialEntryRepository financialEntryRepository;
    private final TenantService tenantService;
    private final CurrentUser currentUser;

    public FinancialEntryService(
            FinancialEntryRepository financialEntryRepository,
            TenantService tenantService,
            CurrentUser currentUser
    ) {
        this.financialEntryRepository = financialEntryRepository;
        this.tenantService = tenantService;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public PageResponse<FinancialEntryResponse> list(
            String search,
            FinancialEntryType type,
            String category,
            LocalDate from,
            LocalDate to,
            Pageable pageable
    ) {
        return PageResponse.from(financialEntryRepository.search(
                        currentUser.tenantId(), blankToNull(search), type, blankToNull(category), from, to, pageable)
                .map(FinancialEntryResponse::from));
    }

    @Transactional(readOnly = true)
    public FinancialSummaryResponse summary(LocalDate from, LocalDate to) {
        var tenantId = currentUser.tenantId();
        var income = financialEntryRepository.sumByType(tenantId, FinancialEntryType.INCOME, from, to);
        var expense = financialEntryRepository.sumByType(tenantId, FinancialEntryType.EXPENSE, from, to);
        return new FinancialSummaryResponse(income, expense, income.subtract(expense));
    }

    @Transactional
    public FinancialEntryResponse create(FinancialEntryRequest request) {
        var entry = new FinancialEntry();
        entry.setTenant(tenantService.requireById(currentUser.tenantId()));
        apply(entry, request);
        return FinancialEntryResponse.from(financialEntryRepository.save(entry));
    }

    @Transactional
    public FinancialEntryResponse update(UUID id, FinancialEntryRequest request) {
        var entry = requireEntry(id);
        apply(entry, request);
        return FinancialEntryResponse.from(financialEntryRepository.save(entry));
    }

    @Transactional
    public void delete(UUID id) {
        financialEntryRepository.delete(requireEntry(id));
    }

    private FinancialEntry requireEntry(UUID id) {
        return financialEntryRepository.findByIdAndTenantId(id, currentUser.tenantId())
                .orElseThrow(() -> new NotFoundException("Lançamento financeiro não encontrado"));
    }

    private void apply(FinancialEntry entry, FinancialEntryRequest request) {
        entry.setType(request.type());
        entry.setDescription(request.description());
        entry.setAmount(request.amount());
        entry.setCategory(request.category());
        entry.setDate(request.date());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
