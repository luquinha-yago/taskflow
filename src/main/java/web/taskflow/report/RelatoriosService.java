package web.taskflow.report;

import org.springframework.stereotype.Service;
import web.taskflow.core.report.JaspersoftUtil;

@Service
public class RelatoriosService {
    private final JaspersoftUtil jaspersoftUtil;

    public RelatoriosService(JaspersoftUtil jaspersoftUtil) {
        this.jaspersoftUtil = jaspersoftUtil;
    }

    public byte[] gerarRelatorioCompletoTodasEmpresasEFuncionarios() {
        return jaspersoftUtil.gerarRelatorio("/relatorios/TodasEmpresas.jasper");
    }

    public byte[] gerarRelatorioCompletoTodosFuncionariosETarefas() {
        return jaspersoftUtil.gerarRelatorio("/relatorios/TodosFuncionarios.jasper");
    }
    
}
