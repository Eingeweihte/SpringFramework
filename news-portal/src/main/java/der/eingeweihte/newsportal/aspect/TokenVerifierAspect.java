package der.eingeweihte.newsportal.aspect;

import der.eingeweihte.newsportal.dto.WithAuthTokenRequest;
import der.eingeweihte.newsportal.dto.user.request.UpdateUserRequest;
import der.eingeweihte.newsportal.exception.AuthenticationException;
import der.eingeweihte.newsportal.exception.EntityNotFoundException;
import der.eingeweihte.newsportal.repository.UserAuthTokenRepository;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Methods certifies user registration on get / update / delete users.
 */
@Aspect
@Component
@RequiredArgsConstructor
public class TokenVerifierAspect
{
    private final UserAuthTokenRepository tokenRepository;

    /**
     * On 'get user' and 'get users' call.
     */
    @Before(
        value = """
            target(der.eingeweihte.newsportal.service.UserService)
                && @annotation(der.eingeweihte.newsportal.aspect.annotation.VerifyAuthToken)
                && args(.., withAuthTokenDto)
        """,
        argNames = "withAuthTokenDto"
    )
    public void verifyTokenAdvice(WithAuthTokenRequest withAuthTokenDto) throws AuthenticationException
    {
        var token = UUID.fromString(withAuthTokenDto.getAuthToken());
        tokenRepository.findById(token)
            .orElseThrow(() -> new AuthenticationException("Invalid token"));
    }

    /**
     * On 'update user' call.
     */
    @Before(
        value = """
            target(der.eingeweihte.newsportal.service.UserService)
                && @annotation(der.eingeweihte.newsportal.aspect.annotation.Authenticate)
                && args(id, updateUserDto)
        """,
        argNames = "id, updateUserDto"
    )
    public void verifyTokenAdvice(String id, UpdateUserRequest updateUserDto)
        throws EntityNotFoundException, AuthenticationException
    {
        var userId = UUID.fromString(id);
        var token = UUID.fromString(updateUserDto.getAuthToken());
        checkOwner(userId, token);
    }

    /**
     * On 'delete user' call.
     */
    @Before(
        value = """
            target(der.eingeweihte.newsportal.service.UserService)
                && @annotation(der.eingeweihte.newsportal.aspect.annotation.Authenticate)
                && args(id, withAuthTokenDto)
        """,
        argNames = "id, withAuthTokenDto"
    )
    public void verifyTokenAdvice(String id, WithAuthTokenRequest withAuthTokenDto)
        throws EntityNotFoundException, AuthenticationException
    {
        var userId = UUID.fromString(id);
        var token = UUID.fromString(withAuthTokenDto.getAuthToken());
        checkOwner(userId, token);
    }

    private void checkOwner(UUID userId, UUID token)
    {
        var persistToken = tokenRepository.findById(token)
                               .orElseThrow(() -> new EntityNotFoundException("Token not found"));

        if (!persistToken.getUser().getId().equals(userId))
            throw new AuthenticationException("Invalid token");
    }
}
