package com.jfelipeosouza.saldos.modules.expenses.out;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.jfelipeosouza.saldos.modules.expenses.enums.ExpenseStatus;

public record ExpenseResponse(
    UUID expensesId,
    String name,
    String description,
    String value,
    LocalDate dueDate,
    LocalDate payDate,
    ExpenseStatus status,
    UUID recurrenceId,
    Integer recurrenceOccurrence,
    Instant createdAt,
    Instant updatedAt
) {
}
