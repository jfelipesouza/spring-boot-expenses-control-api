package com.jfelipeosouza.saldos.modules.authentication.in;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
    @NotBlank @Email @Schema(example = "person@example.com") String email,
    @NotBlank @Schema(example = "your-password") String password
) {
}
