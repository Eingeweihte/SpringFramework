package der.eingeweihte.newsportal.validation.validator;

import der.eingeweihte.newsportal.validation.annotation.NewsHeader;
import jakarta.validation.ConstraintValidator;

import java.util.regex.Pattern;

public class NewsHeaderValidator
    extends AbstractNullableStringValidator
    implements ConstraintValidator<NewsHeader, String>
{
    public NewsHeaderValidator()
    {
        this.pattern = Pattern.compile("^[\\w\\s-]+$");
    }

    @Override
    public void initialize(NewsHeader constraintAnnotation)
    {
        this.nullable = constraintAnnotation.nullable();
        this.onNullMessage = constraintAnnotation.onNullMessage();
    }
}
