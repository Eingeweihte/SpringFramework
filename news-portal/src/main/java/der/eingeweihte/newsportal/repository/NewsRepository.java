package der.eingeweihte.newsportal.repository;

import der.eingeweihte.newsportal.entity.NewsEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface NewsRepository extends JpaRepository<NewsEntity, UUID>
{
    @EntityGraph(attributePaths = { "comments", "category", "author" })
    Optional<NewsEntity> findById(UUID id);

    @EntityGraph(attributePaths = { "comments", "category" })
    List<NewsEntity> findAll(Specification<NewsEntity> specification, Pageable pageable);
}
