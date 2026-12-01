package br.com.fiap.usermanager.validadores;

import br.com.fiap.usermanager.dto.user.DadosUnicosValidacaoUsuario;
import br.com.fiap.usermanager.entity.Usuario;

public interface UsuarioValidador {

    void validar(DadosUnicosValidacaoUsuario dados, Usuario atual);

    default void validar(DadosUnicosValidacaoUsuario dados) {
        validar(dados, null);
    }
}
