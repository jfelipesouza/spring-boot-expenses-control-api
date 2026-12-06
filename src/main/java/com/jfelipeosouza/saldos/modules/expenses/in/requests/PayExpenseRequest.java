package com.jfelipeosouza.saldos.modules.expenses.in.requests;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record PayExpenseRequest(@NotNull @Schema(example = "2026-12-30") LocalDate payDate) {
}
