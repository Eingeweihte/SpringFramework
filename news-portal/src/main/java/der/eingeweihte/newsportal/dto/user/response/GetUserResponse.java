package der.eingeweihte.newsportal.dto.user.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.hateoas.RepresentationModel;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class GetUserResponse extends RepresentationModel<GetUserResponse>
{
    private String id;
    private String username;
    private String email;
    private long newsPostsAmount;
    private long commentsAmount;
    private String registrationSince;
}
