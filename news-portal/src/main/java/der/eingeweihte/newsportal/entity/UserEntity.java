package der.eingeweihte.newsportal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserEntity
{
    @Id
    @Generated(event = EventType.INSERT)
    @Column(name = "id", insertable = false, updatable = false, nullable = false)
    UUID id;

    @Column(name = "email", length = 60)
    @Email(
        regexp = "^[a-z0-9]+([.\\-][a-z0-9]+)*+@[a-z0-9]+([.\\-][a-z0-9]+)*+$",
        message = "Attribute 'email' is invalid"
    )
    String email;

    @Column(name = "username", length = 60, nullable = false)
    @Size(min = 6, max = 64, message = "Username must have at least 6 and no more than 64 characters")
    String username;

    @Column(name = "password_hash", columnDefinition = "bpchar", length = 60, nullable = false)
    String passwordHash;

    @Column(name = "registration_date", insertable = false, updatable = false, nullable = false)
    @Generated(event = EventType.INSERT)
    Instant registrationDate;

    @OneToMany(mappedBy = "author")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    List<NewsEntity> newsPosts;

    @OneToMany(mappedBy = "author")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    List<CommentEntity> comments;

    @OneToMany(mappedBy = "user")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    List<UserAuthTokenEntity> userAuthTokens;

    public UserEntity(String email, String username, String passwordHash)
    {
        this.email = email;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public UserEntity(
        String email,
        String username,
        String passwordHash,
        List<NewsEntity> newsPosts,
        List<CommentEntity> comments,
        List<UserAuthTokenEntity> userAuthTokens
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
