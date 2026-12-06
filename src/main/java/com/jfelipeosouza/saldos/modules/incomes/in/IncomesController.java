package com.jfelipeosouza.saldos.modules.incomes.in;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jfelipeosouza.saldos.dto.Response;
import com.jfelipeosouza.saldos.modules.incomes.in.requests.CreateIncomeRecordRequest;
import com.jfelipeosouza.saldos.modules.incomes.in.requests.CreateIncomeSourceRequest;
import com.jfelipeosouza.saldos.modules.incomes.in.requests.UpdateIncomeRecordRequest;
import com.jfelipeosouza.saldos.modules.incomes.in.requests.UpdateIncomeSourceRequest;
import com.jfelipeosouza.saldos.modules.incomes.out.IncomeRecordDTO;
import com.jfelipeosouza.saldos.modules.incomes.out.IncomeSourceDTO;
import com.jfelipeosouza.saldos.modules.incomes.out.IncomeSummaryDTO;
import com.jfelipeosouza.saldos.modules.incomes.services.IncomeReportService;
import com.jfelipeosouza.saldos.modules.incomes.services.IncomeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/incomes")
@Tag(name = "Incomes")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
    @ApiResponse(responseCode = "400", description = "Invalid request or report period"),
    @ApiResponse(responseCode = "401", description = "Missing or invalid Bearer token"),
    @ApiResponse(responseCode = "404", description = "Income resource not found for the authenticated user"),
    @ApiResponse(responseCode = "409", description = "Business rule or data conflict")
})
public class IncomesController {

    private final IncomeService incomeService;
    private final IncomeReportService reportService;

    public IncomesController(IncomeService incomeService, IncomeReportService reportService) {
        this.incomeService = incomeService;
        this.reportService = reportService;
    }

    @PostMapping("/sources")
    @Operation(summary = "Create an income source")
    public ResponseEntity<Response<IncomeSourceDTO>> createSource(
        @Valid @RequestBody CreateIncomeSourceRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new Response<>("201", "Income source created", incomeService.createSource(request)));
    }

    @GetMapping("/sources")
    @Operation(summary = "List the authenticated user's income sources")
    public ResponseEntity<Response<List<IncomeSourceDTO>>> listSources() {
        return ResponseEntity.ok(new Response<>("200", "Success", incomeService.listSources()));
    }

    @GetMapping("/sources/{id}")
    @Operation(summary = "Get an income source owned by the authenticated user")
    public ResponseEntity<Response<IncomeSourceDTO>> getSource(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Success", incomeService.getSource(id)));
    }

    @PutMapping("/sources/{id}")
    @Operation(summary = "Update an income source")
    public ResponseEntity<Response<IncomeSourceDTO>> updateSource(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateIncomeSourceRequest request
    ) {
        return ResponseEntity.ok(new Response<>("200", "Income source updated",
            incomeService.updateSource(id, request)));
    }

    @PatchMapping("/sources/{id}/activate")
    @Operation(summary = "Activate an income source")
    public ResponseEntity<Response<IncomeSourceDTO>> activateSource(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Income source activated",
            incomeService.setSourceActive(id, true)));
    }

    @PatchMapping("/sources/{id}/deactivate")
    @Operation(summary = "Deactivate an income source without removing its history")
    public ResponseEntity<Response<IncomeSourceDTO>> deactivateSource(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Income source deactivated",
            incomeService.setSourceActive(id, false)));
    }

    @DeleteMapping("/sources/{id}")
    @Operation(summary = "Delete an income source or deactivate it when it has historical records")
    public ResponseEntity<Response<IncomeSourceDTO>> deleteSource(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Income source deleted or deactivated",
            incomeService.deleteSource(id)));
    }

    @PostMapping("/records")
    @Operation(
        summary = "Create an income record",
        description = "The reference date is normalized to the first day of its month. "
            + "Values use a dot decimal separator and no currency symbol."
    )
    public ResponseEntity<Response<IncomeRecordDTO>> createRecord(
        @Valid @RequestBody CreateIncomeRecordRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new Response<>("201", "Income record created", incomeService.createRecord(request)));
    }

    @GetMapping("/records")
    @Operation(summary = "List income records with optional source, month and received filters")
    public ResponseEntity<Response<List<IncomeRecordDTO>>> listRecords(
        @RequestParam(required = false) UUID sourceId,
        @RequestParam(required = false) @Parameter(description = "Month competency; any day is normalized")
        LocalDate startMonth,
        @RequestParam(required = false) LocalDate endMonth,
        @RequestParam(required = false) Boolean received
    ) {
        return ResponseEntity.ok(new Response<>("200", "Success",
            incomeService.searchRecords(sourceId, startMonth, endMonth, received)));
    }

    @GetMapping("/records/{id}")
    @Operation(summary = "Get an income record owned by the authenticated user")
    public ResponseEntity<Response<IncomeRecordDTO>> getRecord(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Success", incomeService.getRecord(id)));
    }

    @PutMapping("/records/{id}")
    @Operation(summary = "Update an income record for its competency")
    public ResponseEntity<Response<IncomeRecordDTO>> updateRecord(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateIncomeRecordRequest request
    ) {
        return ResponseEntity.ok(new Response<>("200", "Income record updated",
            incomeService.updateRecord(id, request)));
    }

    @PatchMapping("/records/{id}/received")
    @Operation(summary = "Mark an income record as received today")
    public ResponseEntity<Response<IncomeRecordDTO>> markReceived(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Income record marked as received",
            incomeService.markReceived(id)));
    }

    @DeleteMapping("/records/{id}")
    @Operation(summary = "Delete an income record; received history is retained")
    public ResponseEntity<Response<Void>> deleteRecord(@PathVariable UUID id) {
        incomeService.deleteRecord(id);
        return ResponseEntity.ok(new Response<>("200", "Income record deleted", null));
    }

    @GetMapping("/sources/{id}/history")
    @Operation(summary = "Get the monthly history for an income source")
    public ResponseEntity<Response<List<IncomeRecordDTO>>> sourceHistory(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Success", incomeService.sourceHistory(id)));
    }

    @GetMapping("/summary")
    @Operation(summary = "Summarize income for a month; defaults to the current month")
    public ResponseEntity<Response<IncomeSummaryDTO>> summary(
        @RequestParam(required = false) LocalDate referenceMonth
    ) {
        return ResponseEntity.ok(new Response<>("200", "Success", reportService.summary(referenceMonth)));
    }

    @GetMapping("/monthly")
    @Operation(summary = "Summarize income for each month in a range")
    public ResponseEntity<Response<List<IncomeSummaryDTO>>> monthly(
        @RequestParam LocalDate startMonth,
        @RequestParam LocalDate endMonth
    ) {
        return ResponseEntity.ok(new Response<>("200", "Success",
            reportService.monthly(startMonth, endMonth)));
    }

    @GetMapping("/yearly")
    @Operation(summary = "Summarize income for a calendar year")
    public ResponseEntity<Response<IncomeSummaryDTO>> yearly(@RequestParam int year) {
        return ResponseEntity.ok(new Response<>("200", "Success", reportService.yearly(year)));
    }
}
