package com.jfelipeosouza.saldos.modules.expenses.out;

public record ExpenseSummaryReport(
    String totalExpenses,
    String totalPaid,
    String totalPending,
    String totalOverdue,
    long expenseCount,
    long paidCount,
    long pendingCount,
    long overdueCount,
    long cancelledCount
) {
}
