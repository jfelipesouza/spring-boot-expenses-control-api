package com.jfelipeosouza.saldos.modules.incomes.out;

import java.util.UUID;

import com.jfelipeosouza.saldos.modules.incomes.enums.IncomeType;

public record IncomeSourceDTO(
    UUID id,
    String name,
    IncomeType type,
    boolean variable,
    boolean active)
  {
}
