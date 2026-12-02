package br.com.fiap.usermanager.controller;

import br.com.fiap.usermanager.dto.login.LoginRequest;
import br.com.fiap.usermanager.dto.login.LoginResponse;
import br.com.fiap.usermanager.openapi.docs.AuthControllerDocs;
import br.com.fiap.usermanager.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController implements AuthControllerDocs {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }


    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok().body(authService.login(request));
    }
}
