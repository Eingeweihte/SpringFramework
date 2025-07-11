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
public class CreateNewsRequest
{
    @CategoryName
    private String category;

    @NewsHeader
    private String header;

    @NewsBody
    private String body;

    @AuthToken
    private String authorAuthToken;
}
