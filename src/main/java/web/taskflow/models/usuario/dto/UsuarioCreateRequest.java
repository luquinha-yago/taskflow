package web.taskflow.models.usuario.dto;

import jakarta.validation.constraints.NotBlank;
import web.taskflow.core.validation.StrongPassword;
import web.taskflow.core.validation.UniqueValueAttribute;
import web.taskflow.models.service.LoginUnicoService;

@UniqueValueAttribute(
    attribute = "login",
    service = LoginUnicoService.class,
    message = "Já existe um usuário cadastrado com este login"
)
public record UsuarioCreateRequest(
        @NotBlank(message = "O nome é obrigatório")
        String nomeUsuario,

        @NotBlank(message = "O login é obrigatório")
        String login,

        @NotBlank(message = "A senha é obrigatória")
        @StrongPassword
        String senha
) {}
