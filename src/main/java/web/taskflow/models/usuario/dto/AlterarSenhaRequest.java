package web.taskflow.models.usuario.dto;

import jakarta.validation.constraints.NotBlank;
import web.taskflow.core.validation.StrongPassword;
import web.taskflow.core.validation.TwoEqualAttributes;

@TwoEqualAttributes(
        attribute1 = "senha",
        attribute2 = "confirmarSenha",
        message = "A senha e a confirmação de senha devem ser iguais"
)
public record AlterarSenhaRequest(

        @NotBlank(message = "A nova senha é obrigatória")
        @StrongPassword
        String senha,

        @NotBlank(message = "A confirmação da senha é obrigatória")
        String confirmarSenha

) {
}
