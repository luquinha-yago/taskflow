package web.taskflow.core.validation.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import web.taskflow.core.validation.AttributesRelations;
import web.taskflow.core.validation.DateAttributesRelation;
import web.taskflow.core.validation.util.ReflectUtil;

public class DateAttributesRelationValidator implements ConstraintValidator<DateAttributesRelation, Object> {

    private String attribute1;
    private String attribute2;
    private AttributesRelations relation;
    private String message;

    @Override
    public void initialize(final DateAttributesRelation annotation) {
        this.attribute1 = annotation.attribute1();
        this.attribute2 = annotation.attribute2();
        this.relation = annotation.relation();
        this.message = annotation.message();
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public boolean isValid(final Object rootObject, final ConstraintValidatorContext ctx) {
        if (rootObject == null) {
            return true;
        }

        Object field1Value = ReflectUtil.extrairValor(rootObject, this.attribute1);
        Object field2Value = ReflectUtil.extrairValor(rootObject, this.attribute2);

        if (field1Value == null || field2Value == null) {
            return true;
        }

        boolean valid = false;

        if (field1Value instanceof Comparable data1
                && field1Value.getClass().equals(field2Value.getClass())) {
            int comparacao = data1.compareTo(field2Value);

            valid = switch (relation) {
                case EQUAL -> comparacao == 0;
                case DIFFERENT -> comparacao != 0;
                case GREATERTHAN -> comparacao > 0;
                case GREATEROREQUAL -> comparacao >= 0;
                case LESSTHAN -> comparacao < 0;
                case LESSOREQUAL -> comparacao <= 0;
            };
        }

        if (!valid) {
            ctx.disableDefaultConstraintViolation();
            String template = (message != null && !message.isBlank())
                    ? message
                    : "A relação entre as datas é inválida";
            ctx.buildConstraintViolationWithTemplate(template)
               .addPropertyNode(attribute1)
               .addConstraintViolation();
        }

        return valid;
    }
}
