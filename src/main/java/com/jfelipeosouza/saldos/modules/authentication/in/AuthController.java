package com.jfelipeosouza.saldos.modules.authentication.in;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jfelipeosouza.saldos.dto.Response;
import com.jfelipeosouza.saldos.modules.authentication.out.TokenResponse;
import com.jfelipeosouza.saldos.modules.authentication.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticação")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/token")
    @Operation(summary = "Cria um token de acesso para o usuário autenticado", description = "Autentica o usuário com e-mail e senha e retorna um token JWT válido por 1 hora.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Token de acesso Bearer"),
        @ApiResponse(responseCode = "400", description = "Requisição inválida"),
        @ApiResponse(responseCode = "401", description = "E-mail ou senha inválidos")
    })
    public ResponseEntity<Response<TokenResponse>> createToken(@Valid @RequestBody LoginRequest request) {
        TokenResponse token = authService.authenticate(request.email(), request.password());
        return ResponseEntity.ok(new Response<>("200", "Autenticação bem-sucedida", token));
    }
}
