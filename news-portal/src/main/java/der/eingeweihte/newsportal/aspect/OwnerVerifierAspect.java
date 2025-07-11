package der.eingeweihte.newsportal.aspect;

import der.eingeweihte.newsportal.dto.WithAuthTokenRequest;
import der.eingeweihte.newsportal.dto.comment.request.UpdateCommentRequest;
import der.eingeweihte.newsportal.dto.news.request.UpdateNewsRequest;
import der.eingeweihte.newsportal.entity.UserEntity;
import der.eingeweihte.newsportal.exception.AuthenticationException;
import der.eingeweihte.newsportal.exception.EntityNotFoundException;
import der.eingeweihte.newsportal.repository.CommentRepository;
import der.eingeweihte.newsportal.repository.NewsRepository;
import der.eingeweihte.newsportal.repository.UserAuthTokenRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Methods certifies user permissions on update / delete comments and news posts.
 */
@Aspect
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OwnerVerifierAspect
{
    CommentRepository commentRepository;
    UserAuthTokenRepository authTokenRepository;
    NewsRepository newsRepository;

    /**
     * On 'update comment' call.
     */
    @Before(
        value = """
            target(der.eingeweihte.newsportal.service.CommentService)
                && @annotation(der.eingeweihte.newsportal.aspect.annotation.Authenticate)
                && args(id, requestDto)
        """,
        argNames = "id, requestDto"
    )
    public void commentOwnerVerifierAdvice(String id, UpdateCommentRequest requestDto)
        throws EntityNotFoundException, AuthenticationException
    {
        verifyCommentOwner(id, requestDto.getAuthorAuthToken());
    }

    /**
     * On 'delete comment' call.
     */
    @Before(
        value = """
            target(der.eingeweihte.newsportal.service.CommentService)
                && @annotation(der.eingeweihte.newsportal.aspect.annotation.Authenticate)
                && args(id, requestDto)
        """,
        argNames = "id, requestDto"
    )
    public void commentOwnerVerifierAdvice(String id, WithAuthTokenRequest requestDto)
        throws EntityNotFoundException, AuthenticationException
    {
        verifyCommentOwner(id, requestDto.getAuthToken());
    }

    /**
     * On 'update news post' call.
     */
    @Before(
        value = """
            target(der.eingeweihte.newsportal.service.NewsService)
                && @annotation(der.eingeweihte.newsportal.aspect.annotation.Authenticate)
                && args(id, requestDto)
        """,
        argNames = "id, requestDto"
    )
    public void newsOwnerVerifierAdvice(String id, UpdateNewsRequest requestDto)
        throws EntityNotFoundException, AuthenticationException
    {
        verifyNewsPostOwner(id, requestDto.getAuthorAuthToken());
    }

    /**
     * On 'delete news post' call.
     */
    @Before(
        value = """
            target(der.eingeweihte.newsportal.service.NewsService)
                && @annotation(der.eingeweihte.newsportal.aspect.annotation.Authenticate)
                && args(id, requestDto)
        """,
        argNames = "id, requestDto"
    )
    public void newsOwnerVerifierAdvice(String id, WithAuthTokenRequest requestDto)
        throws EntityNotFoundException, AuthenticationException
    {
        verifyNewsPostOwner(id, requestDto.getAuthToken());
    }

    private void verifyCommentOwner(String id, String authToken)
    {
        var commentId = UUID.fromString(id);
        var persistComment = commentRepository.findById(commentId)
                                 .orElseThrow(() -> getDefMessageENFException("Comment", id));
        var persistUser = getUserEntity(authToken);

        if (!persistComment.getAuthor().equals(persistUser))
            throw new AuthenticationException("Invalid token");
    }

    private void verifyNewsPostOwner(String id, String authToken)
    {
        var commentId = UUID.fromString(id);
        var persistNews = newsRepository.findById(commentId)
                              .orElseThrow(() -> getDefMessageENFException("News", id));
        var persistUser = getUserEntity(authToken);

        if (!persistNews.getAuthor().equals(persistUser))
            throw new AuthenticationException("Invalid token");
    }

    private UserEntity getUserEntity(String authToken)
    {
        var authorTokenUuid = UUID.fromString(authToken);
        return authTokenRepository.findById(authorTokenUuid)
                   .orElseThrow(() -> getDefMessageENFException("Auth token", authToken))
                   .getUser();
    }

    private EntityNotFoundException getDefMessageENFException(String entity, String id)
    {
        return new EntityNotFoundException(entity + " with id '" + id + "' is not found");
    }
}
