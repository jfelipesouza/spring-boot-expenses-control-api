package com.jfelipeosouza.saldos.modules.expenses.in;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

public record PayExpenseRequest(@NotNull @Schema(example = "2026-12-30") LocalDate payDate) {
}
