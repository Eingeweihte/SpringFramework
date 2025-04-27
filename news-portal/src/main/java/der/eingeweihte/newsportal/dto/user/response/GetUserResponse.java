package der.eingeweihte.newsportal.dto.user.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GetUserResponse
{
    String id;
    String username;
    String email;
    long newsPostsAmount;
    long commentsAmount;
    String registrationSince;
}
