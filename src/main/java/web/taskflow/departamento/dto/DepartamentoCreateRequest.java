package web.taskflow.departamento.dto;

import org.hibernate.validator.constraints.Length;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DepartamentoCreateRequest(
        @NotBlank(message = "Nome do departamento é obrigatório")
        @Length(min=2, max =50, message = "O minimo para o nome desse departamento é 2 caracteres e o máximo é 50")
        String nome,
        @NotNull(message = "A empresa desse departamento é obrigatória")
        Long codigoEmpresa,
        String nomeEmpresa,
        Long codigoFuncionarioCoordenador,
        String nomeFuncionarioCoordenador,
        String descricao
){}
