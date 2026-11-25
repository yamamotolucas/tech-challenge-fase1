package br.com.fiap.usermanager.service;

import br.com.fiap.usermanager.dto.user.UsuarioCreateRequest;
import br.com.fiap.usermanager.dto.user.UsuarioResponse;
import br.com.fiap.usermanager.entity.TipoUsuario;
import br.com.fiap.usermanager.entity.Usuario;
import br.com.fiap.usermanager.exception.UsuarioNaoEncontradoException;
import br.com.fiap.usermanager.repository.UsuarioRepository;
import br.com.fiap.usermanager.validadores.UsuarioValidador;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final List<UsuarioValidador> validadores;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, List<UsuarioValidador> validadores, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.validadores = validadores;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioResponse create(UsuarioCreateRequest request) {
        validadores.forEach(validador -> validador.validar(request));
        Usuario usuario = request.toEntity();
        usuario.setSenha(passwordEncoder.encode(request.senha()));
        usuario.setTipoUsuario(TipoUsuario.CLIENTE);

        return UsuarioResponse.toDto(usuarioRepository.save(usuario));
    }

    public Page<UsuarioResponse> buscarPorNome(String nome, Pageable pageable) {
        Page<Usuario> usuarios = usuarioRepository
                .findByNomeContainingIgnoreCase(nome, pageable);

        if (usuarios.getTotalElements() == 0) {
            throw new UsuarioNaoEncontradoException("Nenhum usuário encontrado com o nome informado.");
        }

        return usuarios.map(UsuarioResponse::toDto);
    }
}
