package web.taskflow.funcionario.dto;

import java.time.LocalDate;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.br.CPF;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;

public record FuncionarioUpdateRequest(
    @NotBlank(message = "O nome é obrigatório")
    String nome,
    @NotBlank(message = "O cpf é obrigatório")
    @CPF(message = "O cpf deve ser válido")
    String cpf,
    @NotBlank(message = "O email é obrigatório")
    @Email(message = "O email deve ser válido")
    String email,
    @NotBlank(message = "O telefone é obrigatório")
    @Pattern(
        regexp = "^(?:\\([1-9][0-9]\\)\\s?|[1-9][0-9]\\s?)9?[0-9]{4}-?[0-9]{4}$",
        message = "O telefone deve conter 11 números"
    )
    String telefone,
    @NotBlank(message = "O cargo é obrigatório")
    @Length(min=2, max =50, message = "O minimo para o cargo desse funcionário é 2 caracteres e o máximo é 50")
    String cargo,
    @NotNull(message = "A data é obrigatória")
    @PastOrPresent(message = "A data de admissão não pode ser maior que hoje")
    LocalDate dataAdmissao,
    @NotNull(message = "A empresa desse funcionário é obrigatória")
    Long codigoEmpresa,
    String nomeEmpresa,
    @NotNull(message = "O departamento desse funcionário é obrigatório")
    Long codigoDepartamento,
    String nomeDepartamento) {}
