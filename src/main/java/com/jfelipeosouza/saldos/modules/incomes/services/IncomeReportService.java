package com.jfelipeosouza.saldos.modules.incomes.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jfelipeosouza.saldos.modules.incomes.models.IncomeRecordModel;
import com.jfelipeosouza.saldos.modules.incomes.out.IncomeSummaryDTO;
import com.jfelipeosouza.saldos.modules.incomes.repository.IncomeRecordRepository;
import com.jfelipeosouza.saldos.modules.users.services.CurrentUserService;

@Service
public class IncomeReportService {

    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2);
    private static final long MAX_MONTHS = 120;

    private final IncomeRecordRepository recordRepository;
    private final CurrentUserService currentUserService;

    public IncomeReportService(
        IncomeRecordRepository recordRepository,
        CurrentUserService currentUserService
    ) {
        this.recordRepository = recordRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public IncomeSummaryDTO summary(LocalDate referenceMonth) {
        YearMonth month = referenceMonth == null ? YearMonth.now() : YearMonth.from(referenceMonth);
        List<IncomeRecordModel> records = records(
            month.atDay(1),
            month.atEndOfMonth()
        );
        return summarize(month.toString(), records);
    }

    @Transactional(readOnly = true)
    public List<IncomeSummaryDTO> monthly(LocalDate startMonth, LocalDate endMonth) {
        YearMonth start = requireMonth(startMonth, "startMonth");
        YearMonth end = requireMonth(endMonth, "endMonth");
        validateRange(start, end);

        Map<YearMonth, Totals> totalsByMonth = new TreeMap<>();
        for (YearMonth month = start; !month.isAfter(end); month = month.plusMonths(1)) {
            totalsByMonth.put(month, new Totals());
        }
        for (IncomeRecordModel record : records(start.atDay(1), end.atEndOfMonth())) {
            YearMonth month = YearMonth.from(record.getReferenceMonth());
            add(totalsByMonth.get(month), record);
        }
        return totalsByMonth.entrySet().stream()
            .map(entry -> entry.getValue().toDto(entry.getKey().toString()))
            .toList();
    }

    @Transactional(readOnly = true)
    public IncomeSummaryDTO yearly(int year) {
        if (year < 1 || year > 9999) {
            throw new IllegalArgumentException("year must be between 1 and 9999");
        }
        Year selectedYear = Year.of(year);
        List<IncomeRecordModel> records = records(
            selectedYear.atDay(1),
            selectedYear.atMonth(12).atEndOfMonth()
        );
        return summarize(Integer.toString(year), records);
    }

    private List<IncomeRecordModel> records(LocalDate startDate, LocalDate endDate) {
        UUID userId = currentUserService.requireCurrentUser().getId();
        return recordRepository.searchForUser(
            userId,
            null,
            startDate,
            endDate,
            null
        );
    }

    private IncomeSummaryDTO summarize(String period, List<IncomeRecordModel> records) {
        Totals totals = new Totals();
        records.forEach(record -> add(totals, record));
        return totals.toDto(period);
    }

    private void add(Totals totals, IncomeRecordModel record) {
        if (totals == null) {
            throw new IllegalStateException("Income record was outside the requested month range");
        }
        BigDecimal value = IncomeValueValidator.parse(record.getValue());
        totals.total = totals.total.add(value);
        totals.count++;
        if (record.isReceived()) {
            totals.received = totals.received.add(value);
            totals.receivedCount++;
        } else {
            totals.pending = totals.pending.add(value);
            totals.pendingCount++;
        }
    }

    private YearMonth requireMonth(LocalDate date, String parameterName) {
        if (date == null) {
            throw new IllegalArgumentException(parameterName + " is required");
        }
        return YearMonth.from(date);
    }

    private void validateRange(YearMonth start, YearMonth end) {
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("startMonth must not be after endMonth");
        }
        if (ChronoUnit.MONTHS.between(start, end) >= MAX_MONTHS) {
            throw new IllegalArgumentException("The report period cannot exceed 120 months");
        }
    }

    private static class Totals {
        private BigDecimal total = ZERO;
        private BigDecimal received = ZERO;
        private BigDecimal pending = ZERO;
        private long count;
        private long receivedCount;
        private long pendingCount;

        private IncomeSummaryDTO toDto(String period) {
            return new IncomeSummaryDTO(
                period,
                money(total),
                money(received),
                money(pending),
                count,
                receivedCount,
                pendingCount
            );
        }

        private static String money(BigDecimal amount) {
            return amount.setScale(2, RoundingMode.UNNECESSARY).toPlainString();
        }
    }
}
