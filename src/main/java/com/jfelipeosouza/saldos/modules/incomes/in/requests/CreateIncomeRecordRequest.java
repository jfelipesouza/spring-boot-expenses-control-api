package com.jfelipeosouza.saldos.modules.incomes.in.requests;

import java.time.LocalDate;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateIncomeRecordRequest(
    @NotNull UUID sourceId,
    @NotNull @Schema(description = "Qualquer data do mês de competência; será ajustada para o primeiro dia",
        example = "2026-12-01") LocalDate referenceMonth,
    @NotBlank @Size(max = 30) @Schema(description = "Valor decimal não negativo, com ponto como separador e sem símbolo de moeda",
        example = "3614.00") String value,
    boolean received,
    LocalDate receivedAt
) {
}
