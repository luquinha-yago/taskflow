package web.taskflow.models.usuario;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

import web.taskflow.empresa.Empresa;
import web.taskflow.funcionario.Funcionario;
import web.taskflow.models.usuario.dto.UsuarioSearchRequest;

public class UsuarioSpecifications {

    private UsuarioSpecifications() {
    }

    public static Specification<Usuario> comFiltros(
            UsuarioSearchRequest filtro) {

        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicados = new ArrayList<>();

            if (filtro != null) {

                // Nome completo
                if (filtro.nomeUsuario() != null
                        && !filtro.nomeUsuario().isBlank()) {

                    String nome = "%"
                            + filtro.nomeUsuario().trim().toLowerCase(Locale.ROOT)
                            + "%";

                    predicados.add(
                            criteriaBuilder.like(
                                    criteriaBuilder.lower(root.get("nomeUsuario")),
                                    nome
                            )
                    );
                }

                // Login
                if (filtro.login() != null
                        && !filtro.login().isBlank()) {

                    String login = "%"
                            + filtro.login().trim().toLowerCase(Locale.ROOT)
                            + "%";

                    predicados.add(
                            criteriaBuilder.like(
                                    criteriaBuilder.lower(root.get("login")),
                                    login
                            )
                    );
                }

                // Empresa vinculada ao usuário
                if (filtro.nomeEmpresa() != null
                        && !filtro.nomeEmpresa().isBlank()) {

                    String nomeEmpresa = "%"
                            + filtro.nomeEmpresa().trim().toLowerCase(Locale.ROOT)
                            + "%";

                    /*
                     * Subconsulta 1:
                     * Usuário vinculado diretamente à empresa.
                     */
                    Subquery<Integer> empresaDireta =
                            query.subquery(Integer.class);

                    Root<Empresa> empresaRoot =
                            empresaDireta.from(Empresa.class);

                    empresaDireta.select(
                            criteriaBuilder.literal(1)
                    );

                    empresaDireta.where(
                            criteriaBuilder.and(
                                    criteriaBuilder.equal(
                                            empresaRoot.get("usuario").get("codigo"),
                                            root.get("codigo")
                                    ),
                                    criteriaBuilder.or(
                                            criteriaBuilder.like(
                                                    criteriaBuilder.lower(
                                                            empresaRoot.get("razaoSocial")
                                                    ),
                                                    nomeEmpresa
                                            ),
                                            criteriaBuilder.like(
                                                    criteriaBuilder.lower(
                                                            empresaRoot.get("nomeFantasia")
                                                    ),
                                                    nomeEmpresa
                                            )
                                    )
                            )
                    );

                    /*
                     * Subconsulta 2:
                     * Usuário vinculado à empresa por meio de funcionário.
                     */
                    Subquery<Integer> empresaFuncionario =
                            query.subquery(Integer.class);

                    Root<Funcionario> funcionarioRoot =
                            empresaFuncionario.from(Funcionario.class);

                    Join<Funcionario, Empresa> empresaJoin =
                            funcionarioRoot.join("empresa");

                    empresaFuncionario.select(
                            criteriaBuilder.literal(1)
                    );

                    empresaFuncionario.where(
                            criteriaBuilder.and(
                                    criteriaBuilder.equal(
                                            funcionarioRoot.get("usuario").get("codigo"),
                                            root.get("codigo")
                                    ),
                                    criteriaBuilder.or(
                                            criteriaBuilder.like(
                                                    criteriaBuilder.lower(
                                                            empresaJoin.get("razaoSocial")
                                                    ),
                                                    nomeEmpresa
                                            ),
                                            criteriaBuilder.like(
                                                    criteriaBuilder.lower(
                                                            empresaJoin.get("nomeFantasia")
                                                    ),
                                                    nomeEmpresa
                                            )
                                    )
                            )
                    );

                    predicados.add(
                            criteriaBuilder.or(
                                    criteriaBuilder.exists(empresaDireta),
                                    criteriaBuilder.exists(empresaFuncionario)
                            )
                    );
                }
            }

            return criteriaBuilder.and(
                    predicados.toArray(new Predicate[0])
            );
        };
    }
}
