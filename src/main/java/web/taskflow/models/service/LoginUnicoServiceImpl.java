package web.taskflow.models.service;

import org.springframework.stereotype.Service;
import web.taskflow.models.usuario.UsuarioRepository;
import web.taskflow.models.usuario.dto.UsuarioCreateRequest;

@Service
public class LoginUnicoServiceImpl implements LoginUnicoService {

    private final UsuarioRepository repositorio;

    public LoginUnicoServiceImpl(UsuarioRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public boolean isValueUnique(Object value, String attributeName, Object rootObject) {
        if (value == null) {
            return true;
        }

        String login = (String) value;

        if (rootObject instanceof UsuarioCreateRequest) {
            return !repositorio.existsByNomeUsuarioIgnoreCase(login);
        }

        throw new UnsupportedOperationException(
                "Validação de Login Único não suportada para o Record/Classe: "
                        + rootObject.getClass().getName());
    }
}

