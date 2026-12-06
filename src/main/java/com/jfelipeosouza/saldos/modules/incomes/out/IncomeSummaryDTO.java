package com.jfelipeosouza.saldos.modules.incomes.out;

public record IncomeSummaryDTO(
    String period,
    String total,
    String received,
    String pending,
    long recordCount,
    long receivedCount,
    long pendingCount
) {
}
