package der.eingeweihte.newsportal.validation.validator;

import der.eingeweihte.newsportal.validation.annotation.CategoryName;
import jakarta.validation.ConstraintValidator;

import java.util.regex.Pattern;

public class CategoryNameValidator
    extends AbstractNullableStringValidator
    implements ConstraintValidator<CategoryName, String>
{
    public CategoryNameValidator()
    {
        this.pattern = Pattern.compile(
            "^[a-zA-Z\\d]+([\\-_][a-zA-Z\\d]+)*+$"
        );
    }

    @Override
    public void initialize(CategoryName constraintAnnotation)
    {
        this.nullable = constraintAnnotation.nullable();
        this.onNullMessage = constraintAnnotation.onNullMessage();
    }
}
