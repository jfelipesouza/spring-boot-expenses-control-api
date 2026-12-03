package com.jfelipeosouza.saldos.modules.users.in;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jfelipeosouza.saldos.modules.users.out.Response;
import com.jfelipeosouza.saldos.modules.users.out.TokenResponse;
import com.jfelipeosouza.saldos.modules.users.services.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/token")
    @Operation(summary = "Issue a short-lived JWT access token")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Bearer access token"),
        @ApiResponse(responseCode = "400", description = "Invalid request"),
        @ApiResponse(responseCode = "401", description = "Invalid email or password")
    })
    public ResponseEntity<Response<TokenResponse>> createToken(@Valid @RequestBody LoginRequest request) {
        TokenResponse token = authService.authenticate(request.email(), request.password());
        return ResponseEntity.ok(new Response<>("200", "Authentication successful", token));
    }
}
