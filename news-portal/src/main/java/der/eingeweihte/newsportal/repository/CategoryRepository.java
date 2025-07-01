package der.eingeweihte.newsportal.repository;

import der.eingeweihte.newsportal.entity.CategoryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, UUID>
{
    Optional<CategoryEntity> findByCategory(String name);

    Page<CategoryEntity> getAllByOrderByCategoryDesc(Pageable pageable);
}
