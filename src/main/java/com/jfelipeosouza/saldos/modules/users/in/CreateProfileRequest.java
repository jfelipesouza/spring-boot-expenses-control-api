package com.jfelipeosouza.saldos.modules.users.in;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateProfileRequest(
    @NotBlank @Size(max = 250) String name,
    @NotBlank LocalDate birthday
) {
}
