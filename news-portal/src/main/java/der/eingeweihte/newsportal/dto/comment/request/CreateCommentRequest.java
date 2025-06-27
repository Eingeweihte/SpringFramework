package der.eingeweihte.newsportal.dto.comment.request;

import der.eingeweihte.newsportal.validation.annotation.AuthToken;
import der.eingeweihte.newsportal.validation.annotation.CommentText;
import der.eingeweihte.newsportal.validation.annotation.EntityId;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateCommentRequest
{
    @CommentText
    String text;

    @EntityId
    String postId;

    @AuthToken
    String authorAuthToken;
}
