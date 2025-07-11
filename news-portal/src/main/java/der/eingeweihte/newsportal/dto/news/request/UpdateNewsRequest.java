package der.eingeweihte.newsportal.dto.news.request;

import der.eingeweihte.newsportal.validation.annotation.AuthToken;
import der.eingeweihte.newsportal.validation.annotation.CategoryName;
import der.eingeweihte.newsportal.validation.annotation.NewsBody;
import der.eingeweihte.newsportal.validation.annotation.NewsHeader;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateNewsRequest
{
    @CategoryName(nullable = true)
    private String category;

    @NewsHeader(nullable = true)
    private String header;

    @NewsBody(nullable = true)
    private String body;

    @AuthToken
    private String authorAuthToken;
}
