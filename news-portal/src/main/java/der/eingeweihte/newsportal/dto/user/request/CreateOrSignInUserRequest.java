package der.eingeweihte.newsportal.dto.user.request;

import der.eingeweihte.newsportal.validation.annotation.Email;
import der.eingeweihte.newsportal.validation.annotation.Password;
import der.eingeweihte.newsportal.validation.annotation.Username;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrSignInUserRequest
{
    @Email
    private String email;

    @Username
    private String username;

    @Password
    private String password;
}
