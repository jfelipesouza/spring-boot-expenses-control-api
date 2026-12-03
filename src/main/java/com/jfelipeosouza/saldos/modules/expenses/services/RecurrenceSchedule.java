package com.jfelipeosouza.saldos.modules.expenses.services;

import java.time.LocalDate;
import java.time.YearMonth;

import com.jfelipeosouza.saldos.modules.expenses.models.ExpenseRecurrenceModel;

public final class RecurrenceSchedule {

    private RecurrenceSchedule() {
    }

    public static LocalDate nextDueDate(ExpenseRecurrenceModel recurrence) {
        LocalDate lastDueDate = recurrence.getLastGeneratedDueDate();
        if (lastDueDate == null) {
            return recurrence.getStartDate();
        }

        LocalDate nextDueDate = nextDueDateAfter(
            lastDueDate, recurrence.getStartDate(), recurrence.getIntervalMonths());
        return nextDueDate.isBefore(recurrence.getStartDate())
            ? recurrence.getStartDate()
            : nextDueDate;
    }

    public static LocalDate nextDueDateAfter(LocalDate lastDueDate, LocalDate startDate, int intervalMonths) {
        YearMonth targetMonth = YearMonth.from(lastDueDate).plusMonths(intervalMonths);
        int dayOfMonth = Math.min(startDate.getDayOfMonth(), targetMonth.lengthOfMonth());
        return targetMonth.atDay(dayOfMonth);
    }
}
