package der.eingeweihte.newsportal.validation.validator;

import der.eingeweihte.newsportal.validation.annotation.NewsBody;
import jakarta.validation.ConstraintValidator;

import java.util.regex.Pattern;

public class NewsBodyValidator
    extends AbstractNullableStringValidator
    implements ConstraintValidator<NewsBody, String>
{
    public NewsBodyValidator()
    {
        this.pattern = Pattern.compile("^[\\w\\s-]+$");
    }

    @Override
    public void initialize(NewsBody constraintAnnotation)
    {
        this.nullable = constraintAnnotation.nullable();
        this.onNullMessage = constraintAnnotation.onNullMessage();
    }
}
