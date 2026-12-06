package web.taskflow.comentario.dto;

import java.time.LocalDateTime;
import org.hibernate.validator.constraints.Length;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ComentarioCreateRequest(
    @NotBlank(message = "O comentário é obrigatório")
    @Length(max = 2000, message = "O comentário pode ter no máximo 2000 caracteres")
    String comentario,
    LocalDateTime dataHoraRegistro,
    Long codigoFuncionario,
    String nomeFuncionario,
    @NotNull(message = "A tarefa desse comentário é obrigatória")
    Long codigoTarefa,
    String nomeTarefa
) {}
