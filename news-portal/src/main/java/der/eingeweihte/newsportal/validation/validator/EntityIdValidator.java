package der.eingeweihte.newsportal.validation.validator;

import der.eingeweihte.newsportal.validation.annotation.EntityId;
import jakarta.validation.ConstraintValidator;

import java.util.regex.Pattern;

public class EntityIdValidator extends AbstractNullableStringValidator implements ConstraintValidator<EntityId, String>
{
    public EntityIdValidator()
    {
        this.pattern = Pattern.compile(
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"
        );
    }

    @Override
    public void initialize(EntityId constraintAnnotation)
    {
        this.nullable = constraintAnnotation.nullable();
        this.onNullMessage = constraintAnnotation.onNullMessage();
    }
}
