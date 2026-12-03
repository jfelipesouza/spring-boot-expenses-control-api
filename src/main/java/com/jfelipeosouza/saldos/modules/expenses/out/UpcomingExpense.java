package com.jfelipeosouza.saldos.modules.expenses.out;

import java.time.LocalDate;
import java.util.UUID;

public record UpcomingExpense(
    UUID recurrenceId,
    String name,
    String value,
    LocalDate dueDate
) {
}
