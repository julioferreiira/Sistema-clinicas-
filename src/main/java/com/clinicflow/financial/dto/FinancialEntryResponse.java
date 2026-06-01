package com.clinicflow.financial.dto;

import com.clinicflow.financial.entity.FinancialEntry;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record FinancialEntryResponse(
        UUID id,
        UUID tenantId,
        String type,
        String description,
        BigDecimal amount,
        String category,
        LocalDate date,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static FinancialEntryResponse from(FinancialEntry entry) {
        return new FinancialEntryResponse(
                entry.getId(),
                entry.getTenant().getId(),
                entry.getType().name(),
                entry.getDescription(),
                entry.getAmount(),
                entry.getCategory(),
                entry.getDate(),
                entry.getCreatedAt(),
                entry.getUpdatedAt()
        );
    }
}
