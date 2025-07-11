package der.eingeweihte.newsportal.dto.news.response;

import der.eingeweihte.newsportal.dto.comment.response.GetCommentsResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.hateoas.RepresentationModel;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class GetNewsPostResponse extends RepresentationModel<GetNewsPostResponse>
{
    private String id;
    private String category;
    private String header;
    private String body;
    private String authorId;
    private String createdAt;
    private String updatedAt;
    private GetCommentsResponse comments;
}
