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
public class SignInUserResponse extends RepresentationModel<SignInUserResponse>
{
    private String id;
    private String username;
    private String authToken;
}
