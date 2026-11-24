package br.com.fiap.usermanager.dto.login;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "O login precisa ser informado.")
        String login,

        @NotBlank(message = "A senha precisa ser informada.")
        String senha
) {
}
