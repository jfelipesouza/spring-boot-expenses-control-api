package com.jfelipeosouza.saldos.modules.users.out;

public record TokenResponse(
    String accessToken,
    String tokenType,
    long expiresIn
) {
}
