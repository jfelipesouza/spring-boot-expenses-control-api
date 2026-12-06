package com.jfelipeosouza.saldos.modules.incomes.in.requests;

import com.jfelipeosouza.saldos.modules.incomes.enums.IncomeType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateIncomeSourceRequest(
    @NotBlank @Size(max = 150) @Schema(example = "Salário mensal") String name,
    @NotNull IncomeType type,
    boolean variable
) {
}
