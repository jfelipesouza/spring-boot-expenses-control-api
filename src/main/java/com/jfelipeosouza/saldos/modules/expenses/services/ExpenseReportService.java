package com.jfelipeosouza.saldos.modules.expenses.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jfelipeosouza.saldos.modules.expenses.enums.ExpenseStatus;
import com.jfelipeosouza.saldos.modules.expenses.enums.RecurrenceType;
import com.jfelipeosouza.saldos.modules.expenses.models.ExpenseRecurrenceModel;
import com.jfelipeosouza.saldos.modules.expenses.models.ExpensesModel;
import com.jfelipeosouza.saldos.modules.expenses.out.ExpensePeriodReport;
import com.jfelipeosouza.saldos.modules.expenses.out.ExpenseStatusReport;
import com.jfelipeosouza.saldos.modules.expenses.out.ExpenseSummaryReport;
import com.jfelipeosouza.saldos.modules.expenses.out.RecurringExpenseReport;
import com.jfelipeosouza.saldos.modules.expenses.out.UpcomingExpense;
import com.jfelipeosouza.saldos.modules.expenses.repository.ExpenseRecurrenceRepository;
import com.jfelipeosouza.saldos.modules.expenses.repository.ExpensesRepository;
import com.jfelipeosouza.saldos.modules.users.models.UserModel;
import com.jfelipeosouza.saldos.modules.users.services.CurrentUserService;

