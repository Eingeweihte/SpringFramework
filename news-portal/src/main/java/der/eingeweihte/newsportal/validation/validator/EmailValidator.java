package der.eingeweihte.newsportal.validation.validator;

import der.eingeweihte.newsportal.validation.annotation.Email;
import jakarta.validation.ConstraintValidator;

import java.util.regex.Pattern;

public class EmailValidator extends AbstractNullableStringValidator implements ConstraintValidator<Email, String>
{
    public EmailValidator()
    {
        this.pattern = Pattern.compile(
            "^[a-z0-9]+([.\\-][a-z0-9]+)*+@[a-z0-9]+([.\\-][a-z0-9]+)*\\.[a-z0-9]+$"
        );
    }

    @Override
    public void initialize(Email constraintAnnotation)
    {
        this.nullable = constraintAnnotation.nullable();
        this.onNullMessage = constraintAnnotation.onNullMessage();
    }
}
