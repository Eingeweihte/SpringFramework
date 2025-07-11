package der.eingeweihte.newsportal.dto.user.request;

import der.eingeweihte.newsportal.validation.annotation.AuthToken;
import der.eingeweihte.newsportal.validation.annotation.Email;
import der.eingeweihte.newsportal.validation.annotation.Password;
import der.eingeweihte.newsportal.validation.annotation.Username;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserRequest
{
    @Email(nullable = true)
    private String email;

    @Username(nullable = true)
    private String username;

    @Password(nullable = true)
    private String password;

    @AuthToken
    private String authToken;
}
