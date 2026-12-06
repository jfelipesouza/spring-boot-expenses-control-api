package com.jfelipeosouza.saldos.modules.users.in.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
    @NotBlank
    @Email
    @Schema(example = "person@example.com")
    String email,

    @NotBlank
    @Size(min = 8, max = 72)
    @Schema(example = "your-password")
    String password
)  {
  
}
