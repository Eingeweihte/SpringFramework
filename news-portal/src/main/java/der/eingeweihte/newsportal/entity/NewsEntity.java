package der.eingeweihte.newsportal.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "news")
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class NewsEntity
{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", insertable = false, updatable = false, nullable = false)
    UUID id;

    @Column(name = "category", length = 20)
    @Enumerated(EnumType.STRING)
    Category category;

    @Column(name = "header", length = 60, nullable = false)
    String header;

    @Column(name = "body", length = 2000, nullable = false)
    String body;

    @Column(name = "creation_date", insertable = false, updatable = false, nullable = false)
    @Generated(event = EventType.INSERT)
    Instant creationDate;

    @Column(name = "last_modification_date")
    @Generated(event = EventType.INSERT)
    Instant lastModificationDate;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    UserEntity author;

    @OneToMany(mappedBy = "id")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    Set<CommentEntity> comments;

    public enum Category
    {
        BUSINESS,
        CRIME,
        EDUCATION,
        ENTERTAINMENT,
        ENVIRONMENT,
        HEALTH,
        POLITICS,
        SCIENCE,
        SPORTS,
        TECHNOLOGY
    }
}
