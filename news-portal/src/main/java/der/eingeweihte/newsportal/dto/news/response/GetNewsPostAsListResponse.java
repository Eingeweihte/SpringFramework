package der.eingeweihte.newsportal.dto.news.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.hateoas.RepresentationModel;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class GetNewsPostAsListResponse extends RepresentationModel<GetNewsPostAsListResponse>
{
    private String id;
    private String category;
    private String header;
    private String body;
    private String authorId;
    private String createdAt;
    private String updatedAt;
    private int comments;
}
