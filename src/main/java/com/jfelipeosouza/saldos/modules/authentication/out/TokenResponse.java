package com.jfelipeosouza.saldos.modules.authentication.out;

public record TokenResponse(
    String accessToken,
    String tokenType,
    long expiresIn
) {
}
