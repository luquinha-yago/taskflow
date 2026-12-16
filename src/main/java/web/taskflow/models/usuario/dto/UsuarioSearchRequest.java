package web.taskflow.models.usuario.dto;

public record UsuarioSearchRequest(
        String nomeUsuario,
        String login,
        Long codigoEmpresa,
        String nomeEmpresa
) {
    public boolean isEmpty() {
        return (nomeUsuario == null || nomeUsuario.isBlank())
                && (login == null || login.isBlank())
                && codigoEmpresa == null
                && (nomeEmpresa == null || nomeEmpresa.isBlank());
    }
}