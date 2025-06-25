package der.eingeweihte.newsportal.validation.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@Constraint(validatedBy = { })
@NotNull(message = "Attribute 'category' must be specified")
@Size(max = 20, message = "Category must have no more than 20 characters")
@Pattern(
    regexp = "^[a-zA-Z\\d]+([\\-_][a-zA-Z\\d]+)*+$",
    message = "Category name is invalid"
)
public @interface CategoryName
{
    String message() default "";

    Class<?>[] groups() default { };

    Class<? extends Payload>[] payload() default { };
}
