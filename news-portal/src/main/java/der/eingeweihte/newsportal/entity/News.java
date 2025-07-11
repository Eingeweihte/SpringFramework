package der.eingeweihte.newsportal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
@Table(name = "news")
@Data
@NoArgsConstructor
public class News
{
    @Id
    @Generated(event = EventType.INSERT)
    @Column(name = "id", insertable = false, updatable = false, nullable = false)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "category_id")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Category category;

    @Column(name = "header", length = 60, nullable = false)
    private String header;

    @Column(name = "body", length = 2000, nullable = false)
    private String body;

    @Column(name = "creation_date", insertable = false, updatable = false, nullable = false)
    @Generated(event = EventType.INSERT)
    private Instant creationDate;

    @Column(name = "last_modification_date", insertable = false, updatable = false)
    @Generated(event = EventType.UPDATE)
    private Instant lastModificationDate;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private User author;

    @OneToMany(mappedBy = "newsPost", orphanRemoval = true)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private List<Comment> comments;

    public News(Category category, String header, String body, User author)
    {
        this.category = category;
        this.header = header;
        this.body = body;
        this.author = author;
        this.comments = List.of();
    }

    public News(
        Category category,
        String header,
        String body,
        User author,
        List<Comment> comments
    )
    {
        this.category = category;
        this.header = header;
        this.body = body;
        this.author = author;
        this.comments = comments;
    }
}
