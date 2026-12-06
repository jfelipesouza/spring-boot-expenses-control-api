package com.jfelipeosouza.saldos.modules.expenses.in;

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
import org.springframework.web.bind.annotation.RestController;

import com.jfelipeosouza.saldos.dto.Response;
import com.jfelipeosouza.saldos.modules.expenses.in.requests.CreateRecurrenceRequest;
import com.jfelipeosouza.saldos.modules.expenses.in.requests.UpdateRecurrenceRequest;
import com.jfelipeosouza.saldos.modules.expenses.out.RecurrenceResponse;
import com.jfelipeosouza.saldos.modules.expenses.services.ExpenseRecurrenceService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/expenses/recurrences")
@Tag(name = "Recorrências de despesas")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
    @ApiResponse(responseCode = "400", description = "Configuração de recorrência inválida"),
    @ApiResponse(responseCode = "401", description = "Token Bearer ausente ou inválido"),
    @ApiResponse(responseCode = "404", description = "Recorrência não encontrada para o usuário autenticado"),
    @ApiResponse(responseCode = "409", description = "Conflito no estado da recorrência")
})
public class ExpenseRecurrenceController {

    private final ExpenseRecurrenceService recurrenceService;

    public ExpenseRecurrenceController(ExpenseRecurrenceService recurrenceService) {
        this.recurrenceService = recurrenceService;
    }

    @PostMapping
    @Operation(summary = "Cria uma despesa recorrente")
    public ResponseEntity<Response<RecurrenceResponse>> create(
        @Valid @RequestBody CreateRecurrenceRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new Response<>("201", "Recurrence created", recurrenceService.create(request)));
    }

    @GetMapping
    @Operation(summary = "Lista as recorrências do usuário autenticado")
    public ResponseEntity<Response<List<RecurrenceResponse>>> list() {
        return ResponseEntity.ok(new Response<>("200", "Success", recurrenceService.list()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtém uma recorrência do usuário autenticado")
    public ResponseEntity<Response<RecurrenceResponse>> get(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Success", recurrenceService.get(id)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza as configurações futuras da recorrência")
    public ResponseEntity<Response<RecurrenceResponse>> update(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateRecurrenceRequest request
    ) {
        return ResponseEntity.ok(new Response<>("200", "Recurrence updated", recurrenceService.update(id, request)));
    }

    @PatchMapping("/{id}/finish")
    @Operation(summary = "Finaliza a recorrência sem excluir as despesas geradas")
    public ResponseEntity<Response<RecurrenceResponse>> finish(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Recurrence finished", recurrenceService.finish(id)));
    }

    @PatchMapping("/{id}/pause")
    @Operation(summary = "Pausa uma recorrência")
    public ResponseEntity<Response<RecurrenceResponse>> pause(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Recurrence paused", recurrenceService.pause(id)));
    }

    @PatchMapping("/{id}/resume")
    @Operation(summary = "Retoma uma recorrência pausada")
    public ResponseEntity<Response<RecurrenceResponse>> resume(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Recurrence resumed", recurrenceService.resume(id)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Encerra a recorrência e preserva as despesas geradas")
    public ResponseEntity<Response<RecurrenceResponse>> delete(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Recurrence finished", recurrenceService.delete(id)));
    }
}
