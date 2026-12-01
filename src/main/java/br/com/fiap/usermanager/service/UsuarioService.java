package br.com.fiap.usermanager.service;

import br.com.fiap.usermanager.dto.user.AtualizarSenhaRequest;
import br.com.fiap.usermanager.dto.user.UsuarioCreateRequest;
import br.com.fiap.usermanager.dto.user.UsuarioPatchRequest;
import br.com.fiap.usermanager.dto.user.UsuarioResponse;
import br.com.fiap.usermanager.entity.TipoUsuario;
import br.com.fiap.usermanager.entity.Usuario;
import br.com.fiap.usermanager.exception.SenhaAtualIncorretaException;
import br.com.fiap.usermanager.exception.SenhaIgualAtualException;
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

    @Transactional
    public void atualizarSenha(Usuario usuario, AtualizarSenhaRequest request) {
        Usuario usuarioSalvo = usuarioRepository.findById(usuario.getId())
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário não encontrado."));

        if (!passwordEncoder.matches(request.senhaAtual(), usuarioSalvo.getSenha()))
            throw new SenhaAtualIncorretaException("A senha atual informada está incorreta.");


        if (passwordEncoder.matches(request.novaSenha(), usuarioSalvo.getSenha()))
            throw new SenhaIgualAtualException("A nova senha deve ser diferente da atual.");


        usuarioSalvo.setSenha(passwordEncoder.encode(request.novaSenha()));
    }

    @Transactional
    public UsuarioResponse atualizar(Usuario usuario, UsuarioPatchRequest request) {
        Usuario usuarioSalvo = usuarioRepository.findById(usuario.getId())
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário não encontrado."));

        validadores.forEach(v -> v.validar(request, usuario));
        request.aplicarEm(usuarioSalvo);

        return UsuarioResponse.toDto(usuarioSalvo);
    }

    @Transactional
    public void excluir(Usuario logado) {
        Usuario usuario = usuarioRepository.findById(logado.getId())
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário não encontrado."));

        usuarioRepository.delete(usuario);
    }
}
