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
@Tag(name = "Receitas")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
    @ApiResponse(responseCode = "400", description = "Requisição ou período do relatório inválido"),
    @ApiResponse(responseCode = "401", description = "Token Bearer ausente ou inválido"),
    @ApiResponse(responseCode = "404", description = "Recurso de receita não encontrado para o usuário autenticado"),
    @ApiResponse(responseCode = "409", description = "Conflito de regra de negócio ou de dados")
})
public class IncomesController {

    private final IncomeService incomeService;
    private final IncomeReportService reportService;

    public IncomesController(IncomeService incomeService, IncomeReportService reportService) {
        this.incomeService = incomeService;
        this.reportService = reportService;
    }

    @PostMapping("/sources")
    @Operation(summary = "Cria uma fonte de receita")
    public ResponseEntity<Response<IncomeSourceDTO>> createSource(
        @Valid @RequestBody CreateIncomeSourceRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new Response<>("201", "Income source created", incomeService.createSource(request)));
    }

    @GetMapping("/sources")
    @Operation(summary = "Lista as fontes de receita do usuário autenticado")
    public ResponseEntity<Response<List<IncomeSourceDTO>>> listSources() {
        return ResponseEntity.ok(new Response<>("200", "Success", incomeService.listSources()));
    }

    @GetMapping("/sources/{id}")
    @Operation(summary = "Obtém uma fonte de receita do usuário autenticado")
    public ResponseEntity<Response<IncomeSourceDTO>> getSource(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Success", incomeService.getSource(id)));
    }

    @PutMapping("/sources/{id}")
    @Operation(summary = "Atualiza uma fonte de receita")
    public ResponseEntity<Response<IncomeSourceDTO>> updateSource(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateIncomeSourceRequest request
    ) {
        return ResponseEntity.ok(new Response<>("200", "Income source updated",
            incomeService.updateSource(id, request)));
    }

    @PatchMapping("/sources/{id}/activate")
    @Operation(summary = "Ativa uma fonte de receita")
    public ResponseEntity<Response<IncomeSourceDTO>> activateSource(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Income source activated",
            incomeService.setSourceActive(id, true)));
    }

    @PatchMapping("/sources/{id}/deactivate")
    @Operation(summary = "Desativa uma fonte de receita sem remover seu histórico")
    public ResponseEntity<Response<IncomeSourceDTO>> deactivateSource(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Income source deactivated",
            incomeService.setSourceActive(id, false)));
    }

    @DeleteMapping("/sources/{id}")
    @Operation(summary = "Exclui uma fonte de receita ou a desativa quando há registros históricos")
    public ResponseEntity<Response<IncomeSourceDTO>> deleteSource(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Income source deleted or deactivated",
            incomeService.deleteSource(id)));
    }

    @PostMapping("/records")
    @Operation(
        summary = "Cria um registro de receita",
        description = "A data de referência é ajustada para o primeiro dia do mês. "
            + "Os valores devem usar ponto como separador decimal e não devem incluir símbolo de moeda."
    )
    public ResponseEntity<Response<IncomeRecordDTO>> createRecord(
        @Valid @RequestBody CreateIncomeRecordRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new Response<>("201", "Income record created", incomeService.createRecord(request)));
    }

    @GetMapping("/records")
    @Operation(summary = "Lista registros de receita com filtros opcionais de fonte, mês e recebimento")
    public ResponseEntity<Response<List<IncomeRecordDTO>>> listRecords(
        @RequestParam(required = false) UUID sourceId,
        @RequestParam(required = false) @Parameter(description = "Mês de competência; qualquer dia informado será ajustado")
        LocalDate startMonth,
        @RequestParam(required = false) LocalDate endMonth,
        @RequestParam(required = false) Boolean received
    ) {
        return ResponseEntity.ok(new Response<>("200", "Success",
            incomeService.searchRecords(sourceId, startMonth, endMonth, received)));
    }

    @GetMapping("/records/{id}")
    @Operation(summary = "Obtém um registro de receita do usuário autenticado")
    public ResponseEntity<Response<IncomeRecordDTO>> getRecord(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Success", incomeService.getRecord(id)));
    }

    @PutMapping("/records/{id}")
    @Operation(summary = "Atualiza um registro de receita para sua competência")
    public ResponseEntity<Response<IncomeRecordDTO>> updateRecord(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateIncomeRecordRequest request
    ) {
        return ResponseEntity.ok(new Response<>("200", "Income record updated",
            incomeService.updateRecord(id, request)));
    }

    @PatchMapping("/records/{id}/received")
    @Operation(summary = "Marca um registro de receita como recebido na data de hoje")
    public ResponseEntity<Response<IncomeRecordDTO>> markReceived(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Income record marked as received",
            incomeService.markReceived(id)));
    }

    @DeleteMapping("/records/{id}")
    @Operation(summary = "Exclui um registro de receita; o histórico de recebimentos é preservado")
    public ResponseEntity<Response<Void>> deleteRecord(@PathVariable UUID id) {
        incomeService.deleteRecord(id);
        return ResponseEntity.ok(new Response<>("200", "Income record deleted", null));
    }

    @GetMapping("/sources/{id}/history")
    @Operation(summary = "Obtém o histórico mensal de uma fonte de receita")
    public ResponseEntity<Response<List<IncomeRecordDTO>>> sourceHistory(@PathVariable UUID id) {
        return ResponseEntity.ok(new Response<>("200", "Success", incomeService.sourceHistory(id)));
    }

    @GetMapping("/summary")
    @Operation(summary = "Resume as receitas de um mês; por padrão, considera o mês atual")
    public ResponseEntity<Response<IncomeSummaryDTO>> summary(
        @RequestParam(required = false) LocalDate referenceMonth
    ) {
        return ResponseEntity.ok(new Response<>("200", "Success", reportService.summary(referenceMonth)));
    }

    @GetMapping("/monthly")
    @Operation(summary = "Resume as receitas de cada mês em um período")
    public ResponseEntity<Response<List<IncomeSummaryDTO>>> monthly(
        @RequestParam LocalDate startMonth,
        @RequestParam LocalDate endMonth
    ) {
        return ResponseEntity.ok(new Response<>("200", "Success",
            reportService.monthly(startMonth, endMonth)));
    }

    @GetMapping("/yearly")
    @Operation(summary = "Resume as receitas de um ano civil")
    public ResponseEntity<Response<IncomeSummaryDTO>> yearly(@RequestParam int year) {
        return ResponseEntity.ok(new Response<>("200", "Success", reportService.yearly(year)));
    }
}
