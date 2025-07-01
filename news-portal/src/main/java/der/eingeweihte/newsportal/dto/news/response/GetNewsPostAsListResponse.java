package der.eingeweihte.newsportal.dto.news.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.hateoas.RepresentationModel;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(callSuper = false)
public class GetNewsPostAsListResponse extends RepresentationModel<GetNewsPostAsListResponse>
{
    String id;
    String category;
    String header;
    String body;
    String authorId;
    String createdAt;
    String updatedAt;
    int comments;
}
