package der.eingeweihte.newsportal.specification;

import der.eingeweihte.newsportal.entity.CommentEntity;
import lombok.experimental.UtilityClass;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

@UtilityClass
public class CommentSpecification
{
    public static Specification<CommentEntity> hasBelongToPost(String postId)
    {
        var uuid = UUID.fromString(postId);
        return (root, criteriaQuery, criteriaBuilder) ->
                   criteriaBuilder.equal(root.join("newsPost").get("id"), uuid);
    }

    public static Specification<CommentEntity> hasBelongToUser(String userId)
    {
        var uuid = UUID.fromString(userId);
        return (root, criteriaQuery, criteriaBuilder) ->
                   criteriaBuilder.equal(root.join("author").get("id"), uuid);
    }
}
