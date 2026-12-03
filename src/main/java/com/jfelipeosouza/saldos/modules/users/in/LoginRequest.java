package com.jfelipeosouza.saldos.modules.users.in;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;

public record LoginRequest(
    @NotBlank @Email @Schema(example = "person@example.com") String email,
    @NotBlank @Schema(example = "your-password") String password
) {
}
