package der.eingeweihte.newsportal.specification;

import der.eingeweihte.newsportal.entity.News;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public final class NewsSpecification
{
    private NewsSpecification()
    {
        throw new UnsupportedOperationException();
    }

    public static Specification<News> hasCategory(String category)
    {
        return (root, query, criteriaBuilder) ->
                   criteriaBuilder.equal(root.get("category").get("category"), category);
    }

    public static Specification<News> postedBy(String authorId)
    {
        var uuid = UUID.fromString(authorId);
        return (root, query, criteriaBuilder) ->
                   criteriaBuilder.equal(root.get("author").get("id"), uuid);
    }
}
