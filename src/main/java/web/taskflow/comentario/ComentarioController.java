package web.taskflow.comentario;

import java.util.List;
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
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import web.taskflow.comentario.dto.ComentarioCreateRequest;
import web.taskflow.comentario.dto.ComentarioUpdateRequest;
import web.taskflow.common.exception.PrazoOperacaoComentarioExpiradoException;
import web.taskflow.core.web.notification.NotificacaoSweetAlert2;
import web.taskflow.core.web.notification.TipoNotificacaoSweetAlert2;
import web.taskflow.empresa.EmpresaService;
import web.taskflow.funcionario.FuncionarioService;
import web.taskflow.funcionario.dto.FuncionarioResponse;
import web.taskflow.projeto.ControleAcesso;

@Slf4j
@Controller
@RequestMapping("/comentarios")
public class ComentarioController {

    private final ComentarioService comentarioService;
    private final FuncionarioService funcionarioService;
    private final EmpresaService empresaService;

    public ComentarioController(ComentarioService comentarioService,
                                FuncionarioService funcionarioService,
                                EmpresaService empresaService
    ) {
        this.comentarioService = comentarioService;
        this.funcionarioService = funcionarioService;
        this.empresaService = empresaService;
    }

    @PostMapping
    public String cadastrar(@Valid ComentarioCreateRequest form,
                            BindingResult resultado,
                            Model model,
                            RedirectAttributes redirect,
                            Authentication authentication,
                            HtmxRequest htmxRequest) {
        if (resultado.hasErrors()) {
            log.info("O comentário não é válido.");
            log.info("Erros encontrados:");
            for (FieldError erro : resultado.getFieldErrors()) {
                log.info("{}", erro);
            }
            for (ObjectError erro : resultado.getGlobalErrors()) {
                log.info("{}", erro);
            }
            // Sem a tarefa não há para onde voltar, então volta para a lista de projetos
            String urlTarefa = form.codigoTarefa() != null ? "/tarefas/" + form.codigoTarefa() : "/projetos";
            redirect.addFlashAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2(primeiraMensagemDeErro(resultado),
                            TipoNotificacaoSweetAlert2.ERROR, 4000));
            return htmxRequest.isHtmxRequest() ? "redirect:htmx:location:" + urlTarefa : "redirect:" + urlTarefa;
        } else {
            comentarioService.salvar(form, authentication);
            redirect.addFlashAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2("Comentário postado com sucesso!",
                            TipoNotificacaoSweetAlert2.SUCCESS, 4000));
            String urlTarefa = "/tarefas/" + form.codigoTarefa();
            return htmxRequest.isHtmxRequest() ? "redirect:htmx:location:" + urlTarefa : "redirect:" + urlTarefa;
        }
    }

    @PutMapping("/{codigo}")
    public String editar(
            @PathVariable("codigo") Long codigo,
            @Valid ComentarioUpdateRequest request,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect,
            Authentication authentication,
            HtmxRequest htmxRequest) {

        if (resultado.hasErrors()) {
            log.info("O comentário recebido para editar não é válido.");
            log.info("Erros encontrados:");
            for (FieldError erro : resultado.getFieldErrors()) {
                log.info("{}", erro);
            }
            for (ObjectError erro : resultado.getGlobalErrors()) {
                log.info("{}", erro);
            }
            Long codigoTarefa = comentarioService.buscarCodigoTarefa(codigo, authentication);
            redirect.addFlashAttribute(
                    "notificacaoSA2",
                    new NotificacaoSweetAlert2(
                            primeiraMensagemDeErro(resultado),
                            TipoNotificacaoSweetAlert2.WARNING,
                            4000
                    )
            );
            String urlTarefa = "/tarefas/" + codigoTarefa;
            return htmxRequest.isHtmxRequest()
                    ? "redirect:htmx:location:" + urlTarefa
                    : "redirect:" + urlTarefa;

        } else {
            try {
                Long codigoTarefa = comentarioService.editar(codigo, request.comentario(), authentication);
                redirect.addFlashAttribute(
                        "notificacaoSA2",
                        new NotificacaoSweetAlert2(
                                "Comentário alterado com sucesso!",
                                TipoNotificacaoSweetAlert2.SUCCESS,
                                4000
                        )
                );
                String urlTarefa = "/tarefas/" + codigoTarefa;
                return htmxRequest.isHtmxRequest()
                        ? "redirect:htmx:location:" + urlTarefa
                        : "redirect:" + urlTarefa;
            } catch (PrazoOperacaoComentarioExpiradoException e) {
                redirect.addFlashAttribute(
                        "notificacaoSA2",
                        new NotificacaoSweetAlert2(
                                "Não é possível editar comentários com mais de 1 minuto de publicação!",
                                TipoNotificacaoSweetAlert2.WARNING,
                                4000
                        )
                );
                String urlTarefa = "/tarefas/" + e.getCodigoTarefa();
                return htmxRequest.isHtmxRequest()
                        ? "redirect:htmx:location:" + urlTarefa
                        : "redirect:" + urlTarefa;
            }
        }
    }

    @DeleteMapping("/{codigo}")
    public String remover(
            @PathVariable("codigo") Long codigo,
            RedirectAttributes redirect,
            Authentication authentication,
            HtmxRequest htmxRequest) {

        try {

            Long codigoTarefa = comentarioService.excluir(codigo, authentication);

            redirect.addFlashAttribute(
                    "notificacaoSA2",
                    new NotificacaoSweetAlert2(
                            "Comentário removido com sucesso!",
                            TipoNotificacaoSweetAlert2.SUCCESS,
                            4000
                    )
            );

            String urlTarefa = "/tarefas/" + codigoTarefa;

            return htmxRequest.isHtmxRequest()
                    ? "redirect:htmx:location:" + urlTarefa
                    : "redirect:" + urlTarefa;

        } catch (PrazoOperacaoComentarioExpiradoException e) {

            redirect.addFlashAttribute(
                    "notificacaoSA2",
                    new NotificacaoSweetAlert2(
                            "Não é possível remover comentários com mais de 1 minuto de publicação!",
                            TipoNotificacaoSweetAlert2.WARNING,
                            4000
                    )
            );

            String urlTarefa = "/tarefas/" + e.getCodigoTarefa();

            return htmxRequest.isHtmxRequest()
                    ? "redirect:htmx:location:" + urlTarefa
                    : "redirect:" + urlTarefa;
        }
    }

    @GetMapping("/pesquisarfuncionario")
    public String pesquisarFuncionario(String termoBusca,
                                       Authentication authentication,
                                       Model model) {
        // ADMIN busca em todas as empresas; EMPRESA e FUNCIONARIO somente na própria empresa.
        // Mesmo que um filtro de outro funcionário seja enviado, a listagem de comentários
        // já é restrita à empresa do usuário logado.
        List<FuncionarioResponse> funcionarios;
        if (ControleAcesso.isAdmin(authentication)) {
            funcionarios = funcionarioService.buscarPeloNome(termoBusca);
        } else {
            funcionarios = empresaService.buscarCodigoEmpresaDoUsuarioLogado(authentication.getName())
                    .map(codigoEmpresa -> funcionarioService.buscarPeloNomeEEmpresa(termoBusca, codigoEmpresa))
                    .orElse(List.of());
        }
        log.debug("Funcionários buscados: {}", funcionarios);
        model.addAttribute("funcionarios", funcionarios);
        return "funcionarios/list_li :: lista";
    }

    // Mostra ao usuário o motivo da recusa (ex.: comentário vazio ou longo demais)
    private String primeiraMensagemDeErro(BindingResult resultado) {
        return resultado.getAllErrors().stream()
                .map(ObjectError::getDefaultMessage)
                .findFirst()
                .orElse("Verifique os dados informados.") + ".";
    }
}
