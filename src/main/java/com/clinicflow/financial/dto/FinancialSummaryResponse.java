package com.clinicflow.financial.dto;

import java.math.BigDecimal;

public record FinancialSummaryResponse(
        BigDecimal income,
        BigDecimal expense,
        BigDecimal balance
) {
}
