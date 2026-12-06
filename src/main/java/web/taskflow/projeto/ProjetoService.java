package web.taskflow.projeto;

import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import web.taskflow.common.enums.Status;
import web.taskflow.common.exception.EntidadeNaoEncontradaException;
import web.taskflow.departamento.Departamento;
import web.taskflow.departamento.DepartamentoRepository;
import web.taskflow.projeto.dto.ProjetoCreateRequest;
import web.taskflow.projeto.dto.ProjetoResponse;
import web.taskflow.projeto.dto.ProjetoSearchRequest;
import web.taskflow.projeto.dto.ProjetoUpdateRequest;

@Service
@Transactional(readOnly = true)
public class ProjetoService {

    private final ProjetoRepository projetoRepository;
    private final DepartamentoRepository departamentoRepository;

    public ProjetoService(ProjetoRepository projetoRepository,
                          DepartamentoRepository departamentoRepository
    ) {
        this.projetoRepository = projetoRepository;
        this.departamentoRepository = departamentoRepository;
    }

    @Transactional
    public void salvar(ProjetoCreateRequest form, Authentication autenticacao) {
        projetoRepository.save(toEntity(form, autenticacao));
    }

    @Transactional(readOnly = true)
    public Page<ProjetoResponse> pesquisar(
            ProjetoSearchRequest filtro,
            Pageable pageable,
            Authentication autenticacao) {

        Specification<Projeto> specification =
                ProjetoSpecifications.comFiltros(filtro)
                        .and(ProjetoSpecifications.acessivelPor(autenticacao));

        return projetoRepository
                .findAll(specification, pageable)
                .map(this::toResponse);
    }

    public ProjetoResponse buscarParaVisualizar(Long codigo, Authentication autenticacao) {
        return toResponse(buscarProjetoAcessivel(codigo, autenticacao));
    }

    public ProjetoUpdateRequest buscarParaEdicao(Long codigo, Authentication autenticacao) {
        return toUpdateRequest(buscarProjetoAcessivel(codigo, autenticacao));
    }

    @Transactional
    public void atualizar(Long codigo, ProjetoUpdateRequest request, Authentication autenticacao) {
        Projeto projeto = buscarProjetoAcessivel(codigo, autenticacao);
        projeto.setNome(request.nome());
        projeto.setDescricao(request.descricao());
        // A data de criação não muda na edição
        projeto.setDataInicio(request.dataInicio());
        projeto.setDataFim(request.dataFim());
        projeto.setStatusProjeto(request.statusProjeto());
        projeto.setPrioridade(request.prioridade());
        projeto.setDepartamento(buscarDepartamentoAcessivel(request.codigoDepartamento(), autenticacao));
        projetoRepository.save(projeto);
    }

    @Transactional
    public void remover(Long codigo, Authentication autenticacao) {
        Projeto projeto = buscarProjetoAcessivel(codigo, autenticacao);
        projeto.setStatus(Status.INATIVO);
        projetoRepository.save(projeto);
    }

    /**
     * Busca um projeto ativo que pertença à empresa do usuário logado.
     * Também é usado por tarefas e comentários para validar o acesso.
     */
    public Projeto buscarProjetoAcessivel(Long codigo, Authentication autenticacao) {
        if (codigo == null) {
            throw new EntidadeNaoEncontradaException("Projeto não encontrado.");
        }
        Specification<Projeto> specification =
                ProjetoSpecifications.ativoComCodigo(codigo)
                        .and(ProjetoSpecifications.acessivelPor(autenticacao));
        return projetoRepository.findOne(specification)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Projeto não encontrado."));
    }

    /**
     * O departamento do projeto precisa ser da empresa do usuário logado.
     * Assim uma empresa não consegue criar/mover projetos para departamentos de outra
     * (por exemplo, alterando o código do departamento na requisição).
     */
    private Departamento buscarDepartamentoAcessivel(Long codigoDepartamento, Authentication autenticacao) {
        if (codigoDepartamento == null) {
            throw new EntidadeNaoEncontradaException("Departamento não encontrado.");
        }
        Departamento departamento = departamentoRepository.findByCodigoAndStatus(codigoDepartamento, Status.ATIVO)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Departamento não encontrado."));
        if (!ControleAcesso.isEmpresaDoUsuario(departamento.getEmpresa(), autenticacao)) {
            throw new EntidadeNaoEncontradaException("Departamento não encontrado.");
        }
        return departamento;
    }

    private Projeto toEntity(ProjetoCreateRequest request, Authentication autenticacao) {
        Projeto projeto = new Projeto();
        projeto.setNome(request.nome());
        projeto.setDescricao(request.descricao());
        projeto.setDataCriacao(LocalDate.now());
        projeto.setDataInicio(request.dataInicio());
        projeto.setDataFim(request.dataFim());
        projeto.setStatusProjeto(request.statusProjeto());
        projeto.setPrioridade(request.prioridade());
        projeto.setDepartamento(buscarDepartamentoAcessivel(request.codigoDepartamento(), autenticacao));
        return projeto;
    }

    private ProjetoResponse toResponse(Projeto projeto) {

        Departamento departamento = projeto.getDepartamento();

        return new ProjetoResponse(
            projeto.getCodigo(),
            projeto.getNome(),
            projeto.getDescricao(),
            projeto.getDataCriacao(),
            projeto.getDataInicio(),
            projeto.getDataFim(),
            projeto.getDataConclusao(),
            projeto.getStatusProjeto(),
            projeto.getPrioridade(),
            departamento != null ? departamento.getCodigo() : null,
            departamento != null ? departamento.getNome() : null
        );
    }

    private ProjetoUpdateRequest toUpdateRequest(Projeto projeto) {

        Departamento departamento = projeto.getDepartamento();

        return new ProjetoUpdateRequest(
            projeto.getNome(),
            projeto.getDescricao(),
            projeto.getDataInicio(),
            projeto.getDataFim(),
            projeto.getStatusProjeto(),
            projeto.getPrioridade(),
            departamento != null ? departamento.getCodigo() : null,
            departamento != null ? departamento.getNome() : null
        );
    }
}
