package br.com.fiap.usermanager.validadores;

import br.com.fiap.usermanager.dto.user.UsuarioCreateRequest;

public interface UsuarioValidador {
    public void validar(UsuarioCreateRequest request);
}
