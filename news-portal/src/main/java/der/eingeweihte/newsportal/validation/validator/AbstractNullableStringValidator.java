package der.eingeweihte.newsportal.validation.validator;

import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

abstract class AbstractNullableStringValidator
{
    protected Pattern pattern;
    protected boolean nullable;
    protected String onNullMessage;

    public boolean isValid(String value, ConstraintValidatorContext context)
    {
        if (value == null || value.isBlank())
        {
            if (!nullable)
            {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(onNullMessage).addConstraintViolation();
            }

            return nullable;
        }

        return pattern.matcher(value).matches();
    }
}
