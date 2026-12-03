package com.jfelipeosouza.saldos.modules.users.out;

import java.util.UUID;

public record UsersDTO(
  UUID userId,
  String email,
  String password

) {
  
}
