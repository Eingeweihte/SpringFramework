package der.eingeweihte.newsportal.validation.validator;

import der.eingeweihte.newsportal.validation.annotation.Username;
import jakarta.validation.ConstraintValidator;

import java.util.regex.Pattern;

public class UsernameValidator extends AbstractNullableStringValidator implements ConstraintValidator<Username, String>
{
    public UsernameValidator()
    {
        this.pattern = Pattern.compile("^[\\w-]+$");
    }

    @Override
    public void initialize(Username constraintAnnotation)
    {
        this.nullable = constraintAnnotation.nullable();
        this.onNullMessage = constraintAnnotation.onNullMessage();
    }
}
