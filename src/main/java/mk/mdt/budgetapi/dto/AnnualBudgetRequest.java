package mk.mdt.budgetapi.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AnnualBudgetRequest(
        @NotNull @Positive Integer fiscalYear,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotBlank @Size(max = 200) String sourceReference,
        @Size(max = 1000) String notes
) {}
