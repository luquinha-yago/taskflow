package web.taskflow.empresa.dto;

import org.hibernate.validator.constraints.br.CNPJ;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import web.taskflow.core.validation.UniqueValueAttribute;
import web.taskflow.core.validation.WellFormedEmail;
import web.taskflow.core.validation.service.CNPJUnicoService;

@UniqueValueAttribute(
    attribute = "cnpj",
    service = CNPJUnicoService.class,
    message = "Já existe uma empresa cadastrada com este CNPJ"
)
public record EmpresaCreateRequest(
    @NotBlank(message =  "A razão social é obrigatória")
    String razaoSocial,
    @NotBlank(message =  "O nome fantasia é obrigatório")
    String nomeFantasia,
    @NotBlank(message =  "O CNPJ é obrigatório")
    @CNPJ(message = "O CNPJ deve ser válido")
    String cnpj,
    @NotBlank(message = "O email é obrigatório")
    @WellFormedEmail(message = "Por favor, informe um e-mail válido")
    String email,
    @NotBlank(message = "O telefone é obrigatório")
    @Pattern(
        regexp = "^(?:\\([1-9][0-9]\\)\\s?|[1-9][0-9]\\s?)9?[0-9]{4}-?[0-9]{4}$",
        message = "O telefone deve conter 11 números."
    )
    String telefone,
    String endereco
) {}
