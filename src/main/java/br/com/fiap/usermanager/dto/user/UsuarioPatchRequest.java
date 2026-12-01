package br.com.fiap.usermanager.dto.user;

import br.com.fiap.usermanager.dto.endereco.EnderecoPatchRequest;
import br.com.fiap.usermanager.entity.Usuario;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UsuarioPatchRequest(

        @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres.")
        String nome,

        @Email(message = "Informe um email válido.")
        String email,

        @Size(min = 3, max = 50, message = "O login deve ter entre 3 e 50 caracteres.")
        String login,

        @Valid
        EnderecoPatchRequest endereco
) implements DadosUnicosValidacaoUsuario{
        public void aplicarEm(Usuario usuario) {
                if (nome != null) usuario.setNome(nome);
                if (email != null) usuario.setEmail(email);
                if (login != null) usuario.setLogin(login);
                if (endereco != null) endereco.aplicarEm(usuario.getEndereco());
        }
}