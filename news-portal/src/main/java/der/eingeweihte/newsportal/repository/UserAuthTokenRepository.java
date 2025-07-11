package der.eingeweihte.newsportal.repository;

import der.eingeweihte.newsportal.entity.UserAuthToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface UserAuthTokenRepository extends JpaRepository<UserAuthToken, UUID> { }
