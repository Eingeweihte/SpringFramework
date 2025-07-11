package der.eingeweihte.newsportal.repository;

import der.eingeweihte.newsportal.dto.user.response.GetUserResponse;
import der.eingeweihte.newsportal.entity.User;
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
public interface UserRepository extends JpaRepository<User, UUID>
{
    @EntityGraph(attributePaths = "comments")
    Optional<User> findById(UUID uuid);

    @Query("""
        SELECT new der.eingeweihte.newsportal.dto.user.response.GetUserResponse(
            CAST(u.id AS STRING) AS id,
            u.username AS username,
            u.email AS email,
            COUNT(n.id) AS newsPostsAmount,
            COUNT(c.id) AS commentsAmount,
            CAST(u.registrationDate AS STRING) AS registrationSince
        )
        FROM User AS u
        LEFT JOIN News AS n ON n.author.id = u.id
        LEFT JOIN Comment AS c ON c.author.id = u.id
        WHERE u.id = :id
        GROUP BY u.id
    """)
    Optional<GetUserResponse> findUserByIdAsResponse(@Param("id") UUID id);

    List<User> findByEmail(String email);

    List<User> findByUsername(String username);

    @Query("""
        SELECT new der.eingeweihte.newsportal.dto.user.response.GetUserResponse(
            CAST(u.id AS STRING) AS id,
            u.username AS username,
            u.email AS email,
            COUNT(n.id) AS newsPostsAmount,
            COUNT(c.id) AS commentsAmount,
            CAST(u.registrationDate AS STRING) AS registrationSince
        )
        FROM User AS u
        LEFT JOIN News AS n ON n.author.id = u.id
        LEFT JOIN Comment AS c ON c.author.id = u.id
        GROUP BY u.id
    """)
    List<GetUserResponse> findAllUsersAsResponse(Pageable pageable);
}
