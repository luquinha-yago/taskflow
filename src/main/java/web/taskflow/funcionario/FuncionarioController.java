package web.taskflow.funcionario;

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
import web.taskflow.core.web.notification.NotificacaoSweetAlert2;
import web.taskflow.core.web.notification.TipoNotificacaoSweetAlert2;
import web.taskflow.core.web.pagination.PageWrapper;
import web.taskflow.departamento.DepartamentoService;
import web.taskflow.departamento.dto.DepartamentoResponse;
import web.taskflow.empresa.EmpresaService;
import web.taskflow.empresa.dto.EmpresaResponse;
import web.taskflow.funcionario.dto.FuncionarioCreateRequest;
import web.taskflow.funcionario.dto.FuncionarioResponse;
import web.taskflow.funcionario.dto.FuncionarioSearchRequest;
import web.taskflow.funcionario.dto.FuncionarioUpdateRequest;
import web.taskflow.models.papel.PapelRepository;
import web.taskflow.models.usuario.Usuario;
import web.taskflow.models.usuario.UsuarioService;

@Slf4j
@Controller
@RequestMapping("/funcionarios")
public class FuncionarioController {

    private final FuncionarioService funcionarioService;
    private final EmpresaService empresaService;
    private final DepartamentoService departamentoService;
    private final UsuarioService usuarioService;
    private final PapelRepository papelRepository;

    public FuncionarioController(FuncionarioService funcionarioService,
                                 EmpresaService empresaService,
                                 DepartamentoService departamentoService,
                                 UsuarioService usuarioService,
                                 PapelRepository papelRepository){
        this.funcionarioService = funcionarioService;
        this.empresaService = empresaService;
        this.departamentoService = departamentoService;
        this.usuarioService = usuarioService;
        this.papelRepository = papelRepository;
    }

    @GetMapping("/cadastrar")
    public String abrirFormulario(
            FuncionarioCreateRequest request,
            HtmxRequest htmxRequest,
            Authentication authentication,
            Model model) {

        boolean ehEmpresa = authentication.getAuthorities().stream()
        .anyMatch(a -> a.getAuthority().equals("ROLE_EMPRESA"));

        if (ehEmpresa) {
            EmpresaResponse empresa =  empresaService.buscarEmpresaDoUsuarioLogado(authentication.getName());

            request = new FuncionarioCreateRequest(
                    request.nome(),
                    request.cpf(),
                    request.email(),
                    request.telefone(),
                    request.cargo(),
                    request.dataAdmissao(),
                    empresa.codigo(),
                    empresa.razaoSocial(),
                    request.codigoDepartamento(),
                    request.nomeDepartamento()
            );
            model.addAttribute(request);
        }
        return htmxRequest.isHtmxRequest() ? "funcionarios/create :: formulario" : "funcionarios/create";
    }

