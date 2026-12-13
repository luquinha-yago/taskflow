package web.taskflow.report;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequestMapping("/relatorios")
@Slf4j 
public class RelatoriosController {
    private final RelatoriosService relatorioService;

    public RelatoriosController(RelatoriosService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping("empresascompleto")
	public ResponseEntity<byte[]> gerarRelatorioCompletoTodasEmpresasEFuncionarios() {
		log.debug("Gerando relatório completo de todas as empresas com funcionarios");
		
		byte[] relatorio = relatorioService.gerarRelatorioCompletoTodasEmpresasEFuncionarios();
		
		log.debug("Relatório completo de todas as empresas com funcionarios");
		log.debug("Retornando o relatório completo de todas as empresas com funcionarios");
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE)
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=EmpresasComFuncionarios.pdf")
				.body(relatorio);
	}

	@GetMapping("funcionariosetarefas")
	public ResponseEntity<byte[]> gerarRelatorioCompletoTodosFuncionariosETarefas() {
		log.debug("Gerando relatório completo de todos os funcionarios com suas tarefas");
		
		byte[] relatorio = relatorioService.gerarRelatorioCompletoTodosFuncionariosETarefas();
		
		log.debug("Relatório completo de todos os funcionarios com suas tarefas");
		log.debug("Retornando o relatório completo de todos os funcionarios com suas tarefas");
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE)
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=FuncionariosComTarefas.pdf")
				.body(relatorio);
	}
	
}
