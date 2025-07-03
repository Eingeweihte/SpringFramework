package der.eingeweihte.newsportal.repository;

import der.eingeweihte.newsportal.entity.CommentEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CommentRepository extends JpaRepository<CommentEntity, UUID>
{
    List<CommentEntity> findAll(Specification<CommentEntity> specification, Pageable pageable);
}
