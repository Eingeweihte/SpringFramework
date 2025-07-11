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
@Table(name = "comments")
@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Comment
{
    @Id
    @Generated(event = EventType.INSERT)
    @Column(name = "id", insertable = false, updatable = false, nullable = false)
    UUID id;

    @Column(name = "text", length = 200, nullable = false)
    String text;

    @Column(name = "creation_date", insertable = false, updatable = false, nullable = false)
    @Generated(event = EventType.INSERT)
    Instant creationDate;

    @Column(name = "last_modification_date", insertable = false, updatable = false)
    @Generated(event = EventType.UPDATE)
    Instant lastModificationDate;

    @ManyToOne
    @JoinColumn(name = "news_id", nullable = false)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    News newsPost;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    User author;

    public Comment(String text, News newsPost, User author)
    {
        this.text = text;
        this.newsPost = newsPost;
        this.author = author;
    }
}
