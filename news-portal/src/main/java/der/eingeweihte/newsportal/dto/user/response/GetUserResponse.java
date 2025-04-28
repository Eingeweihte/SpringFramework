package der.eingeweihte.newsportal.dto.user.response;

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
public class GetUserResponse extends RepresentationModel<GetUserResponse>
{
    String id;
    String username;
    String email;
    long newsPostsAmount;
    long commentsAmount;
    String registrationSince;
}
