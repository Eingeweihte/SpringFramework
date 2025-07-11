package der.eingeweihte.newsportal.repository;

import der.eingeweihte.newsportal.entity.Comment;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CommentRepository extends JpaRepository<Comment, UUID>
{
    List<Comment> findAll(Specification<Comment> specification, Pageable pageable);
}
