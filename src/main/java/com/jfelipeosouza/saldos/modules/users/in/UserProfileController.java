package com.jfelipeosouza.saldos.modules.users.in;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jfelipeosouza.saldos.dto.Response;
import com.jfelipeosouza.saldos.modules.users.in.requests.CreateProfileRequest;
import com.jfelipeosouza.saldos.modules.users.in.requests.UpdateProfileRequest;
import com.jfelipeosouza.saldos.modules.users.out.UserProfileDTO;
import com.jfelipeosouza.saldos.modules.users.services.UserProfileService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/users/me/profile")
@Tag(name = "Perfil do usuário")
@SecurityRequirement(name = "bearerAuth")
public class UserProfileController {

    private final UserProfileService userProfileService;

    public UserProfileController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    @PostMapping
    @Operation(summary = "Cria um novo perfil para o usuário autenticado")
    public ResponseEntity<Response<UserProfileDTO>> createProfile(
        @Valid @RequestBody CreateProfileRequest request
    ) {
        UserProfileDTO profile = userProfileService.createCurrentProfile(request);
        return ResponseEntity.status(201)
            .body(new Response<>("201", "Profile created successfully", profile));
    }

    @GetMapping
    @Operation(summary = "Obtém as informações do perfil do usuário autenticado")
    public ResponseEntity<Response<UserProfileDTO>> getProfile() {
        UserProfileDTO profile = userProfileService.getCurrentProfile();
        return ResponseEntity.ok(new Response<>("200", "Success", profile));
    }

    @PatchMapping
    @Operation(summary = "Atualiza parcialmente o perfil do usuário autenticado")
    public ResponseEntity<Response<UserProfileDTO>> updateProfile(
        @Valid @RequestBody UpdateProfileRequest request
    ) {
        UserProfileDTO profile = userProfileService.updateCurrentProfile(request);
        return ResponseEntity.ok(new Response<>("200", "Profile updated successfully", profile));
    }

    @DeleteMapping
    @Operation(summary = "Deleta o perfil do usuário autenticado")
    public ResponseEntity<Response<Void>> deleteProfile() {
        userProfileService.deleteCurrentProfile();
        return ResponseEntity.ok(new Response<>("200", "Profile deleted successfully", null));
    }
}
