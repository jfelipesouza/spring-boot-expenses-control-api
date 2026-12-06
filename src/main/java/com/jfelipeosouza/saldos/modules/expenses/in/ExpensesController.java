package com.jfelipeosouza.saldos.modules.expenses.in;

import java.math.BigDecimal;
import java.time.LocalDate;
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
import com.jfelipeosouza.saldos.modules.expenses.enums.ExpenseStatus;
import com.jfelipeosouza.saldos.modules.expenses.enums.ExpenseType;
import com.jfelipeosouza.saldos.modules.expenses.in.requests.CreateExpenseRequest;
import com.jfelipeosouza.saldos.modules.expenses.in.requests.PayExpenseRequest;
import com.jfelipeosouza.saldos.modules.expenses.in.requests.UpdateExpenseRequest;
import com.jfelipeosouza.saldos.modules.expenses.out.ExpenseResponse;
import com.jfelipeosouza.saldos.modules.expenses.out.PagedResponse;
import com.jfelipeosouza.saldos.modules.expenses.services.ExpensesService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/expenses")
@Tag(name = "Despesas")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
    @ApiResponse(responseCode = "400", description = "Requisição ou filtros inválidos"),
    @ApiResponse(responseCode = "401", description = "Token Bearer ausente ou inválido"),
    @ApiResponse(responseCode = "404", description = "Despesa não encontrada para o usuário autenticado"),
    @ApiResponse(responseCode = "409", description = "Conflito de regra de negócio ou de dados")
})
public class ExpensesController {

    private final ExpensesService expensesService;

    public ExpensesController(ExpensesService expensesService) {
        this.expensesService = expensesService;
    }

    @PostMapping
    @Operation(summary = "Cria uma nova despesa para o usuário autenticado")
    public ResponseEntity<Response<ExpenseResponse>> createExpense(
        @Valid @RequestBody CreateExpenseRequest request
    ) {
        ExpenseResponse expense = expensesService.createExpense(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new Response<>("201", "Expense created", expense));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtém os detalhes de uma despesa do usuário autenticado")
    public ResponseEntity<Response<ExpenseResponse>> getExpense(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Success", expensesService.getExpense(id)));
    }

    @GetMapping
    @Operation(summary = "Lista despesas com filtros e paginação")
    public ResponseEntity<Response<PagedResponse<ExpenseResponse>>> searchExpenses(
        @RequestParam(required = false) ExpenseStatus status,
        @RequestParam(required = false) LocalDate startDate,
        @RequestParam(required = false) LocalDate endDate,
        @RequestParam(required = false) BigDecimal minValue,
        @RequestParam(required = false) BigDecimal maxValue,
        @RequestParam(required = false) String name,
        @RequestParam(required = false) String description,
        @RequestParam(required = false) UUID recurrenceId,
        @RequestParam(required = false) ExpenseType type,
        @RequestParam(required = false) Boolean paid,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "dueDate") String sortBy,
        @RequestParam(defaultValue = "ASC") String direction
    ) {
        PagedResponse<ExpenseResponse> expenses = expensesService.searchExpenses(
            status, startDate, endDate, minValue, maxValue, name, description,
            recurrenceId, type, paid, page, size, sortBy, direction
        );
        return ResponseEntity.ok(new Response<>("200", "Success", expenses));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma despesa do usuário autenticado")
    public ResponseEntity<Response<ExpenseResponse>> updateExpense(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateExpenseRequest request
    ) {
        return ResponseEntity.ok(new Response<>("200", "Expense updated", expensesService.updateExpense(id, request)));
    }

    @PatchMapping("/{id}/pay")
    @Operation(summary = "Registra o pagamento de uma despesa do usuário autenticado")
    public ResponseEntity<Response<ExpenseResponse>> payExpense(
        @PathVariable UUID id,
        @Valid @RequestBody PayExpenseRequest request
    ) {
        return ResponseEntity.ok(new Response<>("200", "Expense paid", expensesService.payExpense(id, request.payDate())));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancela uma despesa do usuário autenticado")
    public ResponseEntity<Response<ExpenseResponse>> cancelExpense(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Expense cancelled", expensesService.cancelExpense(id)));
    }

    @PatchMapping("/{id}/reactivate")
    @Operation(summary = "Reativa uma despesa cancelada")
    public ResponseEntity<Response<ExpenseResponse>> reactivateExpense(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Expense reactivated", expensesService.reactivateExpense(id)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancela uma despesa e preserva seu histórico")
    public ResponseEntity<Response<ExpenseResponse>> deleteExpense(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Expense cancelled", expensesService.cancelExpense(id)));
    }
}
