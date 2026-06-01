package com.clinicflow.financial.controller;

import com.clinicflow.common.dto.ApiResponse;
import com.clinicflow.common.dto.PageResponse;
import com.clinicflow.financial.dto.FinancialEntryRequest;
import com.clinicflow.financial.dto.FinancialEntryResponse;
import com.clinicflow.financial.dto.FinancialSummaryResponse;
import com.clinicflow.financial.entity.FinancialEntryType;
import com.clinicflow.financial.service.FinancialEntryService;
import jakarta.validation.Valid;
import java.time.LocalDate;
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
@RequestMapping("/api/v1/financial-entries")
@PreAuthorize("hasAnyRole('ADMIN','SECRETARIA')")
public class FinancialEntryController {

    private final FinancialEntryService financialEntryService;

    public FinancialEntryController(FinancialEntryService financialEntryService) {
        this.financialEntryService = financialEntryService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<FinancialEntryResponse>>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) FinancialEntryType type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        var pageable = PageRequest.of(page, size, Sort.by("date").descending());
        return ResponseEntity.ok(ApiResponse.success("Financeiro carregado com sucesso",
                financialEntryService.list(search, type, category, from, to, pageable)));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<FinancialSummaryResponse>> summary(
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to
    ) {
        return ResponseEntity.ok(ApiResponse.success("Resumo financeiro carregado com sucesso", financialEntryService.summary(from, to)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FinancialEntryResponse>> create(@Valid @RequestBody FinancialEntryRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Lançamento criado com sucesso", financialEntryService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<FinancialEntryResponse>> update(@PathVariable UUID id, @Valid @RequestBody FinancialEntryRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Lançamento atualizado com sucesso", financialEntryService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        financialEntryService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Lançamento removido com sucesso", null));
    }
}
