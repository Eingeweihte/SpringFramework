package der.eingeweihte.newsportal.validation.annotation;

import der.eingeweihte.newsportal.validation.validator.UserSignInValidator;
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
@Constraint(validatedBy = { UserSignInValidator.class })
public @interface UserSignIn
{
    String message() default "Attributes 'password' and 'username' or 'email' must be specified";

    Class<?>[] groups() default { };

    Class<? extends Payload>[] payload() default { };
}
