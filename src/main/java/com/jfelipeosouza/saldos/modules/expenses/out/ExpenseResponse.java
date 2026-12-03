package com.jfelipeosouza.saldos.modules.expenses.out;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
