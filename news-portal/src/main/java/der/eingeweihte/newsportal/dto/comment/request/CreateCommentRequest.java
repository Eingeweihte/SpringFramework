package der.eingeweihte.newsportal.dto.comment.request;

import der.eingeweihte.newsportal.validation.annotation.AuthToken;
import der.eingeweihte.newsportal.validation.annotation.CommentText;
import der.eingeweihte.newsportal.validation.annotation.EntityId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateCommentRequest
{
    @CommentText
    private String text;

    @EntityId
    private String postId;

    @AuthToken
    private String authorAuthToken;
}
