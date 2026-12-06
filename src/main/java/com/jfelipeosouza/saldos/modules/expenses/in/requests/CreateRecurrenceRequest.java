package com.jfelipeosouza.saldos.modules.expenses.in.requests;

import java.time.LocalDate;

import com.jfelipeosouza.saldos.modules.expenses.enums.RecurrenceType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateRecurrenceRequest(
    @NotBlank @Size(max = 250) @Schema(example = "Rent") String name,
    @Size(max = 500) @Schema(example = "Monthly rent") String description,
    @NotBlank @Size(max = 30)
    @Pattern(regexp = "^(0|[1-9][0-9]*)(\\.[0-9]{1,2})?$")
    @Schema(description = "Positive decimal string using a dot and up to two decimals", example = "1250.50")
    String value,
    @NotNull @Schema(example = "2026-01-31") LocalDate startDate,
    @NotNull @Schema(example = "UNTIL_DATE") RecurrenceType recurrenceType,
    @NotNull @Positive @Schema(example = "1") Integer intervalMonths,
    LocalDate endDate,
    @Positive Integer occurrenceLimit
) {
}
