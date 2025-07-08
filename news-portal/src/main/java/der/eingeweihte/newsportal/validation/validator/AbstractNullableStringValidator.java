package der.eingeweihte.newsportal.validation.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * It is the abstract validator intended for providing a base implementation of
 * {@link ConstraintValidator#isValid(Object, ConstraintValidatorContext)} method for {@link String} target type
 * with nullable value support.
 *
 * @implNote An inherit validator must implement {@link ConstraintValidator}{@code <SomeAnnotation, String>} and
 * initialize {@link #pattern}, {@link #nullable} and {@link #onNullMessage} fields.
 * The general usage looks like:
 * <blockquote><pre>
 * public class SomeAnnotationValidator
 *     extends AbstractNullableStringValidator
 *     implements ConstraintValidator<SomeAnnotation, String>
 * {
 *     public SomeAnnotationValidator()
 *     {
 *         this.pattern = Pattern.compile(...);
 *     }
 *
 *     {@code @Override}
 *     public void initialize(SomeAnnotation constraintAnnotation)
 *     {
 *         this.nullable = constraintAnnotation.nullable();
 *         this.onNullMessage = constraintAnnotation.onNullMessage();
 *     }
 * }
 * </pre></blockquote>
 *
 * There {@code @SomeAnnotation} contains these fields:
 * <blockquote><pre>
 * ...
 * String onNullMessage() default "...";
 * boolean nullable() default false;
 * ...
 * </pre></blockquote>
 *
 * and is used like:
 * <blockquote><pre>
 * ...
 * {@code @SomeAnnotation}(nullable = true)
 * String someField;
 * ...
 * </pre></blockquote>
 */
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
