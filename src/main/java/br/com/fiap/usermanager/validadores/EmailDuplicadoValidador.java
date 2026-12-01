package br.com.fiap.usermanager.validadores;

import br.com.fiap.usermanager.dto.user.DadosUnicosValidacaoUsuario;
import br.com.fiap.usermanager.entity.Usuario;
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
    public void validar(DadosUnicosValidacaoUsuario request, Usuario usuario) {
        String novoEmail = request.email();

        if (novoEmail == null) return;

        if (usuario != null && novoEmail.equalsIgnoreCase(usuario.getEmail())) return;

        if(usuarioRepository.existsByEmail(request.email())){
            throw new EmailDuplicadoException("Este email já existe!");
        }
    }
}
