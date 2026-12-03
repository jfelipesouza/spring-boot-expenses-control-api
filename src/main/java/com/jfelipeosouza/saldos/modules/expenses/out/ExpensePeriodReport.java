package com.jfelipeosouza.saldos.modules.expenses.out;

public record ExpensePeriodReport(
    String period,
    String totalExpenses,
    String totalPaid,
    String totalPending,
    String totalOverdue
) {
}
