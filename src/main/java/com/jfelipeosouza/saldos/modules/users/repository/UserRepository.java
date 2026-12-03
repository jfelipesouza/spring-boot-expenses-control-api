package com.jfelipeosouza.saldos.modules.users.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jfelipeosouza.saldos.modules.users.models.UserModel;


public interface UserRepository extends JpaRepository<UserModel, UUID> {
  
  public Optional<UserModel> findByEmail(String email);

  public boolean existsByEmail(String email);

}