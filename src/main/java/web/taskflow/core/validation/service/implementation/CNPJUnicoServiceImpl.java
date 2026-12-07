package web.taskflow.core.validation.service.implementation;

import org.springframework.stereotype.Service;
import web.taskflow.common.enums.Status;
import web.taskflow.core.validation.service.CNPJUnicoService;
import web.taskflow.empresa.EmpresaRepository;
import web.taskflow.empresa.dto.EmpresaCreateRequest;
import web.taskflow.empresa.dto.EmpresaUpdateRequest;

@Service
public class CNPJUnicoServiceImpl implements CNPJUnicoService {
    private final EmpresaRepository repositorio;
  
    public CNPJUnicoServiceImpl(EmpresaRepository repositorio) {
        this.repositorio = repositorio;
    }
    
    @Override
    public boolean isValueUnique(Object value, String attributeName, Object rootObject) {
          if (value == null) return true;
          String cnpj = (String) value;
  
          if (rootObject instanceof EmpresaCreateRequest) {
              return !repositorio.existsByCnpjAndStatus(cnpj, Status.ATIVO);
          }
          if (rootObject instanceof EmpresaUpdateRequest) {
              return true;
          }
          throw new UnsupportedOperationException("Validação de CNPJ Único não suportada para: " + rootObject.getClass().getName());
    }
}
