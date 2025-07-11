package der.eingeweihte.newsportal.validation.annotation;

import der.eingeweihte.newsportal.validation.validator.NewsHeaderValidator;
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
@Constraint(validatedBy = { NewsHeaderValidator.class })
@Size(max = 60, message = "Header must have no more than 60 characters")
public @interface NewsHeader
{
    String message() default "Header is invalid";

    String onNullMessage() default "Attribute 'header' must be specified";

    Class<?>[] groups() default { };

    Class<? extends Payload>[] payload() default { };

    boolean nullable() default false;
}
