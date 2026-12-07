package web.taskflow.projeto.dto;

import java.time.LocalDate;
import org.hibernate.validator.constraints.Length;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import web.taskflow.common.enums.Prioridade;
import web.taskflow.common.enums.StatusProjeto;
import web.taskflow.core.validation.AttributesRelations;
import web.taskflow.core.validation.DateAttributesRelation;

@DateAttributesRelation(
    attribute1 = "dataFim",
    attribute2 = "dataInicio",
    relation = AttributesRelations.GREATEROREQUAL,
    message = "A data de fim não pode ser anterior à data de início"
)
public record ProjetoUpdateRequest(
    @NotBlank(message = "O nome do projeto é obrigatório")
    @Length(min = 2, max = 100, message = "O mínimo para o nome desse projeto é 2 caracteres e o máximo é 100")
    String nome,
    @Length(max = 1000, message = "A descrição desse projeto pode ter no máximo 1000 caracteres")
    String descricao,
    @NotNull(message = "A data de início é obrigatória")
    LocalDate dataInicio,
    @NotNull(message = "A data de fim é obrigatória")
    LocalDate dataFim,
    @NotNull(message = "A situação do projeto é obrigatória")
    StatusProjeto statusProjeto,
    @NotNull(message = "A prioridade do projeto é obrigatória")
    Prioridade prioridade,
    @NotNull(message = "O departamento desse projeto é obrigatório")
    Long codigoDepartamento,
    String nomeDepartamento
) {}
