package web.taskflow.models.usuario;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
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
import web.taskflow.empresa.EmpresaService;
import web.taskflow.empresa.dto.EmpresaResponse;
import web.taskflow.models.usuario.dto.UsuarioCreateRequest;
import web.taskflow.models.usuario.dto.UsuarioResponse;
import web.taskflow.models.usuario.dto.UsuarioSearchRequest;
import web.taskflow.models.usuario.dto.UsuarioUpdateRequest;

@Slf4j
@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final EmpresaService empresaService;

    public UsuarioController(UsuarioService usuarioService,
                            EmpresaService empresaService
    ) {
        this.usuarioService = usuarioService;
        this.empresaService = empresaService;
    }

    @GetMapping("/novo")
    public String abrirFormulario(
            UsuarioCreateRequest request,
            HtmxRequest htmxRequest) {

        return htmxRequest.isHtmxRequest()
                ? "usuarios/create :: formulario"
                : "usuarios/create";
    }

    @PostMapping
    public String cadastrar(
            @Valid UsuarioCreateRequest form,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect,
            HtmxRequest htmxRequest) {

        if (resultado.hasErrors()) {

            log.info("O usuário recebido para cadastrar não é válido.");
            log.info("Erros encontrados:");

            for (FieldError erro : resultado.getFieldErrors()) {
                log.info("{}", erro);
            }

            for (ObjectError erro : resultado.getGlobalErrors()) {
                log.info("{}", erro);
            }

            return htmxRequest.isHtmxRequest()
                    ? "usuarios/create :: formulario"
                    : "usuarios/create";
        }

        usuarioService.salvar(form);

        redirect.addFlashAttribute(
                "notificacaoSA2",
                new NotificacaoSweetAlert2(
                        "Administrador cadastrado com sucesso!",
                        TipoNotificacaoSweetAlert2.SUCCESS,
                        4000
                )
        );

        return htmxRequest.isHtmxRequest()
                ? "redirect:htmx:location:/usuarios"
                : "redirect:/usuarios";
    }

    @GetMapping
    public String pesquisar(
            UsuarioSearchRequest filtro,
            Model model,
            @PageableDefault(size = 7)
            @SortDefault(sort = "codigo", direction = Sort.Direction.ASC)
            Pageable pageable,
            HttpServletRequest request,
            HtmxRequest htmxRequest) {


        Page<UsuarioResponse> pagina =
                usuarioService.pesquisar(filtro, pageable);

        if (pagina.getContent().isEmpty()) {
            model.addAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2(
                            "A busca não encontrou usuários.",
                            TipoNotificacaoSweetAlert2.INFO,
                            4000));
        }

        model.addAttribute("pagina", new PageWrapper<>(pagina, request));

        return htmxRequest.isHtmxRequest()
                ? "usuarios/lista :: conteudo"
                : "usuarios/lista";
    }

    @GetMapping("/{codigo}/editar")
    public String abrirEditar(
            @PathVariable Long codigo,
            Model model,
            HtmxRequest htmxRequest) {

        UsuarioUpdateRequest usuario = usuarioService.buscarParaEdicao(codigo);

        model.addAttribute("usuarioUpdateRequest", usuario);
        model.addAttribute("codigo", codigo);

        // O login será apresentado na tela, mas não poderá ser alterado.
        model.addAttribute("loginUsuario",
                usuarioService.buscarLogin(codigo));

        return htmxRequest.isHtmxRequest()
                ? "usuarios/edit :: formulario"
                : "usuarios/edit";
    }

    @PutMapping("/{codigo}")
    public String editar(
            @PathVariable Long codigo,
            @Valid UsuarioUpdateRequest form,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect,
            HtmxRequest htmxRequest) {


        if (resultado.hasErrors()) {

            log.info("O usuário recebido para editar não é válido.");

            model.addAttribute("codigo", codigo);
            model.addAttribute("loginUsuario",
                    usuarioService.buscarLogin(codigo));

            return htmxRequest.isHtmxRequest()
                    ? "usuarios/edit :: formulario"
                    : "usuarios/edit";
        }

        usuarioService.atualizar(codigo, form);

        redirect.addFlashAttribute("notificacaoSA2",
                new NotificacaoSweetAlert2(
                        "Usuário alterado com sucesso!",
                        TipoNotificacaoSweetAlert2.SUCCESS,
                        4000));

        return htmxRequest.isHtmxRequest()
                ? "redirect:htmx:location:/usuarios"
                : "redirect:/usuarios";
    }

    @PostMapping("/{codigo}/redefinir-senha")
    public String redefinirSenha(
            @PathVariable Long codigo,
            RedirectAttributes redirect,
            HtmxRequest htmxRequest) {

        usuarioService.redefinirSenha(codigo);

        redirect.addFlashAttribute("notificacaoSA2",
                new NotificacaoSweetAlert2(
                        "Senha redefinida para 12345 com sucesso!",
                        TipoNotificacaoSweetAlert2.SUCCESS,
                        4000));

        return htmxRequest.isHtmxRequest()
                ? "redirect:htmx:location:/usuarios"
                : "redirect:/usuarios";
    }

    @GetMapping("/pesquisarempresa")
    public String pesquisarEmpresa(String termoBusca, Model model) {
        List<EmpresaResponse> empresas = empresaService.buscarPeloNome(termoBusca);
        log.debug("Empresas buscadas: {}", empresas);
        model.addAttribute("empresas", empresas);
        return "empresas/list_li :: lista";
    }
}