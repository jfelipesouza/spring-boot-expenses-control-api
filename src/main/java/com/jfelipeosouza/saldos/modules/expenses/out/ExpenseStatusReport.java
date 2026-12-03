package com.jfelipeosouza.saldos.modules.expenses.out;

import com.jfelipeosouza.saldos.modules.expenses.enums.ExpenseStatus;

public record ExpenseStatusReport(
    ExpenseStatus status,
    long count,
    String total
) {
}
