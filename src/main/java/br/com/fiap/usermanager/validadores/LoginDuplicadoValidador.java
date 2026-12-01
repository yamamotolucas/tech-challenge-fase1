package br.com.fiap.usermanager.validadores;

import br.com.fiap.usermanager.dto.user.DadosUnicosValidacaoUsuario;
import br.com.fiap.usermanager.entity.Usuario;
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
    public void validar(DadosUnicosValidacaoUsuario request, Usuario usuario) {
        String novoLogin = request.login();

        if (novoLogin == null) return;

        if (usuario != null && novoLogin.equals(usuario.getLogin())) return;

        if (usuarioRepository.existsByLogin(novoLogin)) {
            throw new LoginDuplicadoException("Este login já existe!");
        }
    }
}
