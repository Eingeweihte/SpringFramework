package der.eingeweihte.newsportal.dto.user.request;

import der.eingeweihte.newsportal.validation.annotation.Email;
import der.eingeweihte.newsportal.validation.annotation.Password;
import der.eingeweihte.newsportal.validation.annotation.Username;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateOrSignInUserRequest
{
    @Email
    String email;

    @Username
    String username;

    @Password
    String password;
}
