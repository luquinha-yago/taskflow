package web.taskflow.models.usuario.dto;

import jakarta.validation.constraints.NotBlank;

public record UsuarioUpdateRequest(

        @NotBlank(message = "O nome é obrigatório")
        String nomeUsuario

) {}

