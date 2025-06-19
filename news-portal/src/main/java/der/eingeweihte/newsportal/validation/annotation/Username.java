package der.eingeweihte.newsportal.validation.annotation;

import der.eingeweihte.newsportal.validation.validator.UsernameValidator;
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
@Constraint(validatedBy = { UsernameValidator.class })
@Size(min = 6, max = 64, message = "Username must have at least 6 and no more than 64 characters")
public @interface Username
{
    String message() default "Username must contains only latin characters, '-' and '_'";

    String onNullMessage() default "Attribute 'username' must be specified";

    Class<?>[] groups() default { };

    Class<? extends Payload>[] payload() default { };

    boolean nullable() default false;
}
