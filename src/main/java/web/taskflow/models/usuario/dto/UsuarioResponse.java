package web.taskflow.models.usuario.dto;

import java.util.List;

public record UsuarioResponse(
        Long codigo,
        String nomeUsuario,
        String login,
        List<String> papeis,
        String nomeEmpresa,
        boolean ativo
) {}
