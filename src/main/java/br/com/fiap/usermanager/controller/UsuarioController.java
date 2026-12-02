package br.com.fiap.usermanager.controller;

import br.com.fiap.usermanager.dto.user.AtualizarSenhaRequest;
import br.com.fiap.usermanager.dto.user.UsuarioCreateRequest;
import br.com.fiap.usermanager.dto.user.UsuarioPatchRequest;
import br.com.fiap.usermanager.dto.user.UsuarioResponse;
import br.com.fiap.usermanager.entity.Usuario;
import br.com.fiap.usermanager.openapi.docs.UsuarioControllerDocs;
import br.com.fiap.usermanager.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/usuario")
public class UsuarioController implements UsuarioControllerDocs {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> create(
            @RequestBody @Valid UsuarioCreateRequest request
    ) {
        UsuarioResponse response = usuarioService.create(request);
        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(uri).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<UsuarioResponse>> buscarPorNome(
            @RequestParam String nome,
            @PageableDefault(size = 10, sort = "nome", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return ResponseEntity.ok(usuarioService.buscarPorNome(nome, pageable));
    }

    @PatchMapping("/senha")
    public ResponseEntity<Void> atualizarSenha(
            @AuthenticationPrincipal Usuario usuario,
            @RequestBody @Valid AtualizarSenhaRequest request
    ) {
        usuarioService.atualizarSenha(usuario, request);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping
    public ResponseEntity<UsuarioResponse> atualizar(
            @AuthenticationPrincipal Usuario usuario,
            @RequestBody @Valid UsuarioPatchRequest request
    ) {
        return ResponseEntity.ok(usuarioService.atualizar(usuario, request));
    }

    @DeleteMapping
    public ResponseEntity<Void> excluir(@AuthenticationPrincipal Usuario usuario) {
        usuarioService.excluir(usuario);
        return ResponseEntity.noContent().build();
    }
}
