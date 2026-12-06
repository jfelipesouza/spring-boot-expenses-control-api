package com.jfelipeosouza.saldos.modules.expenses.in;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jfelipeosouza.saldos.dto.Response;
import com.jfelipeosouza.saldos.modules.expenses.enums.RecurrenceType;
import com.jfelipeosouza.saldos.modules.expenses.out.ExpensePeriodReport;
import com.jfelipeosouza.saldos.modules.expenses.out.ExpenseStatusReport;
import com.jfelipeosouza.saldos.modules.expenses.out.ExpenseSummaryReport;
import com.jfelipeosouza.saldos.modules.expenses.out.RecurringExpenseReport;
import com.jfelipeosouza.saldos.modules.expenses.services.ExpenseReportService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/expenses/reports")
@Tag(name = "Relatórios de despesas")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
    @ApiResponse(responseCode = "400", description = "Datas do relatório inválidas"),
    @ApiResponse(responseCode = "401", description = "Token Bearer ausente ou inválido")
})
public class ExpenseReportController {

    private final ExpenseReportService reportService;

    public ExpenseReportController(ExpenseReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/summary")
    @Operation(
        summary = "Resume as despesas por vencimento e situação atual do pagamento",
        description = "Itens cancelados não são incluídos nos totais monetários; a situação de atraso é determinada pela data de vencimento."
    )
    public ResponseEntity<Response<ExpenseSummaryReport>> summary(
        @RequestParam @Parameter(description = "Data inicial inclusiva, baseada na data de vencimento") LocalDate startDate,
        @RequestParam @Parameter(description = "Data final inclusiva, baseada na data de vencimento") LocalDate endDate
    ) {
        return ResponseEntity.ok(new Response<>("200", "Success", reportService.summary(startDate, endDate)));
    }

    @GetMapping("/daily")
    @Operation(summary = "Agrupa despesas por data de vencimento")
    public ResponseEntity<Response<List<ExpensePeriodReport>>> daily(
        @RequestParam LocalDate startDate,
        @RequestParam LocalDate endDate
    ) {
        return ResponseEntity.ok(new Response<>("200", "Success", reportService.daily(startDate, endDate)));
    }

    @GetMapping("/monthly")
    @Operation(summary = "Agrupa despesas por mês de vencimento")
    public ResponseEntity<Response<List<ExpensePeriodReport>>> monthly(
        @RequestParam LocalDate startDate,
        @RequestParam LocalDate endDate
    ) {
        return ResponseEntity.ok(new Response<>("200", "Success", reportService.monthly(startDate, endDate)));
    }

    @GetMapping("/yearly")
    @Operation(summary = "Agrupa despesas por ano de vencimento")
    public ResponseEntity<Response<List<ExpensePeriodReport>>> yearly(
        @RequestParam LocalDate startDate,
        @RequestParam LocalDate endDate
    ) {
        return ResponseEntity.ok(new Response<>("200", "Success", reportService.yearly(startDate, endDate)));
    }

    @GetMapping("/status")
    @Operation(summary = "Distribui despesas por situação atual")
    public ResponseEntity<Response<List<ExpenseStatusReport>>> status(
        @RequestParam LocalDate startDate,
        @RequestParam LocalDate endDate
    ) {
        return ResponseEntity.ok(new Response<>("200", "Success", reportService.byStatus(startDate, endDate)));
    }

    @GetMapping("/recurring")
    @Operation(summary = "Projeta despesas recorrentes ativas para um período de vencimentos")
    public ResponseEntity<Response<RecurringExpenseReport>> recurring(
        @RequestParam LocalDate startDate,
        @RequestParam LocalDate endDate,
        @RequestParam(required = false) RecurrenceType recurrenceType
    ) {
        return ResponseEntity.ok(new Response<>("200", "Success",
            reportService.recurring(startDate, endDate, recurrenceType)));
    }
}
