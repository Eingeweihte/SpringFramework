package der.eingeweihte.newsportal.repository;

import der.eingeweihte.newsportal.entity.News;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface NewsRepository extends JpaRepository<News, UUID>
{
    @EntityGraph(attributePaths = { "comments", "category", "author" })
    Optional<News> findById(UUID id);

    @EntityGraph(attributePaths = { "comments", "category" })
    List<News> findAll(Specification<News> specification, Pageable pageable);
}
