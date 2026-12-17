package web.taskflow.models.usuario;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.jdbc.core.JdbcTemplate;

@ControllerAdvice
public class UsuarioModelAdvice {
    
    private final JdbcTemplate jdbcTemplate;

    public UsuarioModelAdvice(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @ModelAttribute
    public void adicionarNomeUsuario(Model model, Authentication authentication) {

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof AnonymousAuthenticationToken) {
            return;
        }

        String login = authentication.getName();

        String sql = """
            SELECT
                COALESCE(f.nome, e.razao_social, u.login)
            FROM usuario u
            LEFT JOIN funcionario f ON f.codigo_usuario = u.codigo
            LEFT JOIN empresa e ON e.codigo_usuario = u.codigo
            WHERE u.login = ?
            """;

        String nome = jdbcTemplate.queryForObject(
                sql,
                String.class,
                login
        );

        model.addAttribute("nomeUsuario", nome);

    }
}
