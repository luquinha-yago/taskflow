package web.taskflow.models.usuario;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import web.taskflow.common.exception.EntidadeNaoEncontradaException;
import web.taskflow.empresa.Empresa;
import web.taskflow.empresa.EmpresaRepository;
import web.taskflow.funcionario.Funcionario;
import web.taskflow.funcionario.FuncionarioRepository;
import web.taskflow.models.papel.Papel;
import web.taskflow.models.papel.PapelRepository;
import web.taskflow.models.usuario.dto.UsuarioCreateRequest;
import web.taskflow.models.usuario.dto.UsuarioResponse;
import web.taskflow.models.usuario.dto.UsuarioSearchRequest;
import web.taskflow.models.usuario.dto.UsuarioUpdateRequest;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final PapelRepository papelRepository;
    private final EmpresaRepository empresaRepository;
    private final FuncionarioRepository funcionarioRepository;

    public UsuarioService(
        UsuarioRepository usuarioRepository,
        PasswordEncoder passwordEncoder,
        PapelRepository papelRepository,
        EmpresaRepository empresaRepository,
        FuncionarioRepository funcionarioRepository) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.papelRepository = papelRepository;
        this.empresaRepository = empresaRepository;
        this.funcionarioRepository = funcionarioRepository;
    }

    @Transactional
    public void salvar(UsuarioCreateRequest form) {
        Usuario usuario = toEntity(form);
        Papel papelAdmin = papelRepository.findByNome("ROLE_ADMIN");
        if (papelAdmin == null) {
            throw new IllegalStateException("Papel ROLE_ADMIN não encontrado.");
        }
        usuario.adicionarPapel(papelAdmin);
        usuarioRepository.save(usuario);
    }

    @Transactional 
    public void salvarUsuarioCriadoPeloSistema(Usuario usuario) {
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void alterarSenha(String login, String novaSenha) {

        Usuario usuario = usuarioRepository.findByLogin(login)
                .orElseThrow(() ->
                        new IllegalArgumentException("Usuário não encontrado."));

        usuario.setSenha(passwordEncoder.encode(novaSenha));

        usuarioRepository.save(usuario);
    }

    @Transactional(readOnly = true)
    public Page<UsuarioResponse> pesquisar(
            UsuarioSearchRequest filtro,
            Pageable pageable) {

        Page<Usuario> usuarios = usuarioRepository.findAll(
                UsuarioSpecifications.comFiltros(filtro),
                pageable
        );

        // Códigos dos usuários encontrados na página atual
        List<Long> codigosUsuarios = usuarios.getContent()
                .stream()
                .map(Usuario::getCodigo)
                .toList();

        // Busca as empresas vinculadas diretamente aos usuários
        Map<Long, Empresa> empresasPorUsuario = new HashMap<>();

        empresaRepository.findAllByUsuario_CodigoIn(codigosUsuarios)
                .forEach(empresa ->
                        empresasPorUsuario.put(
                                empresa.getUsuario().getCodigo(),
                                empresa
                        )
                );

        // Busca os funcionários vinculados aos usuários
        Map<Long, Funcionario> funcionariosPorUsuario = new HashMap<>();

        funcionarioRepository.findAllByUsuario_CodigoIn(codigosUsuarios)
                .forEach(funcionario ->
                        funcionariosPorUsuario.putIfAbsent(
                                funcionario.getUsuario().getCodigo(),
                                funcionario
                        )
                );

        return usuarios.map(usuario -> {

            Empresa empresa = empresasPorUsuario.get(usuario.getCodigo());

            // Se não houver empresa diretamente vinculada,
            // procura a empresa por meio do funcionário.
            if (empresa == null) {
                Funcionario funcionario =
                        funcionariosPorUsuario.get(usuario.getCodigo());

                if (funcionario != null) {
                    empresa = funcionario.getEmpresa();
                }
            }

            String nomeEmpresa = null;

            if (empresa != null) {
                nomeEmpresa = empresa.getNomeFantasia() != null
                        && !empresa.getNomeFantasia().isBlank()
                        ? empresa.getNomeFantasia()
                        : empresa.getRazaoSocial();
            }

            List<String> papeis = usuario.getPapeis()
                    .stream()
                    .map(papel -> papel.getNome())
                    .collect(Collectors.toList());

            return new UsuarioResponse(
                    usuario.getCodigo(),
                    usuario.getNomeUsuario(),
                    usuario.getLogin(),
                    papeis,
                    nomeEmpresa,
                    usuario.isAtivo()
            );
        });
    }


    public UsuarioUpdateRequest buscarParaEdicao(Long codigo) {

        Usuario usuario = buscarUsuario(codigo);

        return new UsuarioUpdateRequest(
                usuario.getNomeUsuario()
        );
    }

    public String buscarLogin(Long codigo) {
        return buscarUsuario(codigo).getLogin();
    }

    @Transactional
    public void atualizar(Long codigo, UsuarioUpdateRequest request) {

        Usuario usuario = buscarUsuario(codigo);

        usuario.setNomeUsuario(request.nomeUsuario());

        usuarioRepository.save(usuario);
    }

    @Transactional
    public void redefinirSenha(Long codigo) {

        Usuario usuario = buscarUsuario(codigo);

        usuario.setSenha(passwordEncoder.encode("12345"));

        usuarioRepository.save(usuario);
    }

    private Usuario buscarUsuario(Long codigo) {

        return usuarioRepository.findById(codigo)
                .orElseThrow(() ->
                        new EntidadeNaoEncontradaException(
                                "Usuário não encontrado."
                        )
                );
    }


    private Usuario toEntity(UsuarioCreateRequest request) {
        Usuario usuario = new Usuario();

        usuario.setNomeUsuario(request.nomeUsuario());
        usuario.setLogin(request.login());
        usuario.setSenha(passwordEncoder.encode(request.senha()));
        usuario.setAtivo(true);

        return usuario;
    }

}

