package br.com.fiap.usermanager.validadores;

import br.com.fiap.usermanager.dto.user.UsuarioCreateRequest;
import br.com.fiap.usermanager.exception.LoginDuplicadoException;
import br.com.fiap.usermanager.repository.UsuarioRepository;
import org.springframework.stereotype.Component;

@Component
public class LoginDuplicadoValidador implements UsuarioValidador {

    private final UsuarioRepository usuarioRepository;

    public LoginDuplicadoValidador(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public void validar(UsuarioCreateRequest request) {
        if(usuarioRepository.existsByLogin(request.login())){
            throw new LoginDuplicadoException("Este login já existe!");
        }
    }
}
