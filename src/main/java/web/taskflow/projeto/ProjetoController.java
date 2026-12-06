package web.taskflow.projeto;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import web.taskflow.common.enums.Prioridade;
import web.taskflow.common.enums.StatusProjeto;
import web.taskflow.common.enums.StatusTarefa;
import web.taskflow.core.web.notification.NotificacaoSweetAlert2;
import web.taskflow.core.web.notification.TipoNotificacaoSweetAlert2;
import web.taskflow.core.web.pagination.PageWrapper;
import web.taskflow.departamento.DepartamentoService;
import web.taskflow.departamento.dto.DepartamentoResponse;
import web.taskflow.empresa.EmpresaService;
import web.taskflow.projeto.dto.ProjetoCreateRequest;
import web.taskflow.projeto.dto.ProjetoResponse;
import web.taskflow.projeto.dto.ProjetoSearchRequest;
import web.taskflow.projeto.dto.ProjetoUpdateRequest;
import web.taskflow.tarefa.TarefaService;
import web.taskflow.tarefa.dto.TarefaResponse;
import web.taskflow.tarefa.dto.TarefaSearchRequest;

@Slf4j
@Controller
@RequestMapping("/projetos")
public class ProjetoController {

    private final ProjetoService projetoService;
    private final DepartamentoService departamentoService;
    private final TarefaService tarefaService;
    private final EmpresaService empresaService;

    public ProjetoController(ProjetoService projetoService,
                             DepartamentoService departamentoService,
                             TarefaService tarefaService,
                             EmpresaService empresaService
    ) {
        this.projetoService = projetoService;
        this.departamentoService = departamentoService;
        this.tarefaService = tarefaService;
        this.empresaService = empresaService;
    }

    @GetMapping("/cadastrar")
    public String abrirFormulario(ProjetoCreateRequest request,
                                  Model model,
                                  Authentication authentication,
                                  HtmxRequest htmxRequest) {
        ControleAcesso.exigirPapel(authentication, ControleAcesso.ADMIN, ControleAcesso.EMPRESA);
        // Situação e prioridade já vêm marcadas com os valores padrão do projeto
        model.addAttribute("projetoCreateRequest", new ProjetoCreateRequest(
                request.nome(),
                request.descricao(),
                request.dataInicio(),
                request.dataFim(),
                request.statusProjeto() != null ? request.statusProjeto() : StatusProjeto.PLANEJADO,
                request.prioridade() != null ? request.prioridade() : Prioridade.MEDIA,
                request.codigoDepartamento(),
                request.nomeDepartamento()));
        model.addAttribute("statusProjetos", StatusProjeto.values());
        model.addAttribute("prioridades", Prioridade.values());
        return htmxRequest.isHtmxRequest() ? "projetos/create :: formulario" : "projetos/create";
    }

