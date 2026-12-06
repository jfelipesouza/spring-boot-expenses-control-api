package com.jfelipeosouza.saldos.modules.expenses.in.requests;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateExpenseRequest(
    @NotBlank @Size(max = 250) @Schema(example = "Rent") String name,
    @NotBlank @Size(max = 250) @Schema(example = "December rent") String description,
    @NotBlank @Size(max = 30)
    @Pattern(regexp = "^(0|[1-9][0-9]*)(\\.[0-9]{1,2})?$")
    @Schema(description = "Positive decimal string using a dot and up to two decimals", example = "1250.50")
    String value,
    @NotNull @Schema(example = "2026-12-31") LocalDate dueDate
) {
}
