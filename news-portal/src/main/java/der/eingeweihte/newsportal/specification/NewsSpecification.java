package der.eingeweihte.newsportal.specification;

import der.eingeweihte.newsportal.entity.NewsEntity;
import lombok.experimental.UtilityClass;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

@UtilityClass
public class NewsSpecification
{
    public static Specification<NewsEntity> hasCategory(String category)
    {
        return (root, query, criteriaBuilder) ->
                   criteriaBuilder.equal(root.join("category").get("category"), category);
    }

    public static Specification<NewsEntity> postedBy(String authorId)
    {
        var uuid = UUID.fromString(authorId);
        return (root, query, criteriaBuilder) ->
                   criteriaBuilder.equal(root.join("author").get("id"), uuid);
    }
}