    @PostMapping
    public String cadastrar(@Valid ProjetoCreateRequest form,
                            BindingResult resultado,
                            Model model,
                            RedirectAttributes redirect,
                            Authentication authentication,
                            HtmxRequest htmxRequest) {
        ControleAcesso.exigirPapel(authentication, ControleAcesso.ADMIN, ControleAcesso.EMPRESA);
        if (resultado.hasErrors()) {
            log.info("O projeto para cadastrar não é válido.");
            log.info("Erros encontrados:");
            for (FieldError erro : resultado.getFieldErrors()) {
                log.info("{}", erro);
            }
            for (ObjectError erro : resultado.getGlobalErrors()) {
                log.info("{}", erro);
            }
            model.addAttribute("statusProjetos", StatusProjeto.values());
            model.addAttribute("prioridades", Prioridade.values());
            return htmxRequest.isHtmxRequest() ? "projetos/create :: formulario" : "projetos/create";
        } else {
            projetoService.salvar(form, authentication);
            redirect.addFlashAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2("Projeto criado com sucesso!",
                            TipoNotificacaoSweetAlert2.SUCCESS, 4000));

            return htmxRequest.isHtmxRequest() ? "redirect:htmx:location:/projetos" : "redirect:/projetos";
        }
    }

    @GetMapping
    public String pesquisar(ProjetoSearchRequest form, Model model,
                            @PageableDefault(size = 7) @SortDefault(sort = "codigo", direction = Sort.Direction.ASC) Pageable pageable,
                            HttpServletRequest request,
                            Authentication authentication,
                            HtmxRequest htmxRequest) {
        Page<ProjetoResponse> pagina;
        if (form.possuiPeriodoInvalido()) {
            pagina = Page.empty(pageable);
            model.addAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2("A data inicial não pode ser posterior à data final.",
                            TipoNotificacaoSweetAlert2.WARNING, 4000));
        } else {
            pagina = projetoService.pesquisar(form, pageable, authentication);
        }
        log.info("Projetos pesquisados: {}", pagina.getContent());
        if (pagina.getContent().isEmpty() && !form.possuiPeriodoInvalido()) {
            model.addAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2("A busca não encontrou projetos.",
                            TipoNotificacaoSweetAlert2.INFO, 4000));
        }
        PageWrapper<ProjetoResponse> paginaWrapper = new PageWrapper<>(pagina, request);
        model.addAttribute("statusProjetos", StatusProjeto.values());
        model.addAttribute("prioridades", Prioridade.values());
        model.addAttribute("pagina", paginaWrapper);
        return htmxRequest.isHtmxRequest() ? "projetos/lista :: conteudo" : "projetos/lista";
    }

    @GetMapping("/{codigo}/editar")
    public String abrirEditar(@PathVariable("codigo") Long codigo, Model model,
                              Authentication authentication,
                              HtmxRequest htmxRequest) {
        ControleAcesso.exigirPapel(authentication, ControleAcesso.ADMIN, ControleAcesso.EMPRESA);
        ProjetoUpdateRequest request = projetoService.buscarParaEdicao(codigo, authentication);
        model.addAttribute("projetoUpdateRequest", request);
        model.addAttribute("codigo", codigo);
        model.addAttribute("statusProjetos", StatusProjeto.values());
        model.addAttribute("prioridades", Prioridade.values());
        return htmxRequest.isHtmxRequest() ? "projetos/edit :: formulario" : "projetos/edit";
    }

    @PutMapping("/{codigo}")
    public String editar(@PathVariable("codigo") Long codigo,
                         @Valid ProjetoUpdateRequest request,
                         BindingResult resultado,
                         Model model,
                         RedirectAttributes redirect,
                         Authentication authentication,
                         HtmxRequest htmxRequest) {
        ControleAcesso.exigirPapel(authentication, ControleAcesso.ADMIN, ControleAcesso.EMPRESA);
        if (resultado.hasErrors()) {
            log.info("O projeto recebido para editar não é válido.");
            log.info("Erros encontrados:");
            for (FieldError erro : resultado.getFieldErrors()) {
                log.info("{}", erro);
            }
            for (ObjectError erro : resultado.getGlobalErrors()) {
                log.info("{}", erro);
            }
            model.addAttribute("codigo", codigo);
            model.addAttribute("statusProjetos", StatusProjeto.values());
            model.addAttribute("prioridades", Prioridade.values());
            return htmxRequest.isHtmxRequest() ? "projetos/edit :: formulario" : "projetos/edit";
        } else {
            projetoService.atualizar(codigo, request, authentication);
            redirect.addFlashAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2("Projeto alterado com sucesso!",
                            TipoNotificacaoSweetAlert2.SUCCESS, 4000));
            return htmxRequest.isHtmxRequest() ? "redirect:htmx:location:/projetos" : "redirect:/projetos";
        }
    }

    @DeleteMapping("/{codigo}")
    public String remover(@PathVariable("codigo") Long codigo,
                          RedirectAttributes redirect,
                          Authentication authentication,
                          HtmxRequest htmxRequest) {
        ControleAcesso.exigirPapel(authentication, ControleAcesso.ADMIN, ControleAcesso.EMPRESA);
        projetoService.remover(codigo, authentication);
        redirect.addFlashAttribute("notificacaoSA2",
                new NotificacaoSweetAlert2("Projeto removido com sucesso!",
                        TipoNotificacaoSweetAlert2.SUCCESS, 4000));
        return htmxRequest.isHtmxRequest() ? "redirect:htmx:location:/projetos" : "redirect:/projetos";
    }

    @GetMapping("/{codigo}")
    public String abrirProjeto(@PathVariable("codigo") Long codigo,
                              TarefaSearchRequest filtro, Model model,
                              @PageableDefault(size = 40) @SortDefault(sort = "dataPrazo", direction = Sort.Direction.ASC) Pageable pageable,
                              HttpServletRequest request,
                              Authentication authentication,
                              HtmxRequest htmxRequest){
        ProjetoResponse projeto = projetoService.buscarParaVisualizar(codigo, authentication);

        // As tarefas do quadro são sempre as do projeto aberto
        TarefaSearchRequest filtroTarefas = new TarefaSearchRequest(
                filtro.titulo(),
                filtro.dataCriacaoInicial(), filtro.dataCriacaoFinal(),
                filtro.dataPrazoInicial(), filtro.dataPrazoFinal(),
                filtro.dataConclusaoInicial(), filtro.dataConclusaoFinal(),
                filtro.statusTarefa(), filtro.prioridade(),
                codigo, projeto.nome(),
                filtro.codigoFuncionarioResponsavel(), filtro.nomeFuncionarioResponsavel());

        Page<TarefaResponse> tarefas;
        if (filtroTarefas.possuiPeriodoInvalido()) {
            tarefas = Page.empty(pageable);
            model.addAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2("A data inicial não pode ser posterior à data final.",
                            TipoNotificacaoSweetAlert2.WARNING, 4000));
        } else {
            tarefas = tarefaService.pesquisar(filtroTarefas, pageable, authentication);
        }
        log.info("Tarefas do projeto {}: {}", codigo, tarefas.getContent());

        model.addAttribute("projeto", projeto);
        model.addAttribute("tarefaSearchRequest", filtroTarefas);
        model.addAttribute("pagina", new PageWrapper<>(tarefas, request));
        model.addAttribute("statusTarefas", StatusTarefa.values());
        model.addAttribute("prioridades", Prioridade.values());
        return htmxRequest.isHtmxRequest() ? "projetos/visualizar :: conteudo" : "projetos/visualizar";
    }

    @GetMapping("/pesquisardepartamento")
    public String pesquisarDepartamento(String termoBusca,
                                        Authentication authentication,
                                        Model model) {
        // Usado no formulário de projeto (ADMIN/EMPRESA) e no filtro da listagem (todos os papéis).
        // ADMIN busca em todas as empresas; EMPRESA e FUNCIONARIO somente na própria empresa.
        List<DepartamentoResponse> departamento;
        if (ControleAcesso.isAdmin(authentication)) {
            departamento = departamentoService.buscarPeloNome(termoBusca);
        } else {
            departamento = empresaService.buscarCodigoEmpresaDoUsuarioLogado(authentication.getName())
                    .map(codigoEmpresa -> departamentoService.buscarPeloNomeEEmpresa(termoBusca, codigoEmpresa))
                    .orElse(List.of());
        }
        log.debug("Departamentos buscados: {}", departamento);
        model.addAttribute("departamentos", departamento);
        return "departamentos/list_li :: lista";
    }

}
