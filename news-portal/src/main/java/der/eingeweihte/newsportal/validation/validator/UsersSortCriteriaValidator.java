package der.eingeweihte.newsportal.validation.validator;

import der.eingeweihte.newsportal.validation.annotation.UsersSortCriteria;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Set;

public class UsersSortCriteriaValidator implements ConstraintValidator<UsersSortCriteria, String>
{
    private static final Set<String> PERMITS = Set.of(
        "id",
        "username",
        "email",
        "newsPostsAmount",
        "commentsAmount",
        "registrationSince"
    );

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context)
    {
        return PERMITS.contains(value);
    }
}
