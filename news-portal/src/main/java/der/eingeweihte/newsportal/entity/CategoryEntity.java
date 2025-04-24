package der.eingeweihte.newsportal.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "categories")
@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CategoryEntity
{
    @Id
    @Generated(event = EventType.INSERT)
    @Column(name = "id", insertable = false, updatable = false, nullable = false)
    UUID id;

    @Column(name = "category", length = 20, nullable = false)
    String category;

    @OneToMany(mappedBy = "category")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    List<NewsEntity> news;

    public CategoryEntity(String category)
    {
        this.category = category;
    }

    public CategoryEntity(String category, List<NewsEntity> news)
    {
        this.category = category;
        this.news = news;
    }
}
