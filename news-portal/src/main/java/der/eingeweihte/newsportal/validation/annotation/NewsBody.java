package der.eingeweihte.newsportal.validation.annotation;

import der.eingeweihte.newsportal.validation.validator.NewsBodyValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.Size;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@Constraint(validatedBy = { NewsBodyValidator.class })
@Size(max = 2000, message = "Body must have no more than 2000 characters")
public @interface NewsBody
{
    String message() default "Body is invalid";

    String onNullMessage() default "Attribute 'body' must be specified";

    Class<?>[] groups() default { };

    Class<? extends Payload>[] payload() default { };

    boolean nullable() default false;
}
