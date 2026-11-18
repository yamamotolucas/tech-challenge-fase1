package br.com.fiap.usermanager.validadores;

import br.com.fiap.usermanager.dto.user.UsuarioCreateRequest;
import br.com.fiap.usermanager.exception.EmailDuplicadoException;
import br.com.fiap.usermanager.repository.UsuarioRepository;
import org.springframework.stereotype.Component;

@Component
public class EmailDuplicadoValidador implements UsuarioValidador {

    private final UsuarioRepository usuarioRepository;

    public EmailDuplicadoValidador(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public void validar(UsuarioCreateRequest request) {
        if(usuarioRepository.existsByEmail(request.email())){
            throw new EmailDuplicadoException("Este email já existe!");
        }
    }
}
