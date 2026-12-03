package com.jfelipeosouza.saldos.modules.expenses.services;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.jfelipeosouza.saldos.modules.expenses.models.ExpenseRecurrenceModel;

class RecurrenceScheduleTest {

    @Test
    void clampsEndOfMonthDatesWithoutDriftingTheOriginalDay() {
        ExpenseRecurrenceModel recurrence = new ExpenseRecurrenceModel();
        recurrence.setStartDate(LocalDate.of(2026, 1, 31));
        recurrence.setIntervalMonths(1);

        assertEquals(LocalDate.of(2026, 1, 31), RecurrenceSchedule.nextDueDate(recurrence));

        recurrence.setLastGeneratedDueDate(LocalDate.of(2026, 1, 31));
        assertEquals(LocalDate.of(2026, 2, 28), RecurrenceSchedule.nextDueDate(recurrence));

        recurrence.setLastGeneratedDueDate(LocalDate.of(2026, 2, 28));
        assertEquals(LocalDate.of(2026, 3, 31), RecurrenceSchedule.nextDueDate(recurrence));
    }

    @Test
    void supportsIntervalChangesAfterGeneratedOccurrences() {
        LocalDate nextDueDate = RecurrenceSchedule.nextDueDateAfter(
            LocalDate.of(2026, 1, 31),
            LocalDate.of(2026, 1, 31),
            2
        );

        assertEquals(LocalDate.of(2026, 3, 31), nextDueDate);
    }

    @Test
    void startsAtTheNewStartDateWhenConfigurationMovesForward() {
        ExpenseRecurrenceModel recurrence = new ExpenseRecurrenceModel();
        recurrence.setStartDate(LocalDate.of(2026, 3, 15));
        recurrence.setLastGeneratedDueDate(LocalDate.of(2026, 1, 31));
        recurrence.setIntervalMonths(1);

        assertEquals(LocalDate.of(2026, 3, 15), RecurrenceSchedule.nextDueDate(recurrence));
    }
}
