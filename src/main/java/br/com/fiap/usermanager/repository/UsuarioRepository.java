package br.com.fiap.usermanager.repository;

import br.com.fiap.usermanager.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    boolean existsByEmail(String email);

    boolean existsByLogin(String login);
}
