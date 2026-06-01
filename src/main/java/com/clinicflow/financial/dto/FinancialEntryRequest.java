package com.clinicflow.financial.dto;

import com.clinicflow.financial.entity.FinancialEntryType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record FinancialEntryRequest(
        @NotNull FinancialEntryType type,
        @NotBlank String description,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotBlank String category,
        @NotNull LocalDate date
) {
}
