package com.jfelipeosouza.saldos.modules.expenses.in;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jfelipeosouza.saldos.modules.expenses.enums.RecurrenceType;
import com.jfelipeosouza.saldos.modules.expenses.out.ExpensePeriodReport;
import com.jfelipeosouza.saldos.modules.expenses.out.ExpenseStatusReport;
import com.jfelipeosouza.saldos.modules.expenses.out.ExpenseSummaryReport;
import com.jfelipeosouza.saldos.modules.expenses.out.RecurringExpenseReport;
import com.jfelipeosouza.saldos.modules.expenses.services.ExpenseReportService;
import com.jfelipeosouza.saldos.modules.users.out.Response;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/expenses/reports")
@Tag(name = "Expense reports")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
    @ApiResponse(responseCode = "400", description = "Invalid report dates"),
    @ApiResponse(responseCode = "401", description = "Missing or invalid Bearer token")
})
public class ExpenseReportController {

    private final ExpenseReportService reportService;

    public ExpenseReportController(ExpenseReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/summary")
    @Operation(
        summary = "Summarize expenses by due date and current payment status",
        description = "Cancelled items are excluded from monetary totals; overdue status is derived from dueDate."
    )
    public ResponseEntity<Response<ExpenseSummaryReport>> summary(
        @RequestParam @Parameter(description = "Inclusive start date based on dueDate") LocalDate startDate,
        @RequestParam @Parameter(description = "Inclusive end date based on dueDate") LocalDate endDate
    ) {
        return ResponseEntity.ok(new Response<>("200", "Success", reportService.summary(startDate, endDate)));
    }

    @GetMapping("/daily")
    @Operation(summary = "Group expenses by due date")
    public ResponseEntity<Response<List<ExpensePeriodReport>>> daily(
        @RequestParam LocalDate startDate,
        @RequestParam LocalDate endDate
    ) {
        return ResponseEntity.ok(new Response<>("200", "Success", reportService.daily(startDate, endDate)));
    }

    @GetMapping("/monthly")
    @Operation(summary = "Group expenses by due month")
    public ResponseEntity<Response<List<ExpensePeriodReport>>> monthly(
        @RequestParam LocalDate startDate,
        @RequestParam LocalDate endDate
    ) {
        return ResponseEntity.ok(new Response<>("200", "Success", reportService.monthly(startDate, endDate)));
    }

    @GetMapping("/yearly")
    @Operation(summary = "Group expenses by due year")
    public ResponseEntity<Response<List<ExpensePeriodReport>>> yearly(
        @RequestParam LocalDate startDate,
        @RequestParam LocalDate endDate
    ) {
        return ResponseEntity.ok(new Response<>("200", "Success", reportService.yearly(startDate, endDate)));
    }

    @GetMapping("/status")
    @Operation(summary = "Distribute expenses by current status")
    public ResponseEntity<Response<List<ExpenseStatusReport>>> status(
        @RequestParam LocalDate startDate,
        @RequestParam LocalDate endDate
    ) {
        return ResponseEntity.ok(new Response<>("200", "Success", reportService.byStatus(startDate, endDate)));
    }

    @GetMapping("/recurring")
    @Operation(summary = "Forecast active recurring expenses for a due-date period")
    public ResponseEntity<Response<RecurringExpenseReport>> recurring(
        @RequestParam LocalDate startDate,
        @RequestParam LocalDate endDate,
        @RequestParam(required = false) RecurrenceType recurrenceType
    ) {
        return ResponseEntity.ok(new Response<>("200", "Success",
            reportService.recurring(startDate, endDate, recurrenceType)));
    }
}
