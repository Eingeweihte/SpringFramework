package der.eingeweihte.newsportal.dto.comment.request;

import der.eingeweihte.newsportal.validation.annotation.AuthToken;
import der.eingeweihte.newsportal.validation.annotation.CommentText;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCommentRequest
{
    @CommentText
    private String text;

    @AuthToken
    private String authorAuthToken;
}
