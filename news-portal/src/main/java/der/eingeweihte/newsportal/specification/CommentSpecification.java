package der.eingeweihte.newsportal.specification;

import der.eingeweihte.newsportal.entity.Comment;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public final class CommentSpecification
{
    private CommentSpecification()
    {
        throw new UnsupportedOperationException();
    }

    public static Specification<Comment> hasBelongToPost(String postId)
    {
        var uuid = UUID.fromString(postId);
        return (root, criteriaQuery, criteriaBuilder) ->
                   criteriaBuilder.equal(root.get("newsPost").get("id"), uuid);
    }

    public static Specification<Comment> hasBelongToUser(String userId)
    {
        var uuid = UUID.fromString(userId);
        return (root, criteriaQuery, criteriaBuilder) ->
                   criteriaBuilder.equal(root.get("author").get("id"), uuid);
    }
}
