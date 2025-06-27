package der.eingeweihte.newsportal.dto.comment.response;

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
public class GetCommentResponse
    extends RepresentationModel<GetCommentResponse>
    implements Comparable<GetCommentResponse>
{
    String id;
    String postId;
    String authorId;
    String text;
    String createdAt;
    String updatedAt;

    @Override
    public int compareTo(GetCommentResponse another)
    {
        return this.createdAt.compareTo(another.createdAt);
    }
}
