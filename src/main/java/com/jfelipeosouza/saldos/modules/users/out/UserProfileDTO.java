package com.jfelipeosouza.saldos.modules.users.out;

import java.time.LocalDate;

public record UserProfileDTO(
    String name,
    LocalDate birthday
) {
}
