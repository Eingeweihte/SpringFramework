package der.eingeweihte.newsportal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
public class User
{
    @Id
    @Generated(event = EventType.INSERT)
    @Column(name = "id", insertable = false, updatable = false, nullable = false)
    private UUID id;

    @Column(name = "email", length = 60)
    private String email;

    @Column(name = "username", length = 60, nullable = false)
    private String username;

    @Column(name = "password_hash", columnDefinition = "bpchar", length = 60, nullable = false)
    private String passwordHash;

    @Column(name = "registration_date", insertable = false, updatable = false, nullable = false)
    @Generated(event = EventType.INSERT)
    private Instant registrationDate;

    @OneToMany(mappedBy = "author")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private List<News> newsPosts;

    @OneToMany(mappedBy = "author")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private List<Comment> comments;

    @OneToMany(mappedBy = "user")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private List<UserAuthToken> userAuthTokens;

    public User(String email, String username, String passwordHash)
    {
        this.email = email;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public User(
        String email,
        String username,
        String passwordHash,
        List<News> newsPosts,
        List<Comment> comments,
        List<UserAuthToken> userAuthTokens
    )
    {
        this.email = email;
        this.username = username;
        this.passwordHash = passwordHash;
        this.newsPosts = newsPosts;
        this.comments = comments;
        this.userAuthTokens = userAuthTokens;
    }
}
