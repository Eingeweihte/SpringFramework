package der.eingeweihte.newsportal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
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
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "news")
@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class NewsEntity
{
    @Id
    @Generated(event = EventType.INSERT)
    @Column(name = "id", insertable = false, updatable = false, nullable = false)
    UUID id;

    @ManyToOne
    @JoinColumn(name = "category_id")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    CategoryEntity category;

    @Column(name = "header", length = 60, nullable = false)
    String header;

    @Column(name = "body", length = 2000, nullable = false)
    String body;

    @Column(name = "creation_date", insertable = false, updatable = false, nullable = false)
    @Generated(event = EventType.INSERT)
    Instant creationDate;

    @Column(name = "last_modification_date", insertable = false, updatable = false)
    @Generated(event = EventType.UPDATE)
    Instant lastModificationDate;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    UserEntity author;

    @OneToMany(mappedBy = "newsPost")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    List<CommentEntity> comments;

    public NewsEntity(CategoryEntity category, String header, String body, UserEntity author)
    {
        this.category = category;
        this.header = header;
        this.body = body;
        this.author = author;
        this.comments = List.of();
    }

    public NewsEntity(
        CategoryEntity category,
        String header,
        String body,
        UserEntity author,
        List<CommentEntity> comments
    )
    {
        this.category = category;
        this.header = header;
        this.body = body;
        this.author = author;
        this.comments = comments;
    }
}
