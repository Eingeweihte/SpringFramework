package der.eingeweihte.newsportal.validation.annotation;

import der.eingeweihte.newsportal.validation.validator.UsersSortCriteriaValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
@Constraint(validatedBy = { UsersSortCriteriaValidator.class })
public @interface UsersSortCriteria
{
    String message() default "Parameter 'sortBy' is invalid";

    Class<?>[] groups() default { };

    Class<? extends Payload>[] payload() default { };
}
