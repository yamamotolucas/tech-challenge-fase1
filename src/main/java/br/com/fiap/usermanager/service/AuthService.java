package br.com.fiap.usermanager.service;

import br.com.fiap.usermanager.dto.login.LoginRequest;
import br.com.fiap.usermanager.dto.login.LoginResponse;
import br.com.fiap.usermanager.entity.Usuario;
import br.com.fiap.usermanager.security.service.TokenService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public AuthService(AuthenticationManager authenticationManager, TokenService tokenService) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    public LoginResponse login(LoginRequest request) {

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.login(), request.senha())
            );

            Usuario usuario = (Usuario) authentication.getPrincipal();
            String token = usuario != null ? tokenService.gerarToken(usuario) : null;
            return new LoginResponse(token);

    }
}
