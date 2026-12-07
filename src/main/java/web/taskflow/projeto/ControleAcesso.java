package web.taskflow.projeto;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import web.taskflow.common.enums.Status;
import web.taskflow.empresa.Empresa;
import web.taskflow.empresa.Empresa_;
import web.taskflow.funcionario.Funcionario;
import web.taskflow.funcionario.Funcionario_;
import web.taskflow.models.usuario.Usuario_;

/**
 * Regras de acesso de projetos, tarefas e comentários.
 *
 * Tudo gira em torno da empresa dona do projeto
 * (projeto -> departamento -> empresa):
 * - ROLE_ADMIN acessa tudo;
 * - ROLE_EMPRESA acessa somente o que pertence à própria empresa;
 * - ROLE_FUNCIONARIO acessa somente o que pertence à empresa em que trabalha.
 *
 * Quando o registro existe, mas é de outra empresa, as consultas simplesmente
 * não o encontram (404), para não revelar a existência dele.
 *
 * TODO(Esta classe é usada por projeto, tarefa e comentário; o lugar ideal dela
 *  seria web.taskflow.core.security. Mover quando for possível mexer fora dessas entidades.)
 */
public final class ControleAcesso {

    public static final String ADMIN = "ROLE_ADMIN";
    public static final String EMPRESA = "ROLE_EMPRESA";
    public static final String FUNCIONARIO = "ROLE_FUNCIONARIO";

    private ControleAcesso() {
    }

    public static boolean possuiPapel(Authentication autenticacao, String... papeis) {
        if (autenticacao == null) {
            return false;
        }
        return autenticacao.getAuthorities()
                .stream()
                .anyMatch(autoridade -> {
                    for (String papel : papeis) {
                        if (papel.equals(autoridade.getAuthority())) {
                            return true;
                        }
                    }
                    return false;
                });
    }

    public static boolean isAdmin(Authentication autenticacao) {
        return possuiPapel(autenticacao, ADMIN);
    }

    /** Administradores e empresas gerenciam projetos e removem tarefas/comentários. */
    public static boolean isGestor(Authentication autenticacao) {
        return possuiPapel(autenticacao, ADMIN, EMPRESA);
    }

    /** Lança 403 (página error/403) quando o usuário não tem nenhum dos papéis informados. */
    public static void exigirPapel(Authentication autenticacao, String... papeis) {
        if (!possuiPapel(autenticacao, papeis)) {
            throw new AccessDeniedException("Usuário sem permissão para esta operação.");
        }
    }

    /**
     * Predicado que restringe a consulta à empresa do usuário logado.
     * Para o ADMIN não restringe nada.
     *
     * @param empresa caminho até a empresa dona do registro
     *                (ex.: projeto.departamento.empresa)
     */
    public static Predicate empresaAcessivel(Path<Empresa> empresa,
                                             CriteriaQuery<?> query,
                                             CriteriaBuilder criteriaBuilder,
                                             Authentication autenticacao) {
        if (isAdmin(autenticacao)) {
            return criteriaBuilder.conjunction();
        }
        if (autenticacao == null) {
            return criteriaBuilder.disjunction();
        }

        String login = autenticacao.getName();
        Path<Long> codigoEmpresa = empresa.get(Empresa_.codigo);

        // ROLE_EMPRESA: o usuário logado é o usuário da empresa
        Subquery<Long> empresasDoUsuario = query.subquery(Long.class);
        Root<Empresa> empresaRoot = empresasDoUsuario.from(Empresa.class);
        empresasDoUsuario
                .select(empresaRoot.get(Empresa_.codigo))
                .where(
                    criteriaBuilder.equal(
                        empresaRoot.get(Empresa_.usuario).get(Usuario_.login),
                        login
                    ),
                    criteriaBuilder.equal(
                        empresaRoot.get(Empresa_.status),
                        Status.ATIVO
                    )
                );

        // ROLE_FUNCIONARIO: o usuário logado é um funcionário ativo da empresa
        Subquery<Long> empresasDoFuncionario = query.subquery(Long.class);
        Root<Funcionario> funcionarioRoot = empresasDoFuncionario.from(Funcionario.class);
        empresasDoFuncionario
                .select(funcionarioRoot.get(Funcionario_.empresa).get(Empresa_.codigo))
                .where(
                    criteriaBuilder.equal(
                        funcionarioRoot.get(Funcionario_.usuario).get(Usuario_.login),
                        login
                    ),
                    criteriaBuilder.equal(
                        funcionarioRoot.get(Funcionario_.status),
                        Status.ATIVO
                    )
                );

        return criteriaBuilder.or(
            codigoEmpresa.in(empresasDoUsuario),
            codigoEmpresa.in(empresasDoFuncionario)
        );
    }

    /**
     * Verificação em memória (entidade já carregada) de que a empresa pertence
     * ao usuário com papel ROLE_EMPRESA. Usada ao associar um departamento a um projeto.
     */
    public static boolean isEmpresaDoUsuario(Empresa empresa, Authentication autenticacao) {
        if (isAdmin(autenticacao)) {
            return true;
        }
        return autenticacao != null
                && empresa != null
                && empresa.getUsuario() != null
                && autenticacao.getName().equals(empresa.getUsuario().getLogin());
    }
}
