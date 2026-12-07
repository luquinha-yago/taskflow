package web.taskflow.core.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import web.taskflow.core.validation.validator.DateAttributesRelationValidator;

/**
 * Anotação de validação em nível de classe/tipo utilizada para verificar a relação
 * entre dois atributos de data/hora de um mesmo objeto
 * ({@link java.time.LocalDate}, {@link java.time.LocalDateTime} ou qualquer outro
 * tipo {@link Comparable} do mesmo tipo).
 * <p>
 * Funciona como a {@link NumericAttributesRelation}, mas para datas: permite validar se
 * uma data é igual, diferente, posterior, anterior, posterior ou igual, ou anterior ou igual
 * a outra data.
 * </p>
 *
 * <h3>Comportamento com valores {@code null}:</h3>
 * <ul>
 *   <li>Se o objeto for {@code null} ou se qualquer uma das duas datas for {@code null},
 *       a validação é considerada <strong>válida</strong>.</li>
 *   <li>Para tornar o preenchimento das datas obrigatório, combine esta validação com
 *       {@link jakarta.validation.constraints.NotNull @NotNull} nos campos.</li>
 * </ul>
 *
 * <h3>Exemplo de Uso em DTO baseado em Record:</h3>
 * <pre>{@code
 * @DateAttributesRelation(
 *     attribute1 = "dataFim",
 *     attribute2 = "dataInicio",
 *     relation = AttributesRelations.GREATEROREQUAL,
 *     message = "A data de fim não pode ser anterior à data de início"
 * )
 * public record ProjetoRecordDTO(
 *     LocalDate dataInicio,
 *     LocalDate dataFim
 * ) {}
 * }</pre>
 *
 * <p>
 * Em caso de erro, a mensagem é associada ao atributo {@link #attribute1()}, para que ela
 * apareça embaixo do campo que o usuário precisa corrigir.
 * </p>
 *
 * @see DateAttributesRelationValidator
 * @see AttributesRelations
 */
@Target({ ElementType.TYPE, ElementType.ANNOTATION_TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DateAttributesRelationValidator.class)
@Documented
@Repeatable(DateAttributesRelation.List.class)
public @interface DateAttributesRelation {

	/**
	 * Nome do primeiro atributo de data da comparação (operando à esquerda).
	 * <p>
	 * Em caso de erro de validação, a mensagem será associada a este atributo.
	 * </p>
	 *
	 * @return o nome do primeiro campo de data.
	 */
	String attribute1();

	/**
	 * Nome do segundo atributo de data da comparação (operando à direita).
	 *
	 * @return o nome do segundo campo de data.
	 */
	String attribute2();

	/**
	 * Define a relação que deve ser satisfeita entre {@link #attribute1()} e {@link #attribute2()}.
	 *
	 * @return a relação desejada do enum {@link AttributesRelations}.
	 */
	AttributesRelations relation();

	/**
	 * Mensagem de erro a ser exibida caso a relação definida não seja satisfeita.
	 *
	 * @return a mensagem de validação padrão.
	 */
	String message() default "A relação entre as datas é inválida";

	/**
	 * Permite especificar grupos de validação aos quais esta restrição pertence.
	 *
	 * @return os grupos de validação.
	 */
	Class<?>[] groups() default {};

	/**
	 * Pode ser utilizado por clientes da API de Bean Validation para associar metadados à restrição.
	 *
	 * @return a carga útil (payload).
	 */
	Class<? extends Payload>[] payload() default {};

	/**
	 * Container para permitir a repetição da anotação {@link DateAttributesRelation} na mesma classe/record.
	 */
	@Target({ ElementType.TYPE, ElementType.ANNOTATION_TYPE })
	@Retention(RetentionPolicy.RUNTIME)
	@Documented
	@interface List {
		DateAttributesRelation[] value();
	}
}
