package der.eingeweihte.newsportal.validation.validator;

import der.eingeweihte.newsportal.dto.user.request.CreateOrSignInUserRequest;
import der.eingeweihte.newsportal.validation.annotation.UserSignIn;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class UserSignInValidator implements ConstraintValidator<UserSignIn, CreateOrSignInUserRequest>
{
    @Override
    public boolean isValid(CreateOrSignInUserRequest value, ConstraintValidatorContext context)
    {
        return (value.getPassword() != null && !value.getPassword().isEmpty())
                   && (value.getUsername() != null || value.getEmail() != null);
    }
}
