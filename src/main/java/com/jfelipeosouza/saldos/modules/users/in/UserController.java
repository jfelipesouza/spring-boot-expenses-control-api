
package com.jfelipeosouza.saldos.modules.users.in;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jfelipeosouza.saldos.dto.Response;
import com.jfelipeosouza.saldos.modules.users.in.requests.CreateUserRequest;
import com.jfelipeosouza.saldos.modules.users.out.UsersDTO;
import com.jfelipeosouza.saldos.modules.users.services.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/users")
@Tag(name = "Usuários")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @Operation(summary = "Registra um usuário na plataforma")
    public ResponseEntity<Response<String>> createUser(
        @Valid @RequestBody CreateUserRequest request
    ) {
        userService.createUser(
            request.email(),
            request.password()
        );
        Response<String> response = new Response<>("201", "User created successfully", null);
        return ResponseEntity.status(201).body(response);
    }

    @GetMapping("/me")
    @Operation(summary = "Busca as informações do usuário autenticado")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Response<UsersDTO>> getCurrentUser() {
        UsersDTO user = userService.getCurrentUser();
        Response<UsersDTO> response = new Response<>("200", "Success", user);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/me")
    @Operation(summary = "Deleta a conta do usuário autenticado e anonimiza seu histórico de despesas")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Response<Void>> deleteCurrentUser() {
        userService.deleteCurrentUser();
        return ResponseEntity.ok(new Response<>("200", "Account deleted", null));
    }
}
