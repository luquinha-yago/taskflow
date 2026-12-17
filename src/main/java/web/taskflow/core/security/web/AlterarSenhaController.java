package web.taskflow.core.security.web;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import web.taskflow.core.web.notification.NotificacaoSweetAlert2;
import web.taskflow.core.web.notification.TipoNotificacaoSweetAlert2;
import web.taskflow.models.usuario.UsuarioService;
import web.taskflow.models.usuario.dto.AlterarSenhaRequest;


@Slf4j
@Controller
@RequestMapping("/alterar-senha")
public class AlterarSenhaController {

    private final UsuarioService usuarioService;

    public AlterarSenhaController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String alterarSenha(Model model) {
        model.addAttribute("alterarSenhaRequest", new AlterarSenhaRequest("", ""));
        return "alterar_senha";
    }

    @PostMapping
    public String alterarSenha(
            @Valid @ModelAttribute("alterarSenhaRequest") AlterarSenhaRequest form,
            BindingResult resultado,
            Authentication authentication,
            Model model,
            RedirectAttributes redirect,
            HtmxRequest htmxRequest) {

        if (resultado.hasErrors()) {
            log.info("A alteração de senha não é válida.");
            log.info("Erros encontrados:");
            for (FieldError erro : resultado.getFieldErrors()) {
                log.info("{}", erro);
            }
            for (ObjectError erro : resultado.getGlobalErrors()) {
                log.info("{}", erro);
            }
            return "alterar_senha";
        }
        usuarioService.alterarSenha(
                authentication.getName(),
                form.senha()
        );
        redirect.addFlashAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2("Senha alterada com sucesso!",
                           TipoNotificacaoSweetAlert2.SUCCESS, 4000));
            return htmxRequest.isHtmxRequest() ? "redirect:htmx:location:/inicio" :
                                                 "redirect:/inicio";
    }
}
