package br.com.fiap.usermanager.dto.user;

import br.com.fiap.usermanager.entity.Endereco;
import br.com.fiap.usermanager.entity.TipoUsuario;
import br.com.fiap.usermanager.entity.Usuario;

public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        String login,
        TipoUsuario tipoUsuario,
        Endereco endereco
) {

    public static UsuarioResponse toDto(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getLogin(),
                usuario.getTipoUsuario(),
                usuario.getEndereco()
        );
    }
}
