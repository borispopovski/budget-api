package mk.mdt.budgetapi.dto;

import mk.mdt.budgetapi.entity.AnnualBudgetStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AnnualBudgetResponse(
        Long id,
        Integer fiscalYear,
        BigDecimal amount,
        String sourceReference,
        String notes,
        AnnualBudgetStatus status,
        String createdByEmail,
        LocalDateTime createdAt,
        String approvedByEmail,
        LocalDateTime approvedAt
) {}
