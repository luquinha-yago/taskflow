package web.taskflow.comentario;

import java.time.Duration;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import web.taskflow.comentario.dto.ComentarioCreateRequest;
import web.taskflow.comentario.dto.ComentarioResponse;
import web.taskflow.comentario.dto.ComentarioSearchRequest;
import web.taskflow.common.enums.Status;
import web.taskflow.common.exception.EntidadeNaoEncontradaException;
import web.taskflow.common.exception.PrazoOperacaoComentarioExpiradoException;
import web.taskflow.funcionario.Funcionario;
import web.taskflow.funcionario.FuncionarioRepository;
import web.taskflow.projeto.ControleAcesso;
import web.taskflow.tarefa.Tarefa;
import web.taskflow.tarefa.TarefaService;

@Service
@Transactional(readOnly = true)
public class ComentarioService {

    private final ComentarioRepository comentarioRepository;
    private final TarefaService tarefaService;
    private final FuncionarioRepository funcionarioRepository;

    public ComentarioService(ComentarioRepository comentarioRepository,
                             TarefaService tarefaService,
                             FuncionarioRepository funcionarioRepository
    ){
        this.comentarioRepository = comentarioRepository;
        this.tarefaService = tarefaService;
        this.funcionarioRepository = funcionarioRepository;
    }

    @Transactional
    public void salvar(ComentarioCreateRequest form, Authentication autenticacao) {
        comentarioRepository.save(toEntity(form, autenticacao));
    }

    public Page<ComentarioResponse> pesquisar(
            ComentarioSearchRequest filtro,
            Long codigoTarefa,
            Pageable pageable,
            Authentication autenticacao) {

        Specification<Comentario> specification =
                ComentarioSpecifications.comFiltros(filtro, codigoTarefa)
                        .and(ComentarioSpecifications.acessivelPor(autenticacao));

        return comentarioRepository
                .findAll(specification, pageable)
                .map(comentario -> toResponse(comentario, autenticacao));
    }

    @Transactional
    public Long editar(Long codigo, String novoComentario, Authentication autenticacao) {

        Comentario comentario = buscarComentarioAcessivel(codigo, autenticacao);
        verificarPermissaoAlteracao(comentario, autenticacao);

        Long codigoTarefa = comentario.getTarefa().getCodigo();

        validarPrazoOperacao(
                comentario,
                Duration.ofMinutes(1),
                "editar"
        );

        comentario.setComentario(novoComentario);
        comentarioRepository.save(comentario);
        return codigoTarefa;
    }

    @Transactional
    public Long excluir(Long codigo, Authentication autenticacao) {

        Comentario comentario = buscarComentarioAcessivel(codigo, autenticacao);
        verificarPermissaoAlteracao(comentario, autenticacao);

        Long codigoTarefa = comentario.getTarefa().getCodigo();

        validarPrazoOperacao(
                comentario,
                Duration.ofMinutes(1),
                "excluir"
        );

        comentario.setStatus(Status.INATIVO);

        return codigoTarefa;
    }

    public Long buscarCodigoTarefa(Long codigo, Authentication autenticacao) {
        return buscarComentarioAcessivel(codigo, autenticacao).getTarefa().getCodigo();
    }

    private void validarPrazoOperacao(
        Comentario comentario,
        Duration prazo,
        String operacao) {

        LocalDateTime limite = comentario.getDataHoraRegistro().plus(prazo);

        if (LocalDateTime.now().isAfter(limite)) {
            throw new PrazoOperacaoComentarioExpiradoException(
                    "O prazo para " + operacao + " deste comentário expirou.",
                    comentario.getTarefa().getCodigo()
            );
        }
    }

    /**
     * Busca um comentário ativo cuja tarefa pertença à empresa do usuário logado.
     * Comentário de outra empresa é tratado como inexistente (404).
     */
    private Comentario buscarComentarioAcessivel(Long codigo, Authentication autenticacao) {
        Specification<Comentario> specification =
                ComentarioSpecifications.ativoComCodigo(codigo)
                        .and(ComentarioSpecifications.acessivelPor(autenticacao));
        return comentarioRepository.findOne(specification)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Comentário não encontrado."));
    }

    /**
     * Editam/removem o comentário: ADMIN, a EMPRESA dona da tarefa
     * (a consulta já garante que é a mesma empresa) e o funcionário autor.
     */
    private boolean podeAlterar(Comentario comentario, Authentication autenticacao) {
        if (ControleAcesso.isGestor(autenticacao)) {
            return true;
        }
        Funcionario autor = comentario.getFuncionario();
        return autenticacao != null
                && autor != null
                && autor.getUsuario() != null
                && autenticacao.getName().equals(autor.getUsuario().getLogin());
    }

    private void verificarPermissaoAlteracao(Comentario comentario, Authentication autenticacao) {
        if (!podeAlterar(comentario, autenticacao)) {
            throw new AccessDeniedException("Somente o autor pode alterar este comentário.");
        }
    }

    private Comentario toEntity(ComentarioCreateRequest request, Authentication autenticacao) {
        Comentario comentario = new Comentario();
        comentario.setComentario(request.comentario());
        comentario.setDataHoraRegistro(LocalDateTime.now());
        // A tarefa precisa ser da empresa do usuário logado
        Tarefa tarefa = tarefaService.buscarTarefaAcessivel(request.codigoTarefa(), autenticacao);
        comentario.setTarefa(tarefa);
        // O autor NÃO vem da requisição (codigoFuncionario poderia ser forjado para
        // comentar em nome de outra pessoa); ele é sempre o funcionário logado.
        comentario.setFuncionario(buscarFuncionarioLogado(autenticacao));
        return comentario;
    }

    /**
     * Funcionário ativo do usuário logado. Usuários ADMIN e EMPRESA não são
     * funcionários, então para eles o autor do comentário fica nulo.
     */
    private Funcionario buscarFuncionarioLogado(Authentication autenticacao) {
        if (autenticacao == null) {
            return null;
        }
        return funcionarioRepository.findByUsuarioLogin(autenticacao.getName())
                .filter(funcionario -> funcionario.getStatus() == Status.ATIVO)
                .orElse(null);
    }

    private ComentarioResponse toResponse(Comentario comentario, Authentication autenticacao) {

        return new ComentarioResponse(
            comentario.getCodigo(),
            comentario.getComentario(),
            comentario.getDataHoraRegistro(),

            comentario.getFuncionario() != null
                ? comentario.getFuncionario().getCodigo()
                : null,

            comentario.getFuncionario() != null
                ? comentario.getFuncionario().getNome()
                : null,

            comentario.getTarefa() != null
                ? comentario.getTarefa().getCodigo()
                : null,

            comentario.getTarefa() != null
                ? comentario.getTarefa().getTitulo()
                : null,

            podeAlterar(comentario, autenticacao)
        );
    }

}