@Service
public class ExpenseReportService {

    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2);
    private static final int MAX_REPORT_PERIOD_DAYS = 3660;
    private static final int MAX_UPCOMING_EXPENSES = 20;

    private final ExpensesRepository expensesRepository;
    private final ExpenseRecurrenceRepository recurrenceRepository;
    private final CurrentUserService currentUserService;

    public ExpenseReportService(
        ExpensesRepository expensesRepository,
        ExpenseRecurrenceRepository recurrenceRepository,
        CurrentUserService currentUserService
    ) {
        this.expensesRepository = expensesRepository;
        this.recurrenceRepository = recurrenceRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public ExpenseSummaryReport summary(LocalDate startDate, LocalDate endDate) {
        List<ExpensesModel> expenses = expenses(startDate, endDate);
        Totals totals = new Totals();
        long paid = 0;
        long pending = 0;
        long overdue = 0;
        long cancelled = 0;
        for (ExpensesModel expense : expenses) {
            ExpenseStatus status = effectiveStatus(expense);
            if (status == ExpenseStatus.CANCELLED) {
                cancelled++;
                continue;
            }
            BigDecimal value = ExpenseValueValidator.parsePositive(expense.getValue());
            totals.total = totals.total.add(value);

            
            if (status == ExpenseStatus.PAID) {
                totals.paid = totals.paid.add(value);
                paid++;
            } else if (status == ExpenseStatus.OVERDUE) {
                totals.overdue = totals.overdue.add(value);
                overdue++;
            } else {
                totals.pending = totals.pending.add(value);
                pending++;
            }
        }
        return new ExpenseSummaryReport(
            money(totals.total), money(totals.paid), money(totals.pending), money(totals.overdue),
            expenses.size(), paid, pending, overdue, cancelled
        );
    }

    @Transactional(readOnly = true)
    public List<ExpensePeriodReport> daily(LocalDate startDate, LocalDate endDate) {
        return groupByPeriod(startDate, endDate, ExpenseReportService::dayKey);
    }

    @Transactional(readOnly = true)
    public List<ExpensePeriodReport> monthly(LocalDate startDate, LocalDate endDate) {
        return groupByPeriod(startDate, endDate,
            date -> date.getYear() + "-" + String.format(Locale.ROOT, "%02d", date.getMonthValue()));
    }

    @Transactional(readOnly = true)
    public List<ExpensePeriodReport> yearly(LocalDate startDate, LocalDate endDate) {
        return groupByPeriod(startDate, endDate, date -> Integer.toString(date.getYear()));
    }

    @Transactional(readOnly = true)
    public List<ExpenseStatusReport> byStatus(LocalDate startDate, LocalDate endDate) {
        List<ExpensesModel> expenses = expenses(startDate, endDate);
        Map<ExpenseStatus, Totals> groups = new TreeMap<>();
        for (ExpenseStatus status : ExpenseStatus.values()) {
            groups.put(status, new Totals());
        }
        for (ExpensesModel expense : expenses) {
            ExpenseStatus status = effectiveStatus(expense);
            Totals totals = groups.get(status);
            totals.count++;
            totals.total = totals.total.add(ExpenseValueValidator.parsePositive(expense.getValue()));
        }
        return groups.entrySet().stream()
            .map(entry -> new ExpenseStatusReport(
                entry.getKey(), entry.getValue().count, money(entry.getValue().total)))
            .toList();
    }

    @Transactional(readOnly = true)
    public RecurringExpenseReport recurring(
        LocalDate startDate,
        LocalDate endDate,
        RecurrenceType recurrenceType
    ) {
        validatePeriod(startDate, endDate);
        UserModel user = currentUserService.requireCurrentUser();
        List<ExpenseRecurrenceModel> recurrences = recurrenceRepository.findAllByUser_Id(user.getId());

        long active = recurrences.stream()
            .filter(r -> Boolean.TRUE.equals(r.getActive()) && !Boolean.TRUE.equals(r.getFinished()))
            .count();
        long finished = recurrences.stream().filter(r -> Boolean.TRUE.equals(r.getFinished())).count();
        long paused = recurrences.size() - active - finished;

        BigDecimal expectedTotal = ZERO;
        List<UpcomingExpense> upcoming = new ArrayList<>();
        for (ExpenseRecurrenceModel recurrence : recurrences) {
            if (!Boolean.TRUE.equals(recurrence.getActive())
                || Boolean.TRUE.equals(recurrence.getFinished())
                || (recurrenceType != null && recurrence.getRecurrenceType() != recurrenceType)) {
                continue;
            }

            long generatedCount = expensesRepository.countByRecurrence_Id(recurrence.getId());
            int remaining = recurrence.getOccurrenceLimit() == null
                ? Integer.MAX_VALUE
                : Math.max(0, recurrence.getOccurrenceLimit() - Math.toIntExact(generatedCount));
            LocalDate dueDate = firstDueOnOrAfter(recurrence, startDate);
            int forecastCount = 0;
            while (!dueDate.isAfter(endDate)
                && forecastCount < remaining
                && (recurrence.getRecurrenceType() != RecurrenceType.UNTIL_DATE
                    || !dueDate.isAfter(recurrence.getEndDate()))) {
                BigDecimal value = ExpenseValueValidator.parsePositive(recurrence.getValue());
                expectedTotal = expectedTotal.add(value);
                upcoming.add(new UpcomingExpense(recurrence.getId(), recurrence.getName(),
                    recurrence.getValue(), dueDate));
                forecastCount++;
                dueDate = RecurrenceSchedule.nextDueDateAfter(
                    dueDate, recurrence.getStartDate(), recurrence.getIntervalMonths());
            }
        }
        upcoming.sort((left, right) -> left.dueDate().compareTo(right.dueDate()));
        return new RecurringExpenseReport(
            active,
            paused,
            finished,
            money(expectedTotal),
            upcoming.stream().limit(MAX_UPCOMING_EXPENSES).toList()
        );
    }

    private List<ExpensesModel> expenses(LocalDate startDate, LocalDate endDate) {
        validatePeriod(startDate, endDate);
        UserModel user = currentUserService.requireCurrentUser();
        return expensesRepository.findAllByUser_IdAndDueDateBetween(user.getId(), startDate, endDate);
    }

    private void validatePeriod(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate and endDate are required and startDate must not be after endDate");
        }
        if (ChronoUnit.DAYS.between(startDate, endDate) > MAX_REPORT_PERIOD_DAYS) {
            throw new IllegalArgumentException("The report period cannot exceed ten years");
        }
    }

    private LocalDate firstDueOnOrAfter(ExpenseRecurrenceModel recurrence, LocalDate reportStart) {
        LocalDate nextDueDate = RecurrenceSchedule.nextDueDate(recurrence);
        if (!nextDueDate.isBefore(reportStart)) {
            return nextDueDate;
        }

        long monthsToSkip = ChronoUnit.MONTHS.between(
            YearMonth.from(nextDueDate),
            YearMonth.from(reportStart)
        );
        long intervalsToSkip = (monthsToSkip + recurrence.getIntervalMonths() - 1)
            / recurrence.getIntervalMonths();
        YearMonth targetMonth = YearMonth.from(nextDueDate)
            .plusMonths(intervalsToSkip * recurrence.getIntervalMonths());
        int dayOfMonth = Math.min(recurrence.getStartDate().getDayOfMonth(), targetMonth.lengthOfMonth());
        LocalDate candidate = targetMonth.atDay(dayOfMonth);
        while (candidate.isBefore(reportStart)) {
            candidate = RecurrenceSchedule.nextDueDateAfter(
                candidate, recurrence.getStartDate(), recurrence.getIntervalMonths());
        }
        return candidate;
    }

    private List<ExpensePeriodReport> groupByPeriod(
        LocalDate startDate,
        LocalDate endDate,
        java.util.function.Function<LocalDate, String> keyFunction
    ) {
        Map<String, Totals> groups = new TreeMap<>();
        for (ExpensesModel expense : expenses(startDate, endDate)) {
            ExpenseStatus status = effectiveStatus(expense);
            if (status == ExpenseStatus.CANCELLED) {
                continue;
            }
            Totals totals = groups.computeIfAbsent(keyFunction.apply(expense.getDueDate()), ignored -> new Totals());
            BigDecimal value = ExpenseValueValidator.parsePositive(expense.getValue());
            totals.total = totals.total.add(value);
            if (status == ExpenseStatus.PAID) {
                totals.paid = totals.paid.add(value);
            } else if (status == ExpenseStatus.OVERDUE) {
                totals.overdue = totals.overdue.add(value);
            } else {
                totals.pending = totals.pending.add(value);
            }
        }
        return groups.entrySet().stream()
            .map(entry -> new ExpensePeriodReport(
                entry.getKey(), money(entry.getValue().total), money(entry.getValue().paid),
                money(entry.getValue().pending), money(entry.getValue().overdue)))
            .toList();
    }

    private ExpenseStatus effectiveStatus(ExpensesModel expense) {
        if (expense.getStatus() == ExpenseStatus.PENDING && expense.getDueDate().isBefore(LocalDate.now())) {
            return ExpenseStatus.OVERDUE;
        }
        return expense.getStatus();
    }

    private String money(BigDecimal value) {
        return value.setScale(2, RoundingMode.UNNECESSARY).toPlainString();
    }

    private static String dayKey(LocalDate date) {
        return date.toString();
    }

    private static class Totals {
        private BigDecimal total = ZERO;
        private BigDecimal paid = ZERO;
        private BigDecimal pending = ZERO;
        private BigDecimal overdue = ZERO;
        private long count;
    }
}
