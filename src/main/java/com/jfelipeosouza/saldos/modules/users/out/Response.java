package com.jfelipeosouza.saldos.modules.users.out;

public record Response<T>(
  String code,
  String message,
  T data
) {
  
}
