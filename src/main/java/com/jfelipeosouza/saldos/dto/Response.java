package com.jfelipeosouza.saldos.dto;

public record Response<T>(
  String code,
  String message,
  T data
) {
  
}
