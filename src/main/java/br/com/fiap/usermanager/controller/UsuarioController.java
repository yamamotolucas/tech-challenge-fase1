package br.com.fiap.usermanager.controller;

import br.com.fiap.usermanager.dto.user.UsuarioCreateRequest;
import br.com.fiap.usermanager.dto.user.UsuarioResponse;
import br.com.fiap.usermanager.entity.Usuario;
import br.com.fiap.usermanager.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/usuario")
public class UsuarioController {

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
        return ResponseEntity.created(uri).build();
    }
}
