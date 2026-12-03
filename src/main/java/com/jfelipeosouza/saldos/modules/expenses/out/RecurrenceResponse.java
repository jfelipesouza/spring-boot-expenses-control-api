package com.jfelipeosouza.saldos.modules.expenses.out;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.jfelipeosouza.saldos.modules.expenses.enums.RecurrenceType;

public record RecurrenceResponse(
    UUID id,
    String name,
    String description,
    String value,
    LocalDate startDate,
    RecurrenceType recurrenceType,
    Integer intervalMonths,
    LocalDate endDate,
    Integer occurrenceLimit,
    boolean active,
    boolean finished,
    LocalDate lastGeneratedDueDate,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
