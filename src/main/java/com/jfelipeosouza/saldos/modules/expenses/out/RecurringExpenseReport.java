package com.jfelipeosouza.saldos.modules.expenses.out;

import java.util.List;

public record RecurringExpenseReport(
    long activeRecurrences,
    long pausedRecurrences,
    long finishedRecurrences,
    String expectedTotal,
    List<UpcomingExpense> upcomingExpenses
) {
}
