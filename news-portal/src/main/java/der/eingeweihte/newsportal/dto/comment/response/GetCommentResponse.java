package der.eingeweihte.newsportal.dto.comment.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.hateoas.RepresentationModel;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class GetCommentResponse extends RepresentationModel<GetCommentResponse>
{
    private String id;
    private String postId;
    private String authorId;
    private String text;
    private String createdAt;
    private String updatedAt;
}
