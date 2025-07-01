package der.eingeweihte.newsportal.validation.annotation;

import der.eingeweihte.newsportal.validation.validator.CategoryNameValidator;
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
@Constraint(validatedBy = { CategoryNameValidator.class })
@Size(max = 20, message = "Category must have no more than 20 characters")
public @interface CategoryName
{
    String message() default "Category name is invalid";

    String onNullMessage() default "Attribute 'category' must be specified";

    Class<?>[] groups() default { };

    Class<? extends Payload>[] payload() default { };

    boolean nullable() default false;
}
