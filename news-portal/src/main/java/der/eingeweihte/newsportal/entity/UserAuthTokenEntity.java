package der.eingeweihte.newsportal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_auth_tokens")
@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserAuthTokenEntity
{
    @Id
    @Generated(event = EventType.INSERT)
    @Column(name = "token", insertable = false, updatable = false, nullable = false)
    UUID token;

    @Column(name = "expiry_date", insertable = false, updatable = false, nullable = false)
    @Generated(event = EventType.INSERT)
    Instant expiryDate;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    UserEntity user;

    public UserAuthTokenEntity(UserEntity user)
    {
        this.user = user;
    }
}
