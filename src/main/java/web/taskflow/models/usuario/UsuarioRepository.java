package web.taskflow.models.usuario;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UsuarioRepository extends
        JpaRepository<Usuario, Long>,
        JpaSpecificationExecutor<Usuario> {

    boolean existsByLoginIgnoreCase(String login);

    boolean existsByNomeUsuarioIgnoreCase(String nomeUsuario);

    Optional<Usuario> findByNomeUsuario(String nomeUsuario);

    Optional<Usuario> findByNomeUsuarioIgnoreCase(String nomeUsuario);

    Optional<Usuario> findByLogin(String login);
}