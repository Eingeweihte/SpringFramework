package der.eingeweihte.newsportal.dto.comment.request;

import der.eingeweihte.newsportal.validation.annotation.AuthToken;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WithAuthTokenRequest
{
    @AuthToken
    String authorAuthToken;
}
