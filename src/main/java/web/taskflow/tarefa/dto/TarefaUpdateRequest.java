package web.taskflow.tarefa.dto;

import java.time.LocalDate;
import org.hibernate.validator.constraints.Length;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import web.taskflow.common.enums.Prioridade;
import web.taskflow.common.enums.StatusTarefa;
import web.taskflow.core.validation.AttributesRelations;
import web.taskflow.core.validation.DateAttributesRelation;

@DateAttributesRelation(
    attribute1 = "dataPrazo",
    attribute2 = "dataInicio",
    relation = AttributesRelations.GREATEROREQUAL,
    message = "O prazo da tarefa não pode ser anterior à data de início"
)
public record TarefaUpdateRequest(
    @NotBlank(message = "O título da tarefa é obrigatório")
    @Length(min = 2, max = 100, message = "O mínimo para o título dessa tarefa é 2 caracteres e o máximo é 100")
    String titulo,
    @Length(max = 1000, message = "A descrição dessa tarefa pode ter no máximo 1000 caracteres")
    String descricao,
    @NotNull(message = "O início da tarefa é obrigatório")
    LocalDate dataInicio,
    @NotNull(message = "O prazo da tarefa é obrigatório")
    LocalDate dataPrazo,
    @NotNull(message = "A situação da tarefa é obrigatória")
    StatusTarefa statusTarefa,
    @NotNull(message = "A prioridade da tarefa é obrigatória")
    Prioridade prioridade,
    @NotNull(message = "O projeto dessa tarefa é obrigatório")
    Long codigoProjeto,
    String nomeProjeto,
    Long codigoFuncionarioResponsavel,
    String nomeFuncionarioResponsavel
) {}
