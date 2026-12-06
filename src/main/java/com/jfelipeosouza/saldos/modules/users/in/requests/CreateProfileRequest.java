package com.jfelipeosouza.saldos.modules.users.in.requests;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateProfileRequest(
    @NotBlank @Size(max = 250) String name,
    @Size(max = 250) String occupation,
    @Size(max = 50) String gender,
    @Pattern(regexp = "^[A-Z]{3}$") String currency,
    LocalDate birthday
) {
}
