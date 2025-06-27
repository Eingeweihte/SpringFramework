package der.eingeweihte.newsportal.repository;

import der.eingeweihte.newsportal.dto.user.response.GetUserResponse;
import der.eingeweihte.newsportal.entity.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, UUID>
{
    @EntityGraph(attributePaths = "comments")
    Optional<UserEntity> findById(UUID uuid);

    @Query("""
        SELECT new der.eingeweihte.newsportal.dto.user.response.GetUserResponse(
            CAST(u.id AS STRING) AS id,
            u.username AS username,
            u.email AS email,
            COUNT(n.id) AS newsPostsAmount,
            COUNT(c.id) AS commentsAmount,
            CAST(u.registrationDate AS STRING) AS registrationSince
        )
        FROM UserEntity AS u
        LEFT JOIN NewsEntity AS n ON n.author.id = u.id
        LEFT JOIN CommentEntity AS c ON c.author.id = u.id
        WHERE u.id = :id
        GROUP BY u.id
    """)
    Optional<GetUserResponse> findUserByIdAsResponse(@Param("id") UUID id);

    List<UserEntity> findByEmail(String email);

    List<UserEntity> findByUsername(String username);

    @Query("""
        SELECT new der.eingeweihte.newsportal.dto.user.response.GetUserResponse(
            CAST(u.id AS STRING) AS id,
            u.username AS username,
            u.email AS email,
            COUNT(n.id) AS newsPostsAmount,
            COUNT(c.id) AS commentsAmount,
            CAST(u.registrationDate AS STRING) AS registrationSince
        )
        FROM UserEntity AS u
        LEFT JOIN NewsEntity AS n ON n.author.id = u.id
        LEFT JOIN CommentEntity AS c ON c.author.id = u.id
        GROUP BY u.id
    """)
    Page<GetUserResponse> findAllUsersAsResponse(Pageable pageable);
}
