package com.jfelipeosouza.saldos.modules.users.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jfelipeosouza.saldos.modules.users.models.UserProfileModel;

public interface UserProfileRepository extends JpaRepository<UserProfileModel, UUID> {
}
