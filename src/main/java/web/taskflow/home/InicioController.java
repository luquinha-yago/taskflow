package web.taskflow.home;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxRequest;

@Controller
@RequestMapping("/inicio")
public class InicioController {

    @GetMapping
    public String inicio(HtmxRequest htmxRequest,
                        Authentication authentication,
                        Model model) {
        // Nome do usuário autenticado
        model.addAttribute("nomeUsuario", authentication.getName());

        return htmxRequest.isHtmxRequest()
                ? "home/inicio :: conteudo"
                : "home/inicio";
    }
}