    @PostMapping
    public String cadastrar(@Valid FuncionarioCreateRequest form,
            BindingResult resultado,
            RedirectAttributes redirect,
            Authentication authentication,
            HtmxRequest htmxRequest) {
        if (resultado.hasErrors()) {
            log.info("O funcionário para cadastrar não é válido.");
            log.info("Erros encontrados:");
            for (FieldError erro : resultado.getFieldErrors()) {
                log.info("{}", erro);
            }
            for (ObjectError erro : resultado.getGlobalErrors()) {
                log.info("{}", erro);
            }
            return htmxRequest.isHtmxRequest() ? "funcionarios/create :: formulario" : "funcionarios/create";
        } else {
            Usuario usuario = new Usuario();
            usuario.setLogin(form.cpf());
            usuario.setNomeUsuario(form.nome());
            usuario.setSenha("{argon2}$argon2id$v=19$m=65536,t=20,p=1$dHsDQrz/yx+HqNPeWPLikg$UettLkQqXiYhfYP4QtP+g/7+9CjsSWmty0GurAbjFNw");
            usuario.adicionarPapel(papelRepository.findByNome("ROLE_FUNCIONARIO"));
            usuario.setAtivo(true);
            usuarioService.salvarUsuarioCriadoPeloSistema(usuario);

            //Garantir que a pessoa nao troque o codigo no html e venha para cá
            boolean ehEmpresa = authentication.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_EMPRESA"));

            if (ehEmpresa) {
                EmpresaResponse empresa =  empresaService.buscarEmpresaDoUsuarioLogado(authentication.getName());

                FuncionarioCreateRequest formValid = new FuncionarioCreateRequest(
                        form.nome(),
                        form.cpf(),
                        form.email(),
                        form.telefone(),
                        form.cargo(),
                        form.dataAdmissao(),
                        empresa.codigo(),
                        empresa.razaoSocial(),
                        form.codigoDepartamento(),
                        form.nomeDepartamento()
                );
                form = formValid;
            }

            funcionarioService.salvar(form,usuario);

            redirect.addFlashAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2("Funcionário salvo com sucesso!",
                            TipoNotificacaoSweetAlert2.SUCCESS, 4000));

            return htmxRequest.isHtmxRequest() ? "redirect:htmx:location:/funcionarios" : "redirect:/funcionarios";
        }
    }

    @GetMapping
    public String pesquisar(FuncionarioSearchRequest form, Model model,
            @PageableDefault(size = 7) @SortDefault(sort = "codigo", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request,
            Authentication authentication,
            HtmxRequest htmxRequest) {

        boolean ehEmpresa = authentication.getAuthorities().stream()
        .anyMatch(a -> a.getAuthority().equals("ROLE_EMPRESA"));

        if (ehEmpresa) {
            EmpresaResponse empresa =  empresaService.buscarEmpresaDoUsuarioLogado(authentication.getName());

            FuncionarioSearchRequest searchValid = new FuncionarioSearchRequest(
                        form.codigo(),
                        form.nome(),
                        form.cpf(),
                        empresa.codigo(),
                        empresa.razaoSocial(),
                        form.codigoDepartamento(),
                        form.nomeDepartamento(),
                        form.cargo(),
                        form.dataAdmissaoInicial(),
                        form.dataAdmissaoFinal()
            );
            form = searchValid;
            model.addAttribute(form);
        }

        Page<FuncionarioResponse> pagina = funcionarioService.pesquisar(form, pageable);

        log.info("Funcionários pesquisados: {}", pagina.getContent());
        if (pagina.getContent().isEmpty()) {
            model.addAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2("A busca não encontrou funcionários",
                            TipoNotificacaoSweetAlert2.INFO, 4000));
        }
        PageWrapper<FuncionarioResponse> paginaWrapper = new PageWrapper<>(pagina, request);
        model.addAttribute("pagina", paginaWrapper);
        return htmxRequest.isHtmxRequest() ? "funcionarios/lista :: conteudo" : "funcionarios/lista";
    }

    @GetMapping("/{codigo}/editar")
    public String abrirEditar(@PathVariable("codigo") Long codigo, Model model,
            HtmxRequest htmxRequest) {
        FuncionarioUpdateRequest request = funcionarioService.buscarParaEdicao(codigo);
        model.addAttribute("funcionarioUpdateRequest", request);
        model.addAttribute("codigo", codigo);
        return htmxRequest.isHtmxRequest() ? "funcionarios/edit :: formulario" : "funcionarios/edit";
    }

    @PutMapping("/{codigo}")
    public String editar(@PathVariable("codigo") Long codigo,
            @Valid FuncionarioUpdateRequest request,
            BindingResult resultado,
            RedirectAttributes redirect,
            Authentication authentication,
            HtmxRequest htmxRequest) {
        if (resultado.hasErrors()) {
            log.info("O funcionário recebido para editar não é válido.");
            log.info("Erros encontrados:");
            for (FieldError erro : resultado.getFieldErrors()) {
                log.info("{}", erro);
            }
            for (ObjectError erro : resultado.getGlobalErrors()) {
                log.info("{}", erro);
            }
            return htmxRequest.isHtmxRequest() ? "funcionarios/edit :: formulario" : "funcionarios/edit";
        } else {
            //Garantir que a pessoa nao troque o codigo no html e venha para cá
            boolean ehEmpresa = authentication.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_EMPRESA"));

            if (ehEmpresa) {
                EmpresaResponse empresa =  empresaService.buscarEmpresaDoUsuarioLogado(authentication.getName());

                FuncionarioUpdateRequest requestValid = new FuncionarioUpdateRequest(
                        request.nome(),
                        request.cpf(),
                        request.email(),
                        request.telefone(),
                        request.cargo(),
                        request.dataAdmissao(),
                        empresa.codigo(),
                        empresa.razaoSocial(),
                        request.codigoDepartamento(),
                        request.nomeDepartamento()
                );
                request = requestValid;
            }

            funcionarioService.atualizar(codigo, request);
            redirect.addFlashAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2("Funcionário alterado com sucesso!",
                            TipoNotificacaoSweetAlert2.SUCCESS, 4000));
            return htmxRequest.isHtmxRequest() ? "redirect:htmx:location:/funcionarios" : "redirect:/funcionarios";
        }
    }

    @DeleteMapping("/{codigo}")
    public String remover(@PathVariable("codigo") Long codigo,
            RedirectAttributes redirect,
            HtmxRequest htmxRequest) {
        funcionarioService.remover(codigo);
        redirect.addFlashAttribute("notificacaoSA2",
                new NotificacaoSweetAlert2("Funcionário removido com sucesso!",
                        TipoNotificacaoSweetAlert2.SUCCESS, 4000));
        return htmxRequest.isHtmxRequest() ? "redirect:htmx:location:/funcionarios" : "redirect:/funcionarios";
    }

    @GetMapping("/pesquisarempresa")
    public String pesquisarEmpresa(String termoBusca, Model model) {
        List<EmpresaResponse> empresas = empresaService.buscarPeloNome(termoBusca);
        log.debug("Empresas buscadas: {}", empresas);
        model.addAttribute("empresas", empresas);
        return "empresas/list_li :: lista";
    }

    @GetMapping("/pesquisardepartamento")
    public String pesquisarDepartamento(String termoBusca, Model model,Authentication authentication) {
        List<DepartamentoResponse> departamentos;
        boolean ehEmpresa = authentication.getAuthorities().stream()
        .anyMatch(a -> a.getAuthority().equals("ROLE_EMPRESA"));
        if (ehEmpresa) {
            EmpresaResponse empresa =  empresaService.buscarEmpresaDoUsuarioLogado(authentication.getName());
            departamentos = departamentoService.buscarPeloNomeEEmpresa(termoBusca,empresa.codigo());
        }
        else
            departamentos = departamentoService.buscarPeloNome(termoBusca);
        log.debug("Departamentos buscados: {}", departamentos);
        model.addAttribute("departamentos", departamentos);
        return "departamentos/list_li :: lista";
    }
}
