package br.com.fiap.usermanager.service;

import br.com.fiap.usermanager.dto.user.UsuarioCreateRequest;
import br.com.fiap.usermanager.dto.user.UsuarioResponse;
import br.com.fiap.usermanager.entity.Usuario;
import br.com.fiap.usermanager.repository.UsuarioRepository;
import br.com.fiap.usermanager.validadores.UsuarioValidador;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final List<UsuarioValidador> validadores;

    public UsuarioService(UsuarioRepository usuarioRepository, List<UsuarioValidador> validadores) {
        this.usuarioRepository = usuarioRepository;
        this.validadores = validadores;
    }

    @Transactional
    public UsuarioResponse create(UsuarioCreateRequest request) {
        validadores.forEach(validador -> validador.validar(request));
        Usuario usuario = request.toEntity();
        return UsuarioResponse.toDto(usuarioRepository.save(usuario));
    }
}
