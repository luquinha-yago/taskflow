package web.taskflow.core.validation.service.implementation;

import org.springframework.stereotype.Service;
import web.taskflow.common.enums.Status;
import web.taskflow.core.validation.service.CPFUnicoService;
import web.taskflow.funcionario.FuncionarioRepository;
import web.taskflow.funcionario.dto.FuncionarioCreateRequest;
import web.taskflow.funcionario.dto.FuncionarioUpdateRequest;

@Service
public class CPFUnicoServiceImpl implements CPFUnicoService {

    private final FuncionarioRepository repositorio;
  
      public CPFUnicoServiceImpl(FuncionarioRepository repositorio) {
        this.repositorio = repositorio;
      }
  
      @Override
      public boolean isValueUnique(Object value, String attributeName, Object rootObject) {
          if (value == null) return true;
          String cpf = (String) value;
  
          if (rootObject instanceof FuncionarioCreateRequest) {
              return !repositorio.existsByCpfAndStatus(cpf, Status.ATIVO);
          }
          if (rootObject instanceof FuncionarioUpdateRequest) {
              return true;
          }
          throw new UnsupportedOperationException("Validação de CPF Único não suportada para: " + rootObject.getClass().getName());
      }

}
