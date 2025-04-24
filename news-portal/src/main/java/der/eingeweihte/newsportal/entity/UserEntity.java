package der.eingeweihte.newsportal.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.time.Instant;
import java.util.Set;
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
    @NotBlank(message = "Attribute 'username' is invalid")
    @Min(value = 8, message = "Username must have at least 8 characters")
    @Max(value = 60, message = "Username must have no more than 64 characters")
    String username;

    @Column(name = "password_hash", columnDefinition = "bpchar", length = 60, nullable = false)
    String passwordHash;

    @Column(name = "registration_date", insertable = false, updatable = false, nullable = false)
    @Generated(event = EventType.INSERT)
    Instant registrationDate;

    @OneToMany(mappedBy = "author")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    Set<NewsEntity> newsPosts;

    @OneToMany(mappedBy = "author")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    Set<CommentEntity> comments;

    @OneToMany(mappedBy = "user")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    Set<UserAuthTokenEntity> userAuthToken;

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
        Set<NewsEntity> newsPosts,
        Set<CommentEntity> comments,
        Set<UserAuthTokenEntity> userAuthToken
    )
    {
        this.email = email;
        this.username = username;
        this.passwordHash = passwordHash;
        this.newsPosts = newsPosts;
        this.comments = comments;
        this.userAuthToken = userAuthToken;
    }
}
