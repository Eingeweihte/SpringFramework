package der.eingeweihte.newsportal.validation.validator;

import der.eingeweihte.newsportal.validation.annotation.Password;
import jakarta.validation.ConstraintValidator;

import java.util.regex.Pattern;

public class PasswordValidator extends AbstractNullableStringValidator implements ConstraintValidator<Password, String>
{
    public PasswordValidator()
    {
        this.pattern = Pattern.compile(
            "^\\S+$"
        );
    }

    @Override
    public void initialize(Password constraintAnnotation)
    {
        this.nullable = constraintAnnotation.nullable();
        this.onNullMessage = constraintAnnotation.onNullMessage();
    }
}
