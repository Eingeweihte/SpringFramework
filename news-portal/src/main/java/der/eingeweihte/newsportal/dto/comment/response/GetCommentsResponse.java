package der.eingeweihte.newsportal.dto.comment.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.hateoas.RepresentationModel;

import java.util.Collection;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class GetCommentsResponse extends RepresentationModel<GetCommentsResponse>
{
    private Collection<GetCommentResponse> comments;
}
