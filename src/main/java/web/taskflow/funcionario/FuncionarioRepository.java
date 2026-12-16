package web.taskflow.funcionario;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import web.taskflow.common.enums.Status;

public interface FuncionarioRepository
                extends JpaRepository<Funcionario, Long>, JpaSpecificationExecutor<Funcionario> {
        public Optional<Funcionario> findByCodigoAndStatus(Long codigo, Status status);
        public List<Funcionario> findTop10ByNomeContainingIgnoreCaseAndStatusOrderByNomeAsc(String nome, Status status);
        public List<Funcionario> findTop10ByNomeContainingIgnoreCaseAndEmpresa_CodigoAndStatusOrderByNomeAsc(String nome,Long codigoEmpresa,Status status);
        public Optional<Funcionario> findByUsuarioLogin(String login);
        public boolean existsByCpfAndStatus(String cpf, Status ativo);
        List<Funcionario> findAllByUsuario_CodigoIn(List<Long> codigosUsuarios);
}
