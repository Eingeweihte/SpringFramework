package der.eingeweihte.newsportal.dto;

import der.eingeweihte.newsportal.validation.annotation.AuthToken;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WithAuthTokenRequest
{
    @AuthToken
    private String authToken;
}
