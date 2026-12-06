package com.jfelipeosouza.saldos.modules.incomes.out;

import java.time.LocalDate;
import java.util.UUID;

public record IncomeRecordDTO(
    UUID id,
    UUID sourceId,
    String sourceName,
    LocalDate referenceMonth,
    String value,
    boolean received,
    LocalDate receivedAt
) {
}
