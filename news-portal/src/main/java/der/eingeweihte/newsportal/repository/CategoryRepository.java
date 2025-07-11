package der.eingeweihte.newsportal.repository;

import der.eingeweihte.newsportal.entity.Category;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID>
{
    Optional<Category> findByCategory(String name);

    List<Category> findAllByOrderByCategoryAsc(Pageable pageable);
}
